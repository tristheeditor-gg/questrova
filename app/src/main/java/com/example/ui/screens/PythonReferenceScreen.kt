package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.curriculum.PythonReference
import com.example.curriculum.CourseData
import com.example.python.BeginnerExerciseRunner
import com.example.python.ExecutionResult
import com.example.ui.components.PythonSyntaxCodeBlock
import com.example.ui.components.PythonCodeEditor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PythonReferenceScreen(onBack: () -> Unit, onReview: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val entry = PythonReference.entries.firstOrNull { it.id == selected }
    Scaffold(topBar = {
        TopAppBar(title = { Text(entry?.title ?: "Python reference") },
            navigationIcon = { TextButton(onClick = { if (entry == null) onBack() else selected = null }) { Text("Back") } })
    }) { padding ->
        if (entry == null) {
            val matches = remember(query, category) { PythonReference.search(query, category) }
            LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Text("Python cheat sheets", style = MaterialTheme.typography.headlineSmall)
                    Text("Look up syntax, common mistakes and runnable examples. Available offline after sign-in.")
                    OutlinedTextField(value = query, onValueChange = { query = it.take(200) },
                        label = { Text("Search Python reference") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                        trailingIcon = { if (query.isNotEmpty()) TextButton(onClick = { query = "" }) { Text("Clear") } })
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { FilterChip(selected = category == null, onClick = { category = null }, label = { Text("All") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary)) }
                        items(PythonReference.categories) { value ->
                            FilterChip(selected = category == value, onClick = { category = value }, label = { Text(value) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary))
                        }
                    }
                }
                item { Text(if (matches.size == 1) "1 reference entry" else "${matches.size} reference entries") }
                if (matches.isEmpty()) item {
                    Text("No matching entries. Try another keyword or select All.")
                    TextButton(onClick = { query = ""; category = null }) { Text("Clear filters") }
                }
                items(matches, key = { it.id }) { reference ->
                    Card(onClick = { selected = reference.id }, modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(reference.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(reference.title, style = MaterialTheme.typography.titleMedium)
                            Text(reference.explanation, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        } else {
            key(entry.id) {
                var code by rememberSaveable { mutableStateOf(entry.code) }
                var input by rememberSaveable { mutableStateOf(entry.input.joinToString("\n")) }
                var result by remember { mutableStateOf<ExecutionResult?>(null) }
                var running by remember { mutableStateOf(false) }
                val scope = rememberCoroutineScope()
                LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Text(entry.category, style = MaterialTheme.typography.labelLarge)
                        Text(entry.explanation)
                        Text("Syntax", style = MaterialTheme.typography.titleLarge)
                        PythonSyntaxCodeBlock(entry.syntax)
                    }
                    item {
                        Text("Try the example", style = MaterialTheme.typography.titleLarge)
                        PythonCodeEditor(code = code, onCodeChange = {
                            if (!running && it.length <= 2000) { code = it; result = null }
                        }, minHeightDp = 160, testTag = "reference_editor")
                        OutlinedTextField(value = input, onValueChange = {
                            if (!running && it.length <= 2000) { input = it; result = null }
                        }, label = { Text("Input (one value per line)") }, modifier = Modifier.fillMaxWidth(), enabled = !running)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(enabled = !running && code.isNotBlank(), onClick = {
                                val source = code
                                val lines = if (input.isEmpty()) emptyList() else input.split("\n")
                                running = true
                                result = null
                                scope.launch {
                                    try {
                                        result = withContext(Dispatchers.Default) { BeginnerExerciseRunner.execute(source, lines) }
                                    } finally { running = false }
                                }
                            }) { Text(if (running) "Running..." else "Run example") }
                            OutlinedButton(enabled = !running, onClick = {
                                code = entry.code
                                input = entry.input.joinToString("\n")
                                result = null
                            }) { Text("Reset") }
                        }
                    }
                    item {
                        Text("Original example output", style = MaterialTheme.typography.titleMedium)
                        Text(entry.expected, fontFamily = FontFamily.Monospace)
                    }
                    result?.let { execution ->
                        item {
                            Text(if (execution.isSuccess) "Console output" else "Execution error", style = MaterialTheme.typography.titleMedium)
                            Text(execution.stdout.ifEmpty { "(No output)" }, fontFamily = FontFamily.Monospace)
                            execution.error?.let { Text(it.format(), color = MaterialTheme.colorScheme.error) }
                            execution.virtualFiles.forEach { (name, content) ->
                                Text("Virtual file: $name")
                                Text(content.take(1000), fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                    item {
                        Text("Common mistake", style = MaterialTheme.typography.titleLarge)
                        Text(entry.mistake)
                        OutlinedButton(onClick = { onReview(entry.lessonId) }, modifier = Modifier.fillMaxWidth(), enabled = !running) {
                            Text("Review: " + (CourseData.lessonById(entry.lessonId)?.title ?: "Related lesson"))
                        }
                        Text("Examples use PyQuest's supported Python subset. Virtual files are temporary and reset each run.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
