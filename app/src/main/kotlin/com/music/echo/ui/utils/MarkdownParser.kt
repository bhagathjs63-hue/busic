package echo.music.iad1tya.ui.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle

/**
 * Parses markdown formatted text into an [AnnotatedString] supporting:
 * - **bold** text
 * - *italic* text
 * - `inline code`
 * - @mentions (styled with bold weight and optional accent color)
 * - [links](url) (interactive clickable URLs via [LinkAnnotation.Url])
 *
 * @param text The markdown string to parse.
 * @param primaryColor The accent color used for mentions and hyperlinks.
 * @return An [AnnotatedString] ready for rendering in Compose [androidx.compose.material3.Text].
 */
fun parseSimpleMarkdown(text: String, primaryColor: Color = Color.Unspecified): AnnotatedString {
  // Strip leading bullet marker if the item itself starts with one and normalize nested markdown
  // links (e.g. GitHub release [[user](url)](url))
  val cleanText =
    text
      .replace(Regex("^(?:[-*+•]|\\d+\\.)\\s+"), "")
      .replace(Regex("\\[\\[([^\\]]+)\\]\\(([^)]+)\\)\\](?:\\([^)]+\\))?"), "[$1]($2)")
  val pattern =
    Regex(
      "(\\*\\*(.*?)\\*\\*)|" + // 1, 2: **bold**
        "(\\*([^*]+)\\*)|" + // 3, 4: *italic*
        "(`([^`]+)`)|" + // 5, 6: `code`
        "(@[a-zA-Z0-9_-]+)|" + // 7: @username
        "(\\[([^\\]]+)\\]\\(([^)]+)\\))", // 8, 9, 10: [text](url)
    )

  return buildAnnotatedString {
    var currentIndex = 0
    val matches = pattern.findAll(cleanText)

    for (match in matches) {
      if (match.range.first > currentIndex) {
        append(cleanText.substring(currentIndex, match.range.first))
      }

      when {
        match.groups[1] != null -> { // **bold**
          withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(match.groups[2]!!.value) }
        }
        match.groups[3] != null -> { // *italic*
          withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(match.groups[4]!!.value) }
        }
        match.groups[5] != null -> { // `code`
          withStyle(SpanStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium)) {
            append(match.groups[6]!!.value)
          }
        }
        match.groups[7] != null -> { // @username
          withStyle(
            SpanStyle(
              fontWeight = FontWeight.SemiBold,
              color = if (primaryColor != Color.Unspecified) primaryColor else Color.Unspecified,
            ),
          ) {
            append(match.groups[7]!!.value)
          }
        }
        match.groups[8] != null -> { // [text](url)
          val linkText = match.groups[9]!!.value
          val linkUrl = match.groups[10]!!.value
          val linkStyle =
            TextLinkStyles(
              style =
                SpanStyle(
                  color =
                    if (primaryColor != Color.Unspecified) primaryColor else Color.Unspecified,
                  textDecoration = TextDecoration.Underline,
                ),
            )
          withLink(LinkAnnotation.Url(linkUrl, styles = linkStyle)) { append(linkText) }
        }
      }
      currentIndex = match.range.last + 1
    }

    if (currentIndex < cleanText.length) {
      append(cleanText.substring(currentIndex))
    }
  }
}

