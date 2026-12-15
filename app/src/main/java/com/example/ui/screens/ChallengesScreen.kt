package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.curriculum.ChallengeVerificationResult
import com.example.curriculum.CodingChallenge
import com.example.curriculum.CurriculumData
import com.example.curriculum.PythonTopic
import com.example.data.ChallengeProgress
import com.example.python.ExecutionResult
import com.example.ui.components.PythonCodeEditor
import com.example.ui.components.PythonSyntaxCodeBlock
import com.example.ui.theme.CodeEditorBackground
import com.example.ui.theme.CodeFontFamily
import com.example.ui.theme.CodeSyntaxText
import kotlinx.coroutines.launch

@Composable
fun ChallengesListScreen(
    selectedTopicFilter: PythonTopic?,
    onSelectTopicFilter: (PythonTopic?) -> Unit,
    progressMap: Map<String, ChallengeProgress>,
    onSelectChallenge: (CodingChallenge) -> Unit,
) {
    val filtered = remember(selectedTopicFilter) {
        if (selectedTopicFilter == null) CurriculumData.challenges
        else CurriculumData.challengesForTopic(selectedTopicFilter)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedTopicFilter == null,
                    onClick = { onSelectTopicFilter(null) },
                    label = { Text("All (${CurriculumData.challenges.size})") },
                )
                CurriculumData.topics.forEach { topic ->
                    FilterChip(
                        selected = selectedTopicFilter == topic,
                        onClick = { onSelectTopicFilter(topic) },
                        label = { Text(topic.title) },
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filtered, key = { it.id }) { challenge ->
                    val prog = progressMap[challenge.id]
                    val isSolved = prog?.passed == true
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectChallenge(challenge) }
                            .testTag("challenge_card_${challenge.id}"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSolved) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                            ) {
                                Icon(
                                    imageVector = if (isSolved) Icons.Rounded.CheckCircle else Icons.Rounded.Code,
                                    contentDescription = if (isSolved) "Solved" else "Unsolved",
                                    tint = if (isSolved) {
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                    modifier = Modifier.padding(12.dp),
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = challenge.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = challenge.prompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(6.dp),
                                    ) {
                                        Text(
                                            text = challenge.difficulty.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(6.dp),
                                    ) {
                                        Text(
                                            text = "+${challenge.difficulty.xpReward} XP",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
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
fun ChallengeWorkspaceScreen(
    challenge: CodingChallenge,
    savedProgress: ChallengeProgress?,
    onBack: () -> Unit,
    onRunPreview: suspend (String) -> ExecutionResult,
    onVerifyAndSave: suspend (CodingChallenge, String) -> Pair<ChallengeVerificationResult, Result<Int>>,
    onOpenInPlayground: (String, String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var code by remember(challenge.id) {
        mutableStateOf(savedProgress?.code?.takeIf { it.isNotBlank() } ?: challenge.starterCode)
    }
    var showHint by remember(challenge.id) { mutableStateOf(false) }
    var showSolution by remember(challenge.id) { mutableStateOf(false) }
    var isRunning by remember { mutableStateOf(false) }
    var previewResult by remember(challenge.id) { mutableStateOf<ExecutionResult?>(null) }
    var verificationResult by remember(challenge.id) { mutableStateOf<ChallengeVerificationResult?>(null) }
    var awardedXpMessage by remember(challenge.id) { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(challenge.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${challenge.topic.title} • +${challenge.difficulty.xpReward} XP",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("challenge_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onOpenInPlayground(code, challenge.title) },
                        modifier = Modifier.testTag("challenge_open_playground_button"),
                    ) {
                        Icon(Icons.Rounded.Terminal, contentDescription = "Open in Playground")
                    }
                    IconButton(
                        onClick = {
                            code = challenge.starterCode
                            previewResult = null
                            verificationResult = null
                            awardedXpMessage = null
                        },
                        modifier = Modifier.testTag("challenge_reset_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.reset_code))
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = challenge.prompt,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { showHint = !showHint }) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (showHint) "Hide Hint" else "Show Hint")
                            }
                            TextButton(onClick = { showSolution = !showSolution }) {
                                Text(if (showSolution) "Hide Solution" else "View Solution")
                            }
                        }
                        AnimatedVisibility(visible = showHint) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = challenge.hint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }
                        AnimatedVisibility(visible = showSolution) {
                            PythonSyntaxCodeBlock(code = challenge.sampleSolution)
                        }
                    }
                }

                PythonCodeEditor(
                    code = code,
                    onCodeChange = { code = it },
                    minHeightDp = 190,
                    testTag = "challenge_code_editor",
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                isRunning = true
                                verificationResult = null
                                previewResult = onRunPreview(code)
                                isRunning = false
                            }
                        },
                        enabled = !isRunning,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("challenge_run_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.run_code))
                    }

                    Button(
                        onClick = {
                            scope.launch {
                                isRunning = true
                                previewResult = null
                                val (res, xpRes) = onVerifyAndSave(challenge, code)
                                verificationResult = res
                                val gained = xpRes.getOrNull() ?: 0
                                awardedXpMessage = when {
                                    res.allPassed && gained > 0 -> "Challenge Passed! +$gained XP earned"
                                    res.allPassed -> "All tests passed! (Completed)"
                                    else -> null
                                }
                                isRunning = false
                            }
                        },
                        enabled = !isRunning,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(50.dp)
                            .testTag("challenge_check_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary,
                        ),
                    ) {
                        if (isRunning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onTertiary,
                            )
                        } else {
                            Icon(Icons.Rounded.Verified, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.run_tests), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Preview output
                previewResult?.let { run ->
                    Surface(
                        color = CodeEditorBackground,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (run.isSuccess) "Output (${run.executionTimeMs}ms)" else "Error",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (run.isSuccess) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                            )
                            Text(
                                text = when {
                                    !run.isSuccess -> run.error?.format().orEmpty()
                                    run.stdout.isBlank() -> "(no output printed)"
                                    else -> run.stdout
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = CodeFontFamily),
                                color = if (run.isSuccess) CodeSyntaxText else MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }

                // Test Verification Results
                verificationResult?.let { ver ->
                    if (ver.allPassed && awardedXpMessage != null) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_trophy_badge),
                                    contentDescription = "Challenge solved trophy",
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop,
                                )
                                Column {
                                    Text(
                                        text = awardedXpMessage!!,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    )
                                    Text(
                                        text = "Progress saved to your cloud profile.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                                    )
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Test Results (${ver.outcomes.count { it.passed }}/${ver.outcomes.size} passed)",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        ver.outcomes.forEach { outcome ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (outcome.passed) {
                                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                                    } else {
                                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                                    }
                                ),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (outcome.passed) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                            contentDescription = null,
                                            tint = if (outcome.passed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = outcome.label,
                                            style = MaterialTheme.typography.titleSmall,
                                        )
                                    }
                                    if (!outcome.passed) {
                                        if (outcome.errorMessage != null) {
                                            Text(
                                                text = outcome.errorMessage,
                                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = CodeFontFamily),
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                            )
                                        } else {
                                            Text(
                                                text = "Expected: ${outcome.expected}\nGot: ${outcome.actual.ifBlank { "(empty)" }}",
                                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = CodeFontFamily),
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
