package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintTintSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private sealed interface MuftiBlock {
    data class Heading(val text: String) : MuftiBlock
    data class ArabicVerse(val text: String) : MuftiBlock
    data class BulletItem(val text: String) : MuftiBlock
    data class Paragraph(val text: String) : MuftiBlock
}

@Composable
fun MuftiFormattedMessage(
    rawText: String,
    modifier: Modifier = Modifier
) {
    val blocks = remember(rawText) { parseMuftiBlocks(rawText) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is MuftiBlock.Heading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .height(16.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(EmeraldPrimary)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = parseInlineMarkdown(block.text, EmeraldDark),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDark
                        )
                    }
                }

                is MuftiBlock.ArabicVerse -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MintTintSurface,
                        border = BorderStroke(1.dp, MintBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = block.text,
                            fontFamily = ArabicFontFamily,
                            fontSize = 20.sp,
                            lineHeight = 34.sp,
                            color = TextPrimary,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }

                is MuftiBlock.BulletItem -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(EmeraldPrimary)
                        )
                        Spacer(Modifier.width(9.dp))
                        Text(
                            text = parseInlineMarkdown(block.text, TextPrimary),
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 22.sp,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                is MuftiBlock.Paragraph -> {
                    val isClosing = block.text.contains("Wallahu A'lam", ignoreCase = true) ||
                        block.text.contains("ওয়াল্লাহু আ'লাম")
                    if (isClosing) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldSoft.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, GoldBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = parseInlineMarkdown(block.text, TextPrimary),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    } else {
                        Text(
                            text = parseInlineMarkdown(block.text, TextPrimary),
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 22.sp,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

private fun parseMuftiBlocks(raw: String): List<MuftiBlock> {
    val result = mutableListOf<MuftiBlock>()
    val lines = raw.replace("\r\n", "\n").lines()
    val paragraphBuffer = StringBuilder()

    fun flushParagraph() {
        val text = paragraphBuffer.toString().trim()
        if (text.isNotBlank()) {
            result.add(MuftiBlock.Paragraph(text))
        }
        paragraphBuffer.clear()
    }

    for (rawLine in lines) {
        val line = rawLine.trim()
        if (line.isBlank()) {
            flushParagraph()
            continue
        }
        when {
            line.startsWith("### ") || line.startsWith("## ") || line.startsWith("# ") -> {
                flushParagraph()
                val headingText = line.trimStart('#').trim()
                if (headingText.isNotBlank()) {
                    result.add(MuftiBlock.Heading(headingText))
                }
            }

            isPredominantlyArabic(line) -> {
                flushParagraph()
                result.add(MuftiBlock.ArabicVerse(line.trim('"', '“', '”', '*')))
            }

            line.startsWith("- ") || line.startsWith("* ") || line.startsWith("• ") -> {
                flushParagraph()
                result.add(MuftiBlock.BulletItem(line.substring(2).trim()))
            }

            Regex("^\\d+\\.\\s+.*").matches(line) -> {
                flushParagraph()
                result.add(MuftiBlock.BulletItem(line))
            }

            else -> {
                if (paragraphBuffer.isNotEmpty()) paragraphBuffer.append('\n')
                paragraphBuffer.append(line)
            }
        }
    }
    flushParagraph()
    return result
}

private fun isPredominantlyArabic(line: String): Boolean {
    val letters = line.filter { it.isLetter() }
    if (letters.length < 6) return false
    val arabicLetters = letters.count { ch -> ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' }
    return arabicLetters * 100 / letters.length >= 60
}

private fun parseInlineMarkdown(text: String, baseColor: Color): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        val n = text.length
        while (i < n) {
            when {
                i + 1 < n && text[i] == '*' && text[i + 1] == '*' -> {
                    val end = text.indexOf("**", startIndex = i + 2)
                    if (end > i + 2) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = baseColor)) {
                            append(text.substring(i + 2, end))
                        }
                        i = end + 2
                    } else {
                        append(text[i])
                        i++
                    }
                }

                text[i] == '*' -> {
                    val end = text.indexOf('*', startIndex = i + 1)
                    if (end > i + 1 && !text.substring(i + 1, end).contains('\n')) {
                        val inner = text.substring(i + 1, end)
                        val isRef = inner.startsWith("(") && inner.endsWith(")")
                        withStyle(
                            SpanStyle(
                                fontStyle = FontStyle.Italic,
                                color = if (isRef) GoldAccent else TextSecondary,
                                fontWeight = if (isRef) FontWeight.Medium else FontWeight.Normal
                            )
                        ) {
                            append(inner)
                        }
                        i = end + 1
                    } else {
                        append(text[i])
                        i++
                    }
                }

                else -> {
                    append(text[i])
                    i++
                }
            }
        }
    }
}
