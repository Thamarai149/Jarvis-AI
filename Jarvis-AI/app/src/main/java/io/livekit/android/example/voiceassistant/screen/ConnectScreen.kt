package io.livekit.android.example.voiceassistant.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.livekit.android.example.voiceassistant.R
import io.livekit.android.example.voiceassistant.hardcodedToken
import io.livekit.android.example.voiceassistant.hardcodedUrl
import io.livekit.android.example.voiceassistant.sandboxID
import io.livekit.android.example.voiceassistant.ui.theme.ArcCyan
import io.livekit.android.example.voiceassistant.ui.theme.IronGold
import io.livekit.android.example.voiceassistant.ui.theme.IronRed
import io.livekit.android.example.voiceassistant.ui.theme.IronRedDark
import io.livekit.android.example.voiceassistant.ui.theme.SuitObsidian
import kotlinx.serialization.Serializable

@Serializable
object ConnectRoute

private val IRON_MAN_DIALOGUES = listOf(
    "\"I am Iron Man.\"",
    "\"Sometimes you gotta run before you can walk.\"",
    "\"At your service, sir. All systems are online.\"",
    "\"Genius, billionaire, playboy, philanthropist.\"",
    "\"I love you 3000.\"",
    "\"Just a rather very intelligent system.\""
)

@Composable
fun ConnectScreen(
    navigateToVoiceAssistant: (VoiceAssistantRoute) -> Unit
) {
    var quoteIndex by rememberSaveable { mutableIntStateOf(0) }
    val infiniteTransition = rememberInfiniteTransition(label = "hudPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        IronRedDark.copy(alpha = 0.55f),
                        SuitObsidian,
                        Color.Black
                    ),
                    radius = 950f
                )
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            // Animated Arc-Reactor & Armor Gold HUD ring + Iron Man mask
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(256.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                ) {
                    drawCircle(
                        color = IronRed.copy(alpha = glowAlpha * 0.25f),
                        radius = size.minDimension * 0.49f
                    )
                    drawCircle(
                        color = IronGold.copy(alpha = glowAlpha * 0.85f),
                        radius = size.minDimension * 0.47f,
                        style = Stroke(width = 3.5f)
                    )
                    drawCircle(
                        color = ArcCyan.copy(alpha = glowAlpha * 0.75f),
                        radius = size.minDimension * 0.42f,
                        style = Stroke(width = 2.2f)
                    )
                }

                Image(
                    painter = painterResource(R.drawable.iron_man_hero),
                    contentDescription = "Jarvis AI Iron Man mask",
                    modifier = Modifier.size(204.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "JARVIS AI",
                style = TextStyle(
                    color = IronGold,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 6.sp
                )
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "MARK LXXXV • ONLINE",
                style = TextStyle(
                    color = ArcCyan.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 3.sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            // Iconic Iron Man dialogue (tap to cycle)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .clickable {
                        quoteIndex = (quoteIndex + 1) % IRON_MAN_DIALOGUES.size
                    }
                    .padding(vertical = 8.dp)
            ) {
                AnimatedContent(
                    targetState = IRON_MAN_DIALOGUES[quoteIndex],
                    transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) },
                    label = "ironManDialogue"
                ) { dialogue ->
                    Text(
                        text = dialogue,
                        style = TextStyle(
                            color = Color(0xFFF5E6C8),
                            fontSize = 15.sp,
                            fontStyle = FontStyle.Italic,
                            fontFamily = FontFamily.Serif,
                            letterSpacing = 0.5.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            var hasError by rememberSaveable { mutableStateOf(false) }
            var isConnecting by remember { mutableStateOf(false) }

            AnimatedVisibility(hasError) {
                Text(
                    text = "Error connecting. Make sure your agent is properly configured and try again.",
                    color = Color(0xFFFF6B6B),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .padding(top = 8.dp)
                )
            }

            Spacer(Modifier.height(28.dp))

            Button(
                colors = ButtonDefaults.buttonColors(
                    containerColor = IronRed,
                    contentColor = IronGold
                ),
                border = BorderStroke(1.5.dp, IronGold.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth(0.74f)
                    .height(54.dp),
                onClick = {
                    val route = VoiceAssistantRoute(
                        sandboxId = sandboxID,
                        hardcodedUrl = hardcodedUrl,
                        hardcodedToken = hardcodedToken
                    )
                    navigateToVoiceAssistant(route)
                }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedVisibility(isConnecting) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = ArcCyan,
                                trackColor = Color.DarkGray,
                            )
                            Spacer(Modifier.size(10.dp))
                        }
                    }
                    Text(
                        text = if (isConnecting) "CONNECTING" else "START CALL",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = 3.sp,
                        )
                    )
                }
            }
        }
    }
}
