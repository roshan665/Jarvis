package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = JarvisOnBackground
) {
    val context = LocalContext.current
    
    // Split text by code blocks ```
    val parts = text.split("```")
    
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        parts.forEachIndexed { index, part ->
            if (index % 2 == 1) {
                // This is a Code block
                val lines = part.trim().lines()
                val lang = if (lines.isNotEmpty() && lines.first().length < 15 && !lines.first().contains(" ")) lines.first() else ""
                val code = if (lang.isNotEmpty()) lines.drop(1).joinToString("\n") else part.trim()
                
                CodeBlock(code = code, language = lang, context = context)
            } else {
                // This is standard or inline styled markdown text
                if (part.trim().isNotEmpty()) {
                    SelectionContainer {
                        val annotatedText = buildAnnotatedString {
                            var currentText = part
                            
                            // Simple parser for bullet points, headers, bold
                            val lines = currentText.lines()
                            lines.forEachIndexed { lineIdx, line ->
                                var formattedLine = line
                                val isHeader = formattedLine.startsWith("#")
                                val isBullet = formattedLine.trim().startsWith("-") || formattedLine.trim().startsWith("*")
                                
                                if (isHeader) {
                                    val level = formattedLine.takeWhile { it == '#' }.length
                                    val headerText = formattedLine.drop(level).trim()
                                    withStyle(
                                        style = SpanStyle(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (20 - level).coerceAtLeast(14).sp,
                                            color = JarvisCyan
                                        )
                                    ) {
                                        append(headerText)
                                    }
                                } else if (isBullet) {
                                    append("• ")
                                    val bulletText = if (formattedLine.trim().startsWith("-")) formattedLine.substringAfter("-").trim() else formattedLine.substringAfter("*").trim()
                                    appendBoldInline(bulletText, textColor)
                                } else {
                                    appendBoldInline(formattedLine, textColor)
                                }
                                
                                if (lineIdx < lines.lastIndex) {
                                    append("\n")
                                }
                            }
                        }
                        Text(
                            text = annotatedText,
                            color = textColor,
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }
    }
}

private fun AnnotatedString.Builder.appendBoldInline(text: String, defaultColor: Color) {
    val boldParts = text.split("**")
    boldParts.forEachIndexed { idx, bp ->
        if (idx % 2 == 1) {
            withStyle(
                style = SpanStyle(
                    fontWeight = FontWeight.Bold,
                    color = JarvisCyan
                )
            ) {
                append(bp)
            }
        } else {
            // Check for inline backticks code `code`
            val inlineCodeParts = bp.split("`")
            inlineCodeParts.forEachIndexed { cIdx, cp ->
                if (cIdx % 2 == 1) {
                    withStyle(
                        style = SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            background = Color(0x3300E5FF),
                            color = JarvisCyan
                        )
                    ) {
                        append(cp)
                    }
                } else {
                    withStyle(style = SpanStyle(color = defaultColor)) {
                        append(cp)
                    }
                }
            }
        }
    }
}

@Composable
fun CodeBlock(code: String, language: String, context: Context) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, JarvisCyan.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF070E1A)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = language.uppercase().ifEmpty { "CODE" },
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = JarvisTextMuted
                )
                IconButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Jarvis Code", code)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Code copied to clipboard", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Code",
                        tint = JarvisCyan,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF03070E))
                    .padding(10.dp)
            ) {
                SelectionContainer {
                    Text(
                        text = code,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = JarvisOnBackground
                    )
                }
            }
        }
    }
}
