package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CodeEditorBackground
import com.example.ui.theme.CodeEditorGutter
import com.example.ui.theme.CodeFontFamily
import com.example.ui.theme.CodeSyntaxBuiltin
import com.example.ui.theme.CodeSyntaxComment
import com.example.ui.theme.CodeSyntaxKeyword
import com.example.ui.theme.CodeSyntaxNumber
import com.example.ui.theme.CodeSyntaxString
import com.example.ui.theme.CodeSyntaxText

private val pyKeywords = setOf(
    "False", "None", "True", "and", "as", "break", "continue", "def",
    "elif", "else", "except", "for", "if", "in", "is", "not", "or",
    "pass", "return", "try", "while", "class", "import", "from"
)

private val pyBuiltins = setOf(
    "print", "len", "range", "type", "int", "float", "str", "bool",
    "list", "tuple", "dict", "set", "abs", "min", "max", "sum",
    "sorted", "reversed", "enumerate", "zip", "round", "pow", "input",
    "ord", "chr", "isinstance", "any", "all", "open"
)

fun highlightPythonSyntax(code: String): AnnotatedString {
    return buildAnnotatedString {
        append(code)
        addStyle(SpanStyle(color = CodeSyntaxText), 0, code.length)

        var i = 0
        while (i < code.length) {
            val c = code[i]
            when {
                c == '#' -> {
                    val end = code.indexOf('\n', i).let { if (it < 0) code.length else it }
                    addStyle(SpanStyle(color = CodeSyntaxComment), i, end)
                    i = end
                }
                c == '"' || c == '\'' -> {
                    val start = if (i > 0 && (code[i - 1] == 'f' || code[i - 1] == 'F')) i - 1 else i
                    var j = i + 1
                    while (j < code.length) {
                        if (code[j] == '\\' && j + 1 < code.length) {
                            j += 2
                        } else if (code[j] == c) {
                            j++
                            break
                        } else {
                            j++
                        }
                    }
                    addStyle(SpanStyle(color = CodeSyntaxString), start, j)
                    i = j
                }
                c.isDigit() -> {
                    val start = i
                    while (i < code.length && (code[i].isDigit() || code[i] == '.')) i++
                    addStyle(SpanStyle(color = CodeSyntaxNumber), start, i)
                }
                c.isLetter() || c == '_' -> {
                    val start = i
                    while (i < code.length && (code[i].isLetterOrDigit() || code[i] == '_')) i++
                    val word = code.substring(start, i)
                    when {
                        word in pyKeywords -> addStyle(
                            SpanStyle(color = CodeSyntaxKeyword, fontWeight = FontWeight.Medium),
                            start,
                            i
                        )
                        word in pyBuiltins -> addStyle(SpanStyle(color = CodeSyntaxBuiltin), start, i)
                    }
                }
                else -> i++
            }
        }
    }
}

private class PythonSyntaxTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(highlightPythonSyntax(text.text), OffsetMapping.Identity)
    }
}

@Composable
fun PythonSyntaxCodeBlock(
    code: String,
    modifier: Modifier = Modifier,
) {
    val lines = remember(code) { code.trimEnd('\n').split('\n') }
    val highlighted = remember(code) { highlightPythonSyntax(code.trimEnd('\n')) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CodeEditorBackground)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
    ) {
        Column(
            modifier = Modifier
                .background(CodeEditorGutter)
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.End,
        ) {
            lines.indices.forEach { idx ->
                Text(
                    text = "${idx + 1}",
                    style = TextStyle(
                        fontFamily = CodeFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 20.sp,
                        color = CodeSyntaxComment,
                    ),
                )
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            Text(
                text = highlighted,
                style = TextStyle(
                    fontFamily = CodeFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                ),
            )
        }
    }
}

@Composable
fun PythonCodeEditor(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    minHeightDp: Int = 180,
    testTag: String = "python_code_editor",
) {
    var tfv by remember { mutableStateOf(TextFieldValue(code, TextRange(code.length))) }
    if (tfv.text != code) {
        tfv = TextFieldValue(code, TextRange(code.length.coerceAtMost(tfv.selection.end)))
    }

    val syntaxTransformation = remember { PythonSyntaxTransformation() }
    val lineCount = remember(code) { maxOf(1, code.count { it == '\n' } + 1) }

    fun insertSnippet(insert: String, cursorBackOffset: Int = 0) {
        val currentText = tfv.text
        val start = tfv.selection.min.coerceIn(0, currentText.length)
        val end = tfv.selection.max.coerceIn(0, currentText.length)
        val updated = currentText.substring(0, start) + insert + currentText.substring(end)
        val newCursor = (start + insert.length - cursorBackOffset).coerceIn(0, updated.length)
        tfv = TextFieldValue(updated, TextRange(newCursor))
        onCodeChange(updated)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CodeEditorBackground)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeightDp.dp)
                .drawBehind { drawRect(CodeEditorGutter, size = androidx.compose.ui.geometry.Size(38.dp.toPx(), size.height)) },
        ) {
            val gutterStyle = TextStyle(
                fontFamily = CodeFontFamily,
                fontSize = 13.5.sp,
                lineHeight = 21.sp,
                color = CodeSyntaxComment,
            )
            var layout by remember { mutableStateOf<androidx.compose.ui.text.TextLayoutResult?>(null) }
            val currentLayout = layout?.takeIf { it.layoutInput.text.text == code }
            val density = androidx.compose.ui.platform.LocalDensity.current
            Box(
                modifier = Modifier.width(38.dp)
                    .heightIn(min = minHeightDp.dp)
                    .padding(vertical = 12.dp, horizontal = 4.dp),
            ) {
                if (currentLayout != null) {
                    var offset = 0
                    code.split('\n').forEachIndexed { index, line ->
                        val visualLine = currentLayout.getLineForOffset(offset.coerceAtMost(code.length))
                        val top = with(density) { currentLayout.getLineTop(visualLine).toDp() }
                        Text(
                            text = "${index + 1}",
                            style = gutterStyle,
                            modifier = Modifier.align(Alignment.TopEnd).offset(y = top),
                            maxLines = 1,
                        )
                        offset += line.length + 1
                    }
                } else {
                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                        for (lineNum in 1..lineCount) Text("$lineNum", style = gutterStyle)
                    }
                }
            }

            BasicTextField(
                value = tfv,
                onValueChange = { incoming ->
                    val oldText = tfv.text
                    val newText = incoming.text
                    // Smart auto-indent when user enters a single newline
                    if (newText.length == oldText.length + 1 &&
                        incoming.selection.collapsed &&
                        incoming.selection.start > 0 &&
                        newText[incoming.selection.start - 1] == '\n'
                    ) {
                        val cursorPos = incoming.selection.start
                        val beforeNewline = newText.substring(0, cursorPos - 1)
                        val prevLineStart = beforeNewline.lastIndexOf('\n').let { if (it < 0) 0 else it + 1 }
                        val prevLine = beforeNewline.substring(prevLineStart)
                        val baseIndent = prevLine.takeWhile { it == ' ' }
                        val trimmed = prevLine.trimEnd()
                        val extraIndent = if (trimmed.endsWith(":")) "    " else ""
                        val indentStr = baseIndent + extraIndent
                        if (indentStr.isNotEmpty()) {
                            val indentedText = newText.substring(0, cursorPos) + indentStr + newText.substring(cursorPos)
                            val nextCursor = cursorPos + indentStr.length
                            tfv = TextFieldValue(indentedText, TextRange(nextCursor))
                            onCodeChange(indentedText)
                            return@BasicTextField
                        }
                    }
                    tfv = incoming
                    if (incoming.text != oldText) {
                        onCodeChange(incoming.text)
                    }
                },
                onTextLayout = { layout = it },
                visualTransformation = syntaxTransformation,
                textStyle = TextStyle(
                    fontFamily = CodeFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 21.sp,
                    color = CodeSyntaxText,
                ),
                cursorBrush = SolidColor(CodeSyntaxNumber),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .testTag(testTag),
            )
        }

        // Quick-insert Python keyboard helper bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CodeEditorGutter)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val keys = listOf(
                Triple("⇥ Tab", "    ", 0),
                Triple(":", ":", 0),
                Triple("( )", "()", 1),
                Triple("[ ]", "[]", 1),
                Triple("{ }", "{}", 1),
                Triple("\" \"", "\"\"", 1),
                Triple("=", " = ", 0),
                Triple("print()", "print()", 1),
                Triple("for", "for i in range():", 2),
                Triple("if", "if :", 1),
                Triple("def", "def solve():\n    ", 6),
            )
            keys.forEach { (label, snippet, back) ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { insertSnippet(snippet, back) },
                ) {
                    Text(
                        text = label,
                        style = TextStyle(
                            fontFamily = CodeFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = CodeSyntaxText,
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}
