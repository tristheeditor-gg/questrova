package com.example.ui.screens

import com.example.ui.components.PythonCodeEditor

import com.example.python.BeginnerExerciseRunner

import kotlinx.coroutines.withContext

import kotlinx.coroutines.launch

import kotlinx.coroutines.Dispatchers

import com.example.python.ExecutionResult

import com.example.python.PythonInterpreter

import androidx.compose.material3.CircularProgressIndicator

import androidx.compose.runtime.rememberCoroutineScope

import androidx.compose.runtime.remember

import androidx.compose.ui.text.font.FontFamily

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.Alignment

import androidx.compose.material3.Surface

import androidx.compose.material3.CardDefaults

import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.foundation.shape.CircleShape

import androidx.compose.foundation.layout.size

import androidx.compose.foundation.layout.Row

import androidx.compose.foundation.layout.Box

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.LearningProgressStore
import com.example.data.LearningActivity
import com.example.curriculum.CourseData
import com.example.curriculum.CourseLesson
import com.example.curriculum.LessonEnvironment
import com.example.curriculum.LessonExercise
import com.example.ui.components.PythonSyntaxCodeBlock

@Composable
fun CourseScreen(onOpenLesson: (String) -> Unit, progressStore: LearningProgressStore? = null, onOpenProjects: (() -> Unit)? = null, onOpenAssessment: (() -> Unit)? = null, onOpenIntermediateAssessment: (() -> Unit)? = null, onOpenReference: (() -> Unit)? = null) {

    val modules = CourseData.modules
    val lessonCount = CourseData.lessons.size
    val completedCount = CourseData.lessons.count { progressStore?.progress(it.id)?.completed == true }
    val nextLesson = CourseData.lessons.firstOrNull { progressStore?.progress(it.id)?.completed != true }
    val availableModules = modules.count {
        it.lessons.isNotEmpty()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("course_index"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "QUESTROVA ACADEMY",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        "Your Python journey",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.semantics { heading() }
                    )

                    Text(
                        "Learn from zero, one step at a time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "$lessonCount",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Published lessons",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "$availableModules/${modules.size}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Available modules",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    if (progressStore != null) {
                        AcademyProgress(completedCount, lessonCount)
                        if (nextLesson == null) Text("All published lessons completed!")
                        nextLesson?.let { next ->
                            Button(onClick = { onOpenLesson(next.id) }, modifier = Modifier.fillMaxWidth()) {
                                Text("Continue learning: ${next.title}")
                            }
                        }
                    }
                    Text(
                        "Published lessons available offline after sign-in.",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        if (onOpenReference != null) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Python reference", style = MaterialTheme.typography.titleLarge)
                        Text("37 searchable cheat sheets with runnable examples and common mistakes.")
                        Button(onClick = onOpenReference, modifier = Modifier.fillMaxWidth()) { Text("Open Python reference") }
                    }
                }
            }
        }
        if (onOpenProjects != null) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Project academy", style = MaterialTheme.typography.titleLarge)
                        Text("30 beginner, intermediate and advanced programs with multiple test cases.")
                        Button(onClick = onOpenProjects, modifier = Modifier.fillMaxWidth()) { Text("Explore projects") }
                    }
                }
            }
        }
        if (onOpenAssessment != null) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Beginner final assessment", style = MaterialTheme.typography.titleLarge)
                        Text("20 theory questions · 5 coding challenges")
                        if (progressStore?.assessmentEarned() == true) Text("✓ Beginner Python achievement earned")
                        Button(onClick = onOpenAssessment, modifier = Modifier.fillMaxWidth()) { Text("Open assessment") }
                    }
                }
            }
        }
        if (onOpenIntermediateAssessment != null) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Intermediate final assessment", style = MaterialTheme.typography.titleLarge)
                        Text("30 theory questions · 10 coding challenges")
                        if (progressStore?.intermediateEarned() == true) Text("✓ Intermediate Python achievement earned")
                        Button(onClick = onOpenIntermediateAssessment, modifier = Modifier.fillMaxWidth()) { Text("Open intermediate assessment") }
                    }
                }
            }
        }
        item {
            Text(
                "Learning path",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
            )
        }

        itemsIndexed(
            modules,
            key = { _, module -> module.id }
        ) { index, module ->

            val available = module.lessons.isNotEmpty()

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            color = if (available)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.surface
                        ) {
                            Box(
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${index + 1}",
                                    fontWeight = FontWeight.Bold,
                                    color = if (available)
                                        MaterialTheme.colorScheme.onPrimary
                                    else
                                        MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement =
                                Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                "MODULE ${index + 1}",
                                style = MaterialTheme.typography.labelSmall
                            )

                            Text(
                                module.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier =
                                    Modifier.semantics { heading() }
                            )
                        }
                    }

                    Text(
                        module.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!available) {
                        Text(
                            "Coming soon",
                            style = MaterialTheme.typography.labelMedium
                        )
                    } else {
                        Text(
                            if (progressStore == null) "${module.lessons.size} published lesson(s)" else "${module.lessons.count { progressStore.progress(it.id).completed }} / ${module.lessons.size} completed",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (progressStore != null) {
                            AcademyProgress(module.lessons.count { progressStore.progress(it.id).completed }, module.lessons.size)
                        }
                        module.lessons.forEachIndexed { lessonIndex, lesson ->

                            OutlinedButton(
                                onClick = {
                                    onOpenLesson(lesson.id)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("open_${lesson.id}"),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment =
                                        Alignment.CenterVertically,
                                    horizontalArrangement =
                                        Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(32.dp),
                                        shape = CircleShape,
                                        color =
                                            MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Box(
                                            contentAlignment =
                                                Alignment.Center
                                        ) {
                                            Text(
                                                "${lessonIndex + 1}",
                                                style =
                                                    MaterialTheme.typography.labelMedium,
                                                color =
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }

                                    Text(
                                        if (progressStore?.progress(lesson.id)?.completed == true) "✓ ${lesson.title}" else lesson.title,
                                        modifier = Modifier.weight(1f),
                                        style =
                                            MaterialTheme.typography.bodyMedium
                                    )

                                    Text("›")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(
    lesson: CourseLesson?,
    onBack: () -> Unit,
    onOpenPlayground: (String, String) -> Unit,
    progressStore: LearningProgressStore? = null,
    onNavigateLesson: ((String) -> Unit)? = null,
) {
    val lessonIndex = CourseData.lessons.indexOfFirst { it.id == lesson?.id }
    val previous = if (lessonIndex > 0) CourseData.lessons.getOrNull(lessonIndex - 1) else null
    val next = if (lessonIndex >= 0) CourseData.lessons.getOrNull(lessonIndex + 1) else null
    var progress by remember(lesson?.id, progressStore) {
        mutableStateOf(lesson?.let { progressStore?.progress(it.id) } ?: com.example.data.LessonProgress())
    }
    fun mark(activity: LearningActivity) {
        lesson?.let { progressStore?.pass(it.id, activity) }
        progress = progress.pass(activity)
    }
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(lesson?.title ?: "Lesson unavailable") }, navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to course")
                }
            })
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().testTag("lesson_reader"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (lesson == null) {
                item {
                    Text("This lesson is not available. Return to the course to choose a published lesson.")
                    Button(onClick = onBack) { Text("Back to course") }
                }
            } else {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Lesson ${lessonIndex + 1} of ${CourseData.lessons.size}", style = MaterialTheme.typography.labelMedium)
                            Text(if (progress.completed) "Lesson completed!" else "Your lesson checklist", style = MaterialTheme.typography.titleMedium)
                            AcademyProgress(progress.passed.size, 3, "activities")
                            listOf(
                                LearningActivity.GUIDED to "Guided exercise",
                                LearningActivity.INDEPENDENT to "Independent exercise",
                                LearningActivity.KNOWLEDGE to "Knowledge check"
                            ).forEach { (activity, label) ->
                                Text(if (activity in progress.passed) "✓ $label — passed" else "○ $label — pending")
                            }
                        }
                    }
                }
                item { LessonSection("01 · Learning objective", lesson.objective) }
                item { LessonSection("02 · Why it matters", lesson.whyItMatters) }
                item { LessonSection("03 · Understand the concept", lesson.explanation) }
                item { LessonSection("04 · Understanding the syntax", lesson.syntax) }
                item {
                    LessonSection("05 · Code example", lesson.example.environment.description)
                    PythonSyntaxCodeBlock(lesson.example.code)
                    if (lesson.example.environment == LessonEnvironment.APP_SUBSET) {
                        InlineExampleRunner(
                            lessonId = lesson.id,
                            code = lesson.example.code
                        )

                        Button(onClick = { onOpenPlayground(lesson.example.code, lesson.title) },
                            modifier = Modifier.fillMaxWidth().testTag("lesson_open_playground")) {
                            Text("Try in playground")
                        }
                    }
                }
                item { LessonSection("06 · Line by line", lesson.example.lineExplanations.joinToString("\n\n")) }
                item { LessonSection("07 · Execution walkthrough (illustrative)",
                    lesson.example.executionSteps.mapIndexed { i, step -> "${i + 1}. $step" }.joinToString("\n\n")) }
                item { LessonOutput(lesson.example.expectedOutput) }
                item { ExerciseSection("Guided exercise", "${lesson.id}-guided", lesson.guidedExercise, onOpenPlayground, progressStore, LearningActivity.GUIDED in progress.passed) { mark(LearningActivity.GUIDED) } }
                item { ExerciseSection("Independent exercise", "${lesson.id}-independent", lesson.independentExercise, onOpenPlayground, progressStore, LearningActivity.INDEPENDENT in progress.passed) { mark(LearningActivity.INDEPENDENT) } }
                item { LessonSection("Common mistakes and fixes", lesson.commonMistakes.joinToString("\n\n")) }
                item {
                    var selected by rememberSaveable(lesson.id) { mutableStateOf(if (LearningActivity.KNOWLEDGE in progress.passed) lesson.knowledgeCheck.correctIndex else -1) }
                    LessonSection("Knowledge check", lesson.knowledgeCheck.question)
                    lesson.knowledgeCheck.options.forEachIndexed { index, option ->
                        OutlinedButton(onClick = { selected = index; if (index == lesson.knowledgeCheck.correctIndex) mark(LearningActivity.KNOWLEDGE) }, modifier = Modifier.fillMaxWidth()
                            .testTag("lesson_answer_$index")) { Text(option) }
                    }
                    if (selected in lesson.knowledgeCheck.feedback.indices) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lesson_feedback"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected == lesson.knowledgeCheck.correctIndex)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.errorContainer
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val correct = selected == lesson.knowledgeCheck.correctIndex

                                Text(
                                    if (correct) "Correct!" else "Try again",
                                    fontWeight = FontWeight.Bold,
                                    color = if (correct)
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    else
                                        MaterialTheme.colorScheme.onErrorContainer
                                )

                                Text(
                                    lesson.knowledgeCheck.feedback[selected],
                                    color = if (correct)
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    else
                                        MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
                item { LessonSection("Summary", lesson.summary) }
                item { LessonSection("Real-world application", lesson.realWorldApplication) }
                item {
                    Text("Complete both exercises and the knowledge check to finish this lesson. Output matching does not demonstrate complete mastery.",
                        style = MaterialTheme.typography.bodyMedium)
                    if (progress.completed) Text("Well done! All three activities are complete.", fontWeight = FontWeight.Bold)
                    if (onNavigateLesson != null) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { previous?.let { onNavigateLesson(it.id) } }, enabled = previous != null, modifier = Modifier.weight(1f).testTag("previous_lesson")) { Text("Previous") }
                            Button(onClick = { next?.let { onNavigateLesson(it.id) } }, enabled = next != null, modifier = Modifier.weight(1f).testTag("next_lesson")) { Text("Next lesson") }
                        }
                        next?.let { Text("Next: ${it.title}", style = MaterialTheme.typography.bodySmall) }
                    }
                    TextButton(onClick = onBack) { Text("Back to course") }
                }
            }
        }
    }
}

@Composable
private fun LessonSection(title: String, text: String) {
    Card(
        modifier = Modifier
            .widthIn(max = 840.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() }
            )

            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LessonOutput(output: String) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Expected output",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF101827)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "TERMINAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFE4EAF3)
                )

                Text(
                    output,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE4EAF3)
                )
            }
        }
    }
}

@Composable
private fun ExerciseSection(
    title: String,
    id: String,
    exercise: LessonExercise,
    onOpenPlayground: (String, String) -> Unit,
    progressStore: LearningProgressStore?,
    passed: Boolean,
    onPass: () -> Unit,
) {
    var hintsShown by rememberSaveable(id) { mutableStateOf(0) }
    var solutionShown by rememberSaveable(id) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LessonSection(title, exercise.prompt)
        if (passed) Text("✓ Exercise passed")
        Text(
            "Your task",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )

        LessonOutput(exercise.expectedOutput)

        InteractiveExercise(
            id = id,
            exercise = exercise,
            progressStore = progressStore,
            onPass = onPass
        )
        OutlinedButton(onClick = { onOpenPlayground(exercise.starterCode, title) },
            modifier = Modifier.testTag("${id}_playground")) {
            Text("Try in playground")
        }
        exercise.hints.take(hintsShown).forEachIndexed { index, hint ->
            Text("Hint ${index + 1}: $hint")
        }
        if (hintsShown < exercise.hints.size) {
            OutlinedButton(onClick = { hintsShown++ }, modifier = Modifier.testTag("${id}_hint")) {
                Text("Show hint ${hintsShown + 1}")
            }
        } else if (!solutionShown) {
            OutlinedButton(onClick = { solutionShown = true }, modifier = Modifier.testTag("${id}_solution")) {
                Text("Reveal and explain solution")
            }
        }
        if (solutionShown) {
            PythonSyntaxCodeBlock(exercise.solution)
            Text(exercise.solutionExplanation)
        }
    }
}


@Composable
private fun InlineExampleRunner(
    lessonId: String,
    code: String,
) {
    val scope = rememberCoroutineScope()
    val exampleInput = CourseData.lessonById(lessonId)
        ?.example?.stdinLines.orEmpty()

    var result by remember(lessonId, code) {
        mutableStateOf<ExecutionResult?>(null)
    }

    var running by remember(lessonId, code) {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (exampleInput.isNotEmpty()) {
            Text(
                "Sample program input",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                exampleInput.joinToString("\n"),
                fontFamily = FontFamily.Monospace
            )
        }

        Button(
            onClick = {
                running = true
                result = null

                scope.launch {
                    try {
                        result = withContext(Dispatchers.Default) {
                            PythonInterpreter().execute(code, exampleInput)
                        }
                    } finally {
                        running = false
                    }
                }
            },
            enabled = !running,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("inline_run_example")
        ) {
            Text(
                if (running) "Running..."
                else "Run example"
            )
        }

        if (running) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp)
            )
        }

        result?.let { execution ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("inline_execution_result"),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF101827)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "PYTHON CONSOLE",
                        style =
                            MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color =
                            Color(0xFFE4EAF3)
                    )

                    Text(
                        execution.stdout.ifEmpty {
                            "(No output)"
                        },
                        fontFamily = FontFamily.Monospace,
                        style =
                            MaterialTheme.typography.bodyMedium,
                        color =
                            Color(0xFFE4EAF3)
                    )

                    Text(
                        if (execution.isSuccess)
                            "Execution successful"
                        else
                            "Execution failed",
                        style =
                            MaterialTheme.typography.labelMedium,
                        color =
                            Color(0xFFE4EAF3)
                    )

                    Text(
                        "Time: ${execution.executionTimeMs} ms",
                        style =
                            MaterialTheme.typography.labelSmall,
                        color =
                            Color(0xFFE4EAF3)
                    )
                }
            }

            VirtualFilePreview(execution.virtualFiles)
            execution.error?.let { error ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color =
                        MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        error.format() + "\n\nTip: " + beginnerErrorTip(error.type),
                        modifier = Modifier.padding(12.dp),
                        color =
                            MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}


@Composable
private fun InteractiveExercise(
    id: String,
    exercise: LessonExercise,
    progressStore: LearningProgressStore?,
    onPass: () -> Unit,
) {
    val scope = rememberCoroutineScope()

    var code by rememberSaveable(id) {
        mutableStateOf(progressStore?.code(id, exercise.starterCode) ?: exercise.starterCode)
    }

    var programInput by rememberSaveable(id) {
        mutableStateOf(progressStore?.input(id, exercise.stdinLines.joinToString("\n")) ?: exercise.stdinLines.joinToString("\n"))
    }

    var showInput by rememberSaveable(id) {
        mutableStateOf(exercise.stdinLines.isNotEmpty())
    }

    var result by remember(id) {
        mutableStateOf<ExecutionResult?>(null)
    }

    var running by remember(id) {
        mutableStateOf(false)
    }

    var checked by remember(id) {
        mutableStateOf(false)
    }

    fun execute(checkAnswer: Boolean) {
        if (running) return

        val submittedCode = code

        if (checkAnswer && exercise.stdinLines.isNotEmpty()) {
            programInput = exercise.stdinLines.joinToString("\n")
            showInput = true
        }

        val submittedInput = if (programInput.isEmpty()) {
            emptyList()
        } else {
            programInput.split("\n")
        }

        running = true
        checked = false
        result = null

        scope.launch {
            try {
                result = withContext(Dispatchers.Default) {
                    BeginnerExerciseRunner.execute(
                        submittedCode,
                        submittedInput
                    )
                }

                checked = checkAnswer
                if (checkAnswer && result?.isSuccess == true && result?.stdout == exercise.expectedOutput) onPass()

            } finally {
                running = false
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                "Your Python workspace",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Practice Python code, including temporary virtual files. Files reset on every run.",
                style = MaterialTheme.typography.bodySmall
            )

            PythonCodeEditor(
                code = code,
                onCodeChange = { updated ->
                    if (!running && updated.length <= 2000) {
                        code = updated
                        progressStore?.saveCode(id, updated)
                        result = null
                        checked = false
                    }
                },
                minHeightDp = 160,
                testTag = "${id}_editor"
            )

            TextButton(
                onClick = { showInput = !showInput },
                enabled = !running,
                modifier = Modifier.testTag("${id}_input_toggle")
            ) {
                Text(
                    if (showInput) "Hide program input"
                    else "Program input (optional)"
                )
            }

            if (showInput) {
                OutlinedTextField(
                    value = programInput,
                    onValueChange = { updated ->
                        if (!running && updated.length <= 2000) {
                            programInput = updated
                            progressStore?.saveInput(id, updated)
                            result = null
                            checked = false
                        }
                    },
                    label = {
                        Text("Input values, one per line")
                    },
                    supportingText = {
                        Text(
                            "Each input() instruction reads " +
                            "the next value."
                        )
                    },
                    enabled = !running,
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${id}_program_input"),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Monospace
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Button(
                    onClick = { execute(false) },
                    enabled = !running && code.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${id}_run")
                ) {
                    Text(
                        if (running) "Running..."
                        else "Run code"
                    )
                }

                OutlinedButton(
                    onClick = {
                        code = exercise.starterCode
                        progressStore?.saveCode(id, code)
                        programInput = exercise.stdinLines.joinToString("\n")
                        progressStore?.saveInput(id, programInput)
                        showInput = exercise.stdinLines.isNotEmpty()
                        result = null
                        checked = false
                    },
                    enabled = !running,
                    modifier = Modifier.testTag("${id}_reset")
                ) {
                    Text("Reset")
                }
            }

            if (running) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp)
                )
            }

            result?.let { execution ->

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${id}_console"),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF101827)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            "PYTHON CONSOLE",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE4EAF3)
                        )

                        Text(
                            execution.stdout.ifEmpty {
                                "(No output)"
                            },
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFE4EAF3)
                        )

                        Text(
                            if (execution.isSuccess)
                                "Execution successful"
                            else
                                "Execution failed",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE4EAF3)
                        )
                    }
                }

                VirtualFilePreview(execution.virtualFiles)
            execution.error?.let { error ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            error.format() + "\n\nTip: " + beginnerErrorTip(error.type),
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Button(
                onClick = { execute(true) },
                enabled = !running && code.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${id}_check")
            ) {
                Text("Check answer")
            }

            if (exercise.stdinLines.isNotEmpty()) {
                Text(
                    "Check answer uses the lesson's original sample input. " +
                    "Use Run code to experiment with other values.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (checked && result != null) {

                val correct = result?.isSuccess == true &&
                    result?.stdout == exercise.expectedOutput

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${id}_answer_feedback"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (correct)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.errorContainer
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {

                        val feedbackColor = if (correct)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onErrorContainer

                        Text(
                            if (correct)
                                "Correct!"
                            else
                                "Keep practicing",
                            fontWeight = FontWeight.Bold,
                            color = feedbackColor
                        )

                        Text(
                            when {
                                correct ->
                                    "Your output matches the exercise target."

                                result?.isSuccess == false ->
                                    "Review the error above and try again."

                                else ->
                                    "Compare your output with the target. " +
                                    "Check spelling, spaces, punctuation " +
                                    "and instruction order."
                            },
                            color = feedbackColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AcademyProgress(done: Int, total: Int, label: String = "lessons") {
    val fraction = if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else 0f
    val percent = if (total > 0) java.lang.String.format(java.util.Locale.ROOT, "%.1f", (done.toDouble() / total * 100).coerceIn(0.0, 100.0)) else "0.0"
    Text("$done / $total $label completed · $percent%")
    LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth(), trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))
}

internal fun beginnerErrorTip(type: String): String = when (type) {
    "SyntaxError", "ExerciseRestriction" -> "Check quotes, parentheses, colons and indentation. Lesson editors support a limited Python subset."
    "IndentationError" -> "Use four spaces for each block and align related instructions."
    "NameError" -> "Check spelling and assign a value to the variable before using it."
    "TypeError" -> "Check whether the operation needs text or numbers. Convert values explicitly when needed."
    "ValueError" -> "Check the value you supplied. For numeric conversion, enter a valid number in Program input."
    "ZeroDivisionError" -> "A divisor cannot be zero. Check the denominator."
    "TimeoutError" -> "Check the loop condition and update the counter so the loop can finish."
    "ResourceLimitError" -> "Try a smaller program, shorter text or fewer iterations."
    else -> "Read the error above, check the indicated line and try a small change."
}

@Composable
private fun VirtualFilePreview(files: Map<String, String>) {
    if (files.isEmpty()) return
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Virtual files · current run", fontWeight = FontWeight.Bold)
            Text("Temporary practice files, not device storage.", style = MaterialTheme.typography.bodySmall)
            files.forEach { (name, content) ->
                Text(name, fontWeight = FontWeight.Bold)
                Text(content.take(1000).ifEmpty { "(Empty file)" } + if (content.length > 1000) "\n(Preview truncated)" else "", fontFamily = FontFamily.Monospace)
            }
        }
    }
}
