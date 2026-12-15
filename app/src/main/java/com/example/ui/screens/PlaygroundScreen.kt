package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.curriculum.CurriculumData
import com.example.curriculum.PlaygroundTemplate
import com.example.data.PlaygroundSnippet
import com.example.ui.PlaygroundUiState
import com.example.ui.components.PythonCodeEditor
import com.example.ui.theme.CodeEditorBackground
import com.example.ui.theme.CodeEditorGutter
import com.example.ui.theme.CodeFontFamily
import com.example.ui.theme.CodeSyntaxComment
import com.example.ui.theme.CodeSyntaxText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundScreen(
    state: PlaygroundUiState,
    savedSnippets: List<PlaygroundSnippet>,
    onCodeChange: (String) -> Unit,
    onStdinChange: (String) -> Unit,
    onToggleLiveRun: (Boolean) -> Unit,
    onRunNow: () -> Unit,
    onClearOutput: () -> Unit,
    onLoadTemplate: (PlaygroundTemplate) -> Unit,
    onLoadSnippet: (PlaygroundSnippet) -> Unit,
    onNewSnippet: () -> Unit,
    onSaveSnippet: (String, (Result<String>) -> Unit) -> Unit,
    onDeleteSnippet: (String) -> Unit,
) {
    var showStdin by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showSavedSheet by remember { mutableStateOf(false) }
    var saveTitleInput by remember(state.activeSnippetTitle) { mutableStateOf(state.activeSnippetTitle) }
    var saveFeedback by remember { mutableStateOf<String?>(null) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Playground Controls Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.activeSnippetTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                    )
                    Text(
                        text = state.statusBanner ?: if (state.liveRunEnabled) "Real-time execution active" else "Manual execution mode",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = onNewSnippet,
                        modifier = Modifier.testTag("playground_new_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "New snippet")
                    }
                    IconButton(
                        onClick = {
                            saveTitleInput = state.activeSnippetTitle
                            saveFeedback = null
                            showSaveDialog = true
                        },
                        modifier = Modifier.testTag("playground_save_button"),
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = stringResource(R.string.save_snippet))
                    }
                    FilledTonalButton(
                        onClick = { showSavedSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("playground_saved_list_button"),
                    ) {
                        Icon(Icons.Rounded.Bookmarks, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${savedSnippets.size}")
                    }
                }
            }

            // Template Picker + Live Run Toggle + Run CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CurriculumData.playgroundTemplates.forEach { tpl ->
                        AssistChip(
                            onClick = {
                                onLoadTemplate(tpl)
                                if (tpl.defaultStdin.isNotEmpty()) showStdin = true
                            },
                            label = { Text(tpl.title) },
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.live_run),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Switch(
                        checked = state.liveRunEnabled,
                        onCheckedChange = onToggleLiveRun,
                        modifier = Modifier.testTag("playground_live_switch"),
                    )
                }
            }

            if (isWide) {
                // Side-by-side IDE layout for tablets/desktops
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PlaygroundEditorControls(
                            state = state,
                            showStdin = showStdin,
                            onToggleStdin = { showStdin = !showStdin },
                            onCodeChange = onCodeChange,
                            onStdinChange = onStdinChange,
                            onRunNow = onRunNow,
                            editorMinHeight = 300,
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        PlaygroundOutputConsole(
                            state = state,
                            onClearOutput = onClearOutput,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            } else {
                // Stacked layout for handhelds
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PlaygroundEditorControls(
                        state = state,
                        showStdin = showStdin,
                        onToggleStdin = { showStdin = !showStdin },
                        onCodeChange = onCodeChange,
                        onStdinChange = onStdinChange,
                        onRunNow = onRunNow,
                        editorMinHeight = 200,
                    )

                    PlaygroundOutputConsole(
                        state = state,
                        onClearOutput = onClearOutput,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 160.dp),
                    )
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Python Snippet") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = saveTitleInput,
                        onValueChange = { saveTitleInput = it },
                        label = { Text("Snippet Title") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("snippet_title_input"),
                    )
                    if (saveFeedback != null) {
                        Text(
                            text = saveFeedback!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveSnippet(saveTitleInput) { res ->
                            if (res.isSuccess) {
                                showSaveDialog = false
                            } else {
                                saveFeedback = res.exceptionOrNull()?.localizedMessage ?: "Failed to save snippet"
                            }
                        }
                    },
                    modifier = Modifier.testTag("confirm_save_snippet_button"),
                ) {
                    Text(stringResource(R.string.save_snippet))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showSavedSheet) {
        ModalBottomSheet(onDismissRequest = { showSavedSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Saved Snippets (${savedSnippets.size})",
                    style = MaterialTheme.typography.titleLarge,
                )
                if (savedSnippets.isEmpty()) {
                    Text(
                        text = "No saved snippets yet. Tap the bookmark icon to save your Python experiments to the cloud.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 20.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(savedSnippets, key = { it.id }) { snippet ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onLoadSnippet(snippet)
                                        showSavedSheet = false
                                    },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = snippet.title,
                                            style = MaterialTheme.typography.titleSmall,
                                        )
                                        Text(
                                            text = snippet.code.lineSequence().firstOrNull().orEmpty(),
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = CodeFontFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteSnippet(snippet.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete snippet",
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun PlaygroundEditorControls(
    state: PlaygroundUiState,
    showStdin: Boolean,
    onToggleStdin: () -> Unit,
    onCodeChange: (String) -> Unit,
    onStdinChange: (String) -> Unit,
    onRunNow: () -> Unit,
    editorMinHeight: Int,
) {
    PythonCodeEditor(
        code = state.code,
        onCodeChange = onCodeChange,
        minHeightDp = editorMinHeight,
        testTag = "playground_code_editor",
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onToggleStdin) {
            Icon(Icons.Rounded.Keyboard, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (showStdin) "Hide Input (stdin)" else "Program Input (stdin)")
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onRunNow,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .height(46.dp)
                .testTag("playground_run_button"),
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.run_code), fontWeight = FontWeight.Bold)
        }
    }

    AnimatedVisibility(visible = showStdin) {
        OutlinedTextField(
            value = state.stdinText,
            onValueChange = onStdinChange,
            label = { Text("Input lines for input() (one per line)") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("playground_stdin_input"),
            minLines = 2,
            maxLines = 4,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = CodeFontFamily),
        )
    }
}

@Composable
private fun PlaygroundOutputConsole(
    state: PlaygroundUiState,
    onClearOutput: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val result = state.result
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(CodeEditorBackground)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CodeEditorGutter)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (result.isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = if (result.isSuccess) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (result.isSuccess) {
                        "Output • ${result.executionTimeMs}ms"
                    } else {
                        "${result.error?.type ?: "Error"} • Line ${result.error?.line ?: 0}"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (result.isSuccess) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                )
            }

            IconButton(onClick = onClearOutput, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Rounded.CleaningServices,
                    contentDescription = "Clear output",
                    tint = CodeSyntaxComment,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .testTag("playground_output_console"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (result.stdout.isNotBlank()) {
                Text(
                    text = result.stdout,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = CodeFontFamily),
                    color = CodeSyntaxText,
                )
            } else if (result.isSuccess) {
                Text(
                    text = "# Output will appear here as you code...",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = CodeFontFamily),
                    color = CodeSyntaxComment,
                )
            }

            result.error?.let { err ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = err.format(),
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = CodeFontFamily),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }
        }
    }
}
