package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import com.example.curriculum.BeginnerAssessment
import com.example.curriculum.BeginnerProjects
import com.example.curriculum.AssessmentScore
import com.example.curriculum.IntermediateAssessment
import com.example.curriculum.IntermediateAssessmentScore
import com.example.curriculum.CourseData
import com.example.data.LearningProgressStore
import com.example.ui.components.PythonCodeEditor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeginnerAssessmentScreen(store: LearningProgressStore, onBack: () -> Unit, onReview: (String) -> Unit, intermediate: Boolean = false) {
    val questions = if (intermediate) IntermediateAssessment.questions else BeginnerAssessment.questions
    val tasks = if (intermediate) IntermediateAssessment.tasks else BeginnerAssessment.tasks
    val level = if (intermediate) "Intermediate" else "Beginner"
    val theoryMinimum = if (intermediate) 24 else 16
    val codingMinimum = if (intermediate) 8 else 4
    val scope = rememberCoroutineScope()
    var stage by rememberSaveable { mutableStateOf(0) }
    var question by rememberSaveable { mutableStateOf(0) }
    var task by rememberSaveable { mutableStateOf(0) }
    var answers by rememberSaveable { mutableStateOf(IntArray(questions.size) { -1 }) }
    var codes by rememberSaveable { mutableStateOf(ArrayList(tasks.map { it.project.starter })) }
    var coding by rememberSaveable { mutableStateOf(BooleanArray(tasks.size)) }
    var running by remember { mutableStateOf(false) }
    var completedScore by rememberSaveable { mutableStateOf<IntArray?>(null) }

    fun start() {
        answers = IntArray(questions.size) { -1 }
        codes = ArrayList(tasks.map { it.project.starter })
        coding = BooleanArray(tasks.size)
        question = 0
        task = 0
        completedScore = null
        stage = 1
    }

    Scaffold(topBar = { TopAppBar(title = { Text("$level final assessment") },
        navigationIcon = { TextButton(onClick = onBack, enabled = !running) { Text("Back") } }) }) { padding ->
        key(stage, question, task) {
            LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (stage) {
                    0 -> {
                        item {
                            Text(if (intermediate) "Test your intermediate Python skills" else "Test your Python fundamentals", style = MaterialTheme.typography.headlineSmall)
                            Text("${questions.size} theory questions and ${tasks.size} coding challenges. Pass both sections in the same attempt: $theoryMinimum/${questions.size} theory and $codingMinimum/${tasks.size} coding.")
                            Text("Best theory: ${if (intermediate) store.intermediateBestTheory() else store.assessmentBestTheory()}/${questions.size}")
                            Text("Best coding: ${if (intermediate) store.intermediateBestCoding() else store.assessmentBestCoding()}/${tasks.size}")
                            if (if (intermediate) store.intermediateEarned() else store.assessmentEarned()) Text("✓ $level Python achievement earned")
                            Text("Best section scores may come from different attempts. This is a practice assessment, not an accredited certification.")
                            Button(onClick = { start() }, modifier = Modifier.fillMaxWidth()) { Text("Start assessment") }
                        }
                    }
                    1 -> {
                        val q = questions[question]
                        item {
                            Text("Theory · Question ${question + 1} of ${questions.size}")
                            LinearProgressIndicator(progress = { (question + 1f) / questions.size }, modifier = Modifier.fillMaxWidth(), trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))
                            Text(q.prompt, style = MaterialTheme.typography.titleLarge)
                        }
                        itemsIndexed(q.options) { index, option ->
                            val selected = answers[question] == index
                            OutlinedButton(
                                onClick = { answers = answers.copyOf().also { it[question] = index } },
                                modifier = Modifier.fillMaxWidth()
                                    .semantics { this.selected = selected },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (selected) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent,
                                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text(option)
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { question-- }, enabled = question > 0) { Text("Previous") }
                                Button(enabled = answers[question] >= 0, onClick = {
                                    if (question == questions.lastIndex) stage = 2 else question++
                                }) { Text(if (question == questions.lastIndex) "Start coding" else "Next") }
                            }
                        }
                    }
                    2 -> {
                        val project = tasks[task].project
                        item {
                            Text("Coding · Challenge ${task + 1} of ${tasks.size}")
                            Text(project.title, style = MaterialTheme.typography.titleLarge)
                            Text(project.requirements)
                            Text("Sample input:\n" + project.cases.first().input.joinToString("\n"))
                            Text("Sample output:\n" + project.cases.first().expected)
                        }
                        item {
                            PythonCodeEditor(code = codes[task], onCodeChange = { value ->
                                if (!running && value.length <= 2000) codes = ArrayList(codes).also { it[task] = value }
                            }, minHeightDp = 200, testTag = "assessment_editor")
                            Text("Your submission is checked against multiple cases. Results appear after the final challenge.")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(enabled = !running, onClick = {
                                    if (task > 0) task-- else stage = 1
                                }) { Text("Previous") }
                                Button(enabled = !running, onClick = {
                                    val index = task
                                    val submitted = codes[index]
                                    running = true
                                    scope.launch {
                                        try {
                                            val checks = withContext(Dispatchers.Default) { BeginnerProjects.verify(project, submitted) }
                                            coding = coding.copyOf().also { it[index] = checks.isNotEmpty() && checks.all { check -> check.passed } }
                                            if (index == tasks.lastIndex) {
                                                if (intermediate) {
                                                    val score = IntermediateAssessment.score(answers.toList(), coding.toList())
                                                    store.recordIntermediateAssessment(score)
                                                    completedScore = intArrayOf(score.theory, score.coding)
                                                } else {
                                                    val score = BeginnerAssessment.score(answers.toList(), coding.toList())
                                                    store.recordAssessment(score)
                                                    completedScore = intArrayOf(score.theory, score.coding)
                                                }
                                                stage = 3
                                            } else task++
                                        } finally { running = false }
                                    }
                                }) { Text(if (running) "Checking..." else if (task == tasks.lastIndex) "Finish" else "Submit & next") }
                            }
                        }
                    }
                    3 -> {
                        val saved = completedScore
                        val theory = saved?.getOrNull(0) ?: 0
                        val codingScore = saved?.getOrNull(1) ?: 0
                        val passed = theory in theoryMinimum..questions.size && codingScore in codingMinimum..tasks.size
                        item {
                            Text(if (passed) "✓ $level Python achievement" else "Keep learning and try again", style = MaterialTheme.typography.headlineSmall)
                            Text("Theory: $theory/${questions.size} · Coding: $codingScore/${tasks.size}")
                            Text("Pass both sections in one attempt.")
                            Button(onClick = { start() }) { Text("Retake assessment") }
                        }
                        item { Text("Theory review", style = MaterialTheme.typography.titleLarge) }
                        itemsIndexed(questions) { index, q ->
                            val correct = answers[index] == q.correct
                            Card(Modifier.fillMaxWidth(), colors = assessmentResultColors(correct)) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(if (correct) "✓ Correct: ${q.prompt}" else "✗ Incorrect: ${q.prompt}")
                                    Text("Your answer: " + (q.options.getOrNull(answers[index]) ?: "Not answered"))
                                    Text("Correct answer: ${q.options[q.correct]}")
                                    Text(q.explanation)
                                    if (!correct) TextButton(onClick = { onReview(q.lessonId) }, colors = ButtonDefaults.textButtonColors(contentColor = assessmentResultText(false))) { Text("Review " + (CourseData.lessonById(q.lessonId)?.title ?: "lesson")) }
                                }
                            }
                        }
                        item { Text("Coding review", style = MaterialTheme.typography.titleLarge) }
                        itemsIndexed(tasks) { index, challenge ->
                            Card(Modifier.fillMaxWidth(), colors = assessmentResultColors(coding[index])) {
                                Column(Modifier.padding(12.dp)) {
                                    Text((if (coding[index]) "✓ Passed: " else "✗ Incorrect: ") + challenge.project.title)
                                    if (!coding[index]) TextButton(onClick = { onReview(challenge.lessonId) }, colors = ButtonDefaults.textButtonColors(contentColor = assessmentResultText(false))) { Text("Review relevant lesson") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun assessmentResultText(correct: Boolean): Color =
    if (isSystemInDarkTheme()) {
        if (correct) Color(0xFFDCFCE7) else Color(0xFFFFE4E6)
    } else {
        if (correct) Color(0xFF14532D) else Color(0xFF881337)
    }

@Composable
private fun assessmentResultColors(correct: Boolean): CardColors =
    CardDefaults.cardColors(
        containerColor = if (isSystemInDarkTheme()) {
            if (correct) Color(0xFF164332) else Color(0xFF651D2B)
        } else {
            if (correct) Color(0xFFDCFCE7) else Color(0xFFFFE4E6)
        },
        contentColor = assessmentResultText(correct)
    )
