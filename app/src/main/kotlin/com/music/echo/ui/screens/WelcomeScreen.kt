package echo.music.iad1tya.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import echo.music.iad1tya.constants.WelcomeSeenKey
import echo.music.iad1tya.utils.dataStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val WelcomeInk = Color(0xFF05030A)
private val GlowViolet = Color(0xFF7C4DFF)
private val GlowMagenta = Color(0xFFD6336C)
private val GlowCyan = Color(0xFF3DDCFF)

/**
 * Full-screen first-launch welcome. Draws on top of the app until the person presses the button,
 * then remembers that it has been shown.
 */
@Composable
fun WelcomeOverlay() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var seen by remember { mutableStateOf<Boolean?>(null) }

  LaunchedEffect(Unit) {
    seen =
      try {
        context.dataStore.data.first()[WelcomeSeenKey] ?: false
      } catch (e: Exception) {
        true
      }
  }

  AnimatedVisibility(
    visible = seen == false,
    enter = EnterTransition.None,
    exit = fadeOut(tween(600)) + scaleOut(targetScale = 1.08f, animationSpec = tween(600)),
  ) {
    WelcomeScreen(
      onStart = {
        seen = true
        scope.launch { context.dataStore.edit { it[WelcomeSeenKey] = true } }
      }
    )
  }
}

@Composable
private fun WelcomeScreen(onStart: () -> Unit) {
  val transition = rememberInfiniteTransition(label = "welcome")
  val drift1 by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Reverse),
      label = "drift1",
    )
  val drift2 by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(13000, easing = LinearEasing), RepeatMode.Reverse),
      label = "drift2",
    )
  val drift3 by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Reverse),
      label = "drift3",
    )
  val pulse by
    transition.animateFloat(
      initialValue = 0.4f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "pulse",
    )

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(WelcomeInk, Color(0xFF0A0614), WelcomeInk)))
        // swallow touches so the app underneath can't be tapped
        .pointerInput(Unit) { detectTapGestures {} }
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      glowOrb(GlowViolet, w * (0.15f + 0.7f * drift1), h * (0.22f + 0.12f * drift2), w * 0.9f, 0.20f + 0.30f * pulse)
      glowOrb(GlowMagenta, w * (0.85f - 0.7f * drift2), h * (0.75f - 0.15f * drift3), w * 0.8f, 0.14f + 0.22f * pulse)
      glowOrb(GlowCyan, w * (0.3f + 0.4f * drift3), h * (0.5f + 0.1f * drift1), w * 0.55f, 0.08f + 0.12f * pulse)
    }

    Column(
      modifier = Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Slugline()
      Spacer(Modifier.height(28.dp))
      BrandWord(word = "BUSIC", glow = pulse)
      Spacer(Modifier.height(20.dp))
      Equalizer(modifier = Modifier.fillMaxWidth().height(96.dp))
      Spacer(Modifier.height(28.dp))
      Tagline()
      Spacer(Modifier.height(48.dp))
      StartButton(onClick = onStart, glow = pulse)
    }
  }
}

private fun DrawScope.glowOrb(color: Color, cx: Float, cy: Float, radius: Float, alpha: Float) {
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(color.copy(alpha = alpha), Color.Transparent),
        center = Offset(cx, cy),
        radius = radius,
      ),
    radius = radius,
    center = Offset(cx, cy),
  )
}

/** Screenplay slugline that types itself out, with a blinking cursor. */
@Composable
private fun Slugline() {
  val full = "FADE IN:\nINT. YOUR HEADPHONES - NIGHT"
  var shown by remember { mutableStateOf(0) }
  LaunchedEffect(Unit) {
    delay(500)
    for (i in 1..full.length) {
      shown = i
      delay(if (full[i - 1] == '\n') 350L else 55L)
    }
  }
  val cursor by
    rememberInfiniteTransition(label = "cursor")
      .animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "cursorBlink",
      )
  Text(
    text = full.take(shown) + if (cursor > 0.5f) "_" else " ",
    style = MaterialTheme.typography.bodyMedium,
    color = Color.White.copy(alpha = 0.7f),
    modifier = Modifier.fillMaxWidth(),
  )
}

/** The app name, one glowing letter at a time. */
@Composable
private fun BrandWord(word: String, glow: Float) {
  Row(horizontalArrangement = Arrangement.Center) {
    word.forEachIndexed { index, letter ->
      val appear = remember { Animatable(0f) }
      LaunchedEffect(Unit) {
        delay(1200L + index * 140L)
        appear.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
      }
      Text(
        text = letter.toString(),
        modifier =
          Modifier.graphicsLayer {
            alpha = appear.value
            translationY = (1f - appear.value) * 60f
            scaleX = 0.8f + 0.2f * appear.value
            scaleY = 0.8f + 0.2f * appear.value
          },
        style =
          MaterialTheme.typography.displayLarge.copy(
            fontSize = 60.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            letterSpacing = 4.sp,
            shadow =
              Shadow(
                color = GlowViolet.copy(alpha = 0.4f + 0.6f * glow),
                offset = Offset.Zero,
                blurRadius = 28f + 24f * glow,
              ),
          ),
      )
    }
  }
}

/** A row of bouncing bars with a soft glow behind each one. */
@Composable
private fun Equalizer(modifier: Modifier = Modifier) {
  val transition = rememberInfiniteTransition(label = "eq")
  val bars = 21
  val levels =
    (0 until bars).map { i ->
      transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.45f + 0.55f * (((i * 37) % 10) / 10f),
        animationSpec =
          infiniteRepeatable(
            tween(500 + (i * 83) % 700, easing = FastOutSlowInEasing),
            RepeatMode.Reverse,
          ),
        label = "bar$i",
      )
    }

  Canvas(modifier = modifier) {
    val slot = size.width / bars
    val barWidth = slot * 0.45f
    levels.forEachIndexed { i, level ->
      val barHeight = size.height * level.value
      val x = slot * i + (slot - barWidth) / 2f
      val top = (size.height - barHeight) / 2f
      val color = lerp(GlowViolet, GlowMagenta, i / (bars - 1f))
      drawRoundRect(
        color = color.copy(alpha = 0.25f),
        topLeft = Offset(x - barWidth * 0.5f, top - 6f),
        size = Size(barWidth * 2f, barHeight + 12f),
        cornerRadius = CornerRadius(barWidth),
      )
      drawRoundRect(
        brush =
          Brush.verticalGradient(
            colors = listOf(color, GlowCyan.copy(alpha = 0.85f)),
            startY = top,
            endY = top + barHeight,
          ),
        topLeft = Offset(x, top),
        size = Size(barWidth, barHeight),
        cornerRadius = CornerRadius(barWidth / 2f),
      )
    }
  }
}

@Composable
private fun Tagline() {
  val appear = remember { Animatable(0f) }
  LaunchedEffect(Unit) {
    delay(2300)
    appear.animateTo(1f, tween(900))
  }
  Text(
    text = "Your music. Uncut.",
    style = MaterialTheme.typography.titleMedium,
    color = Color.White.copy(alpha = 0.6f),
    modifier = Modifier.graphicsLayer { alpha = appear.value },
  )
}

@Composable
private fun StartButton(onClick: () -> Unit, glow: Float) {
  val appear = remember { Animatable(0f) }
  LaunchedEffect(Unit) {
    delay(2800)
    appear.animateTo(1f, tween(800))
  }
  val shape = RoundedCornerShape(50)
  Box(
    modifier =
      Modifier.graphicsLayer {
          alpha = appear.value
          translationY = (1f - appear.value) * 40f
        }
        .drawBehind {
          drawRoundRect(
            color = GlowViolet.copy(alpha = 0.35f * glow),
            topLeft = Offset(-14f, -14f),
            size = Size(size.width + 28f, size.height + 28f),
            cornerRadius = CornerRadius(size.height),
          )
        }
        .background(Color.White.copy(alpha = 0.06f), shape)
        .border(1.5.dp, Brush.horizontalGradient(listOf(GlowViolet, GlowCyan)), shape)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onClick,
        )
        .padding(horizontal = 40.dp, vertical = 16.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = "PRESS PLAY",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = Color.White,
      letterSpacing = 3.sp,
    )
  }
}
