/*
 * Copyright 2025 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.ai.edge.gallery.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.ai.edge.gallery.common.LatexText
import com.google.ai.edge.gallery.ui.theme.customColors
import com.halilibo.richtext.commonmark.Markdown
import com.halilibo.richtext.ui.CodeBlockStyle
import com.halilibo.richtext.ui.RichTextStyle
import com.halilibo.richtext.ui.material3.RichText
import com.halilibo.richtext.ui.string.RichTextStringStyle

/** Composable function to display Markdown-formatted text. */
@Composable
fun MarkdownText(
  text: String,
  modifier: Modifier = Modifier,
  smallFontSize: Boolean = false,
  textColor: Color = MaterialTheme.colorScheme.onSurface,
  linkColor: Color = MaterialTheme.customColors.linkColor,
) {
  val fontSize =
    if (smallFontSize) MaterialTheme.typography.bodyMedium.fontSize
    else MaterialTheme.typography.bodyLarge.fontSize
  val lineHeight = fontSize * if (smallFontSize) 1.4f else 1.5f
  // Las fórmulas en bloque se dibujan aparte (fracciones apiladas); el resto va como Markdown con
  // las fórmulas en línea pasadas a Unicode legible.
  val parts = remember(text) { LatexText.splitDisplayMath(text) }
  if (parts.size == 1 && !parts[0].isMath) {
    MarkdownContent(
      text = parts[0].text,
      modifier = modifier,
      fontSize = fontSize,
      lineHeight = lineHeight,
      textColor = textColor,
      linkColor = linkColor,
    )
    return
  }
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
    parts.forEach { part ->
      if (part.isMath) {
        MathFormula(
          latex = part.text,
          fontSize = fontSize * 0.95f,
          color = textColor,
          modifier = Modifier.fillMaxWidth(),
        )
      } else {
        MarkdownContent(
          text = part.text,
          modifier = Modifier.fillMaxWidth(),
          fontSize = fontSize,
          lineHeight = lineHeight,
          textColor = textColor,
          linkColor = linkColor,
        )
      }
    }
  }
}

@Composable
private fun MarkdownContent(
  text: String,
  modifier: Modifier,
  fontSize: TextUnit,
  lineHeight: TextUnit,
  textColor: Color,
  linkColor: Color,
) {
  val renderedText = remember(text) { LatexText.toReadable(text) }
  CompositionLocalProvider {
    ProvideTextStyle(
      value =
        TextStyle(
          fontSize = fontSize,
          lineHeight = lineHeight,
          color = textColor,
          letterSpacing = 0.2.sp,
        )
    ) {
      RichText(
        modifier = modifier,
        style =
          RichTextStyle(
            codeBlockStyle =
              CodeBlockStyle(
                textStyle =
                  TextStyle(
                    fontSize = MaterialTheme.typography.bodySmall.fontSize,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = MaterialTheme.typography.bodySmall.fontSize * 1.4f,
                  )
              ),
            stringStyle =
              RichTextStringStyle(linkStyle = TextLinkStyles(style = SpanStyle(color = linkColor))),
          ),
      ) {
        Markdown(content = renderedText)
      }
    }
  }
}

// @Preview(showBackground = true)
// @Composable
// fun MarkdownTextPreview() {
//   GalleryTheme {
//     MarkdownText(text = "*Hello World*\n**Good morning!!**")
//   }
// }
