package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.curriculum.ChallengeVerificationResult
import com.example.curriculum.ChallengeVerifier
import com.example.curriculum.CodingChallenge
import com.example.curriculum.CurriculumData
import com.example.curriculum.PlaygroundTemplate
import com.example.curriculum.PythonTopic
import com.example.data.ChallengeProgress
import com.example.data.PlaygroundSnippet
import com.example.data.PyQuestRepository
import com.example.data.QuizResult
import com.example.data.UserProfile
import com.example.python.ExecutionResult
import com.example.python.PythonInterpreter
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class DashboardData(
    val profile: UserProfile?,
    val challengeProgress: Map<String, ChallengeProgress>,
    val quizResults: Map<String, QuizResult>,
    val snippets: List<PlaygroundSnippet>,
)

data class PlaygroundUiState(
    val code: String = CurriculumData.playgroundTemplates.first().code,
    val stdinText: String = "",
    val liveRunEnabled: Boolean = true,
    val isRunning: Boolean = false,
    val result: ExecutionResult = ExecutionResult(stdout = ""),
    val activeSnippetId: String? = null,
    val activeSnippetTitle: String = "Untitled Snippet",
    val statusBanner: String? = null,
)

class PyQuestViewModel(
    private val repository: PyQuestRepository,
    val currentUserId: String,
    val displayName: String,
) : ViewModel() {

    private val interpreter = PythonInterpreter()
    private var liveRunJob: Job? = null

    val dashboardState: StateFlow<UiState<DashboardData>> = combine(
        repository.observeUserProfile(currentUserId),
        repository.observeChallengeProgress(currentUserId),
        repository.observeQuizResults(currentUserId),
        repository.observeSnippets(currentUserId),
    ) { profile, progressList, quizList, snippets ->
        DashboardData(
            profile = profile,
            challengeProgress = progressList.associateBy { it.challengeId },
            quizResults = quizList.associateBy { it.topicId },
            snippets = snippets,
        )
    }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Error observing user dashboard", root)
            // Keep UI functional even if stream emits error
            emitErrorOrFallback(root.message ?: "Unable to sync progress")
        }
        .let { flow ->
            flow.combine(MutableStateFlow(Unit)) { data, _ -> UiState.Success(data) as UiState<DashboardData> }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val root = fsError ?: error
                    Log.w(TAG, "Error in dashboardState", root)
                    emit(UiState.Error(root.message ?: "Failed to load learning progress"))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    private val _playgroundState = MutableStateFlow(PlaygroundUiState())
    val playgroundState: StateFlow<PlaygroundUiState> = _playgroundState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, displayName)
        }
        executePlaygroundCode(immediate = true)
    }

    private fun emitErrorOrFallback(msg: String) {
        Log.w(TAG, "Stream warning: $msg")
    }

    // --- Playground Actions ---

    fun updatePlaygroundCode(newCode: String) {
        _playgroundState.value = _playgroundState.value.copy(code = newCode, statusBanner = null)
        if (_playgroundState.value.liveRunEnabled) {
            executePlaygroundCode(immediate = false)
        }
    }

    fun updatePlaygroundStdin(newStdin: String) {
        _playgroundState.value = _playgroundState.value.copy(stdinText = newStdin)
        if (_playgroundState.value.liveRunEnabled) {
            executePlaygroundCode(immediate = false)
        }
    }

    fun toggleLiveRun(enabled: Boolean) {
        _playgroundState.value = _playgroundState.value.copy(liveRunEnabled = enabled)
        if (enabled) {
            executePlaygroundCode(immediate = true)
        }
    }

    fun runPlaygroundNow() {
        executePlaygroundCode(immediate = true)
    }

    fun clearPlaygroundOutput() {
        _playgroundState.value = _playgroundState.value.copy(
            result = ExecutionResult(stdout = ""),
            statusBanner = null,
        )
    }

    fun loadTemplate(template: PlaygroundTemplate) {
        _playgroundState.value = _playgroundState.value.copy(
            code = template.code,
            stdinText = template.defaultStdin,
            activeSnippetId = null,
            activeSnippetTitle = template.title,
            statusBanner = "Loaded template: ${template.title}",
        )
        executePlaygroundCode(immediate = true)
    }

    fun loadSavedSnippet(snippet: PlaygroundSnippet) {
        _playgroundState.value = _playgroundState.value.copy(
            code = snippet.code,
            activeSnippetId = snippet.id,
            activeSnippetTitle = snippet.title,
            statusBanner = "Opened \"${snippet.title}\"",
        )
        executePlaygroundCode(immediate = true)
    }

    fun openInPlayground(code: String, title: String) {
        _playgroundState.value = _playgroundState.value.copy(
            code = code,
            activeSnippetId = null,
            activeSnippetTitle = title,
            statusBanner = "Loaded from $title",
        )
        executePlaygroundCode(immediate = true)
    }

    fun newBlankSnippet() {
        _playgroundState.value = _playgroundState.value.copy(
            code = "# Write your Python code here\nprint(\"Hello, PyQuest!\")\n",
            stdinText = "",
            activeSnippetId = null,
            activeSnippetTitle = "Untitled Snippet",
            statusBanner = null,
        )
        executePlaygroundCode(immediate = true)
    }

    fun saveCurrentSnippet(title: String, onComplete: (Result<String>) -> Unit) {
        val state = _playgroundState.value
        val outputText = if (state.result.isSuccess) {
            state.result.stdout
        } else {
            state.result.error?.format().orEmpty()
        }
        viewModelScope.launch {
            val res = repository.saveSnippet(
                userId = currentUserId,
                snippetId = state.activeSnippetId,
                title = title,
                code = state.code,
                lastOutput = outputText,
            )
            res.onSuccess { newId ->
                _playgroundState.value = _playgroundState.value.copy(
                    activeSnippetId = newId,
                    activeSnippetTitle = title.trim().ifBlank { "Untitled Snippet" },
                    statusBanner = "Saved to cloud",
                )
            }
            onComplete(res)
        }
    }

    fun deleteSnippet(snippetId: String) {
        viewModelScope.launch {
            val res = repository.deleteSnippet(currentUserId, snippetId)
            if (res.isSuccess && _playgroundState.value.activeSnippetId == snippetId) {
                _playgroundState.value = _playgroundState.value.copy(
                    activeSnippetId = null,
                    activeSnippetTitle = "Untitled Snippet",
                )
            }
        }
    }

    private fun executePlaygroundCode(immediate: Boolean) {
        liveRunJob?.cancel()
        liveRunJob = viewModelScope.launch {
            if (!immediate) {
                delay(180L)
            }
            val snapshot = _playgroundState.value
            _playgroundState.value = snapshot.copy(isRunning = true)
            val stdinLines = if (snapshot.stdinText.isEmpty()) emptyList() else snapshot.stdinText.split("\n")
            val result = withContext(Dispatchers.Default) {
                interpreter.execute(snapshot.code, stdinLines)
            }
            _playgroundState.value = _playgroundState.value.copy(
                isRunning = false,
                result = result,
            )
        }
    }

    // --- Challenge & Quiz Actions ---

    suspend fun runChallengePreview(code: String): ExecutionResult = withContext(Dispatchers.Default) {
        ChallengeVerifier.runCodeOnly(code)
    }

    suspend fun verifyAndSaveChallenge(
        challenge: CodingChallenge,
        code: String,
    ): Pair<ChallengeVerificationResult, Result<Int>> {
        val verification = withContext(Dispatchers.Default) {
            ChallengeVerifier.verify(challenge, code)
        }
        val saveResult = repository.recordChallengeAttempt(
            userId = currentUserId,
            challengeId = challenge.id,
            code = code,
            passed = verification.allPassed,
            xpReward = challenge.difficulty.xpReward,
            displayName = displayName,
        )
        return verification to saveResult
    }

    suspend fun saveQuizScore(
        topic: PythonTopic,
        correctCount: Int,
        totalQuestions: Int,
    ): Result<Int> {
        return repository.recordQuizResult(
            userId = currentUserId,
            topicId = topic.id,
            correctCount = correctCount,
            totalQuestions = totalQuestions,
            displayName = displayName,
        )
    }

    private companion object {
        const val TAG = "PyQuestVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
