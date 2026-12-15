package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.curriculum.IntermediateProjects
import com.example.curriculum.AdvancedProjects
import com.example.curriculum.BeginnerProjects
import com.example.curriculum.ProjectCaseResult
import com.example.data.LearningProgressStore
import com.example.data.LearningActivity
import com.example.ui.components.PythonCodeEditor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeginnerProjectsScreen(store: LearningProgressStore, onBack: () -> Unit) {
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var level by rememberSaveable { mutableStateOf(0) }
    val catalog = when (level) {
        1 -> IntermediateProjects.all
        2 -> AdvancedProjects.all
        else -> BeginnerProjects.all
    }
    val project = catalog.firstOrNull { it.id == selected }
    Scaffold(topBar = {
        TopAppBar(title = { Text(project?.title ?: "Project academy") },
            navigationIcon = { TextButton(onClick = { if (project == null) onBack() else selected = null }) { Text("Back") } })
    }) { padding ->
        if (project == null) {
            val done = catalog.count { store.progress("project-" + it.id).passed.contains(LearningActivity.GUIDED) }
            LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Text("$done / ${catalog.size} projects passed", style = MaterialTheme.typography.titleLarge)
                    Text("Apply your Python skills. Each project checks several input cases.")
                    LinearProgressIndicator(progress = { done.toFloat() / catalog.size }, modifier = Modifier.fillMaxWidth(), trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("Beginner", "Intermediate", "Advanced")) { label ->
                            val index = listOf("Beginner", "Intermediate", "Advanced").indexOf(label)
                            FilterChip(selected = level == index, onClick = { level = index }, label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary))
                        }
                    }
                }
                items(catalog, key = { it.id }) { p ->
                    val passed = LearningActivity.GUIDED in store.progress("project-" + p.id).passed
                    OutlinedButton(onClick = { selected = p.id }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (passed) "✓ ${p.title}" else p.title)
                    }
                }
            }
        } else {
            key(project.id) {
                val id = "project-" + project.id
                val scope = rememberCoroutineScope()
                var code by rememberSaveable { mutableStateOf(store.code(id, project.starter)) }
                var hints by rememberSaveable { mutableStateOf(0) }
                var solution by rememberSaveable { mutableStateOf(false) }
                var running by remember { mutableStateOf(false) }
                var results by remember { mutableStateOf<List<ProjectCaseResult>?>(null) }
                var passed by remember { mutableStateOf(LearningActivity.GUIDED in store.progress(id).passed) }
                LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Text(if (passed) "✓ Project passed" else "Project requirements", style = MaterialTheme.typography.titleLarge)
                        Text(project.requirements)
                    }
                    item {
                        Text("Example input (one value per line)")
                        Text(project.cases.first().input.joinToString("\n"), fontFamily = FontFamily.Monospace)
                        Text("Expected output")
                        Text(project.cases.first().expected, fontFamily = FontFamily.Monospace)
                        project.cases.first().expectedFiles?.forEach { (name, content) ->
                            Text("Expected virtual file: $name")
                            Text(content, fontFamily = FontFamily.Monospace)
                        }
                    }
                    item {
                        PythonCodeEditor(code = code, onCodeChange = {
                            if (!running && it.length <= 2000) {
                                code = it
                                store.saveCode(id, it)
                                results = null
                            }
                        }, minHeightDp = 200, testTag = "project_editor")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(enabled = !running && code.isNotBlank(), onClick = {
                                val submitted = code
                                running = true
                                results = null
                                scope.launch {
                                    try {
                                        val checked = withContext(Dispatchers.Default) { BeginnerProjects.verify(project, submitted) }
                                        results = checked
                                        if (checked.isNotEmpty() && checked.all { it.passed }) {
                                            store.pass(id, LearningActivity.GUIDED)
                                            passed = true
                                        }
                                    } finally { running = false }
                                }
                            }) { Text(if (running) "Checking..." else "Run all tests") }
                            OutlinedButton(enabled = !running, onClick = {
                                code = project.starter
                                store.saveCode(id, code)
                                results = null
                            }) { Text("Reset") }
                        }
                    }
                    results?.let { checks ->
                        item {
                            Text("${checks.count { it.passed }} / ${checks.size} tests passed", style = MaterialTheme.typography.titleMedium)
                            LinearProgressIndicator(progress = { checks.count { it.passed }.toFloat() / checks.size.coerceAtLeast(1) }, modifier = Modifier.fillMaxWidth(), trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))
                        }
                        items(checks) { check ->
                            Surface(color = if (check.passed) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer, contentColor = if (check.passed) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(if (check.passed) "✓ PASS" else "✗ TRY AGAIN", style = MaterialTheme.typography.titleMedium)
                                    Text("Input:\n" + check.case.input.joinToString("\n"))
                                    Text("Expected:\n" + check.case.expected, fontFamily = FontFamily.Monospace)
                                    Text("Actual:\n" + check.output.ifEmpty { "(No output)" }, fontFamily = FontFamily.Monospace)
                                    check.error?.let { Text(it) }
                                }
                            }
                        }
                    }
                    item {
                        project.hints.take(hints).forEach { Text(it) }
                        if (hints < project.hints.size) {
                            OutlinedButton(onClick = { hints++ }) { Text("Show hint ${hints + 1}") }
                        } else {
                            OutlinedButton(onClick = { solution = !solution }) { Text(if (solution) "Hide solution" else "Reveal solution") }
                        }
                        if (solution) {
                            Text(project.solution, fontFamily = FontFamily.Monospace)
                            Text(project.explanation)
                        }
                    }
                    item { Text("Passing these tests is evidence of progress, not proof that every possible input works.") }
                }
            }
        }
    }
}
