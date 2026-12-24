package io.livekit.android.example.voiceassistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.livekit.android.LiveKit
import io.livekit.android.example.voiceassistant.screen.ConnectRoute
import io.livekit.android.example.voiceassistant.screen.ConnectScreen
import io.livekit.android.example.voiceassistant.screen.VoiceAssistantRoute
import io.livekit.android.example.voiceassistant.screen.VoiceAssistantScreen
import io.livekit.android.example.voiceassistant.ui.theme.LiveKitVoiceAssistantExampleTheme
import io.livekit.android.example.voiceassistant.viewmodel.VoiceAssistantViewModel
import io.livekit.android.util.LoggingLevel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LiveKit.loggingLevel = LoggingLevel.DEBUG

        setContent {
            val navController = rememberNavController()
            LiveKitVoiceAssistantExampleTheme(dynamicColor = false) {
                Scaffold { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {

                        // Set up NavHost for the app
                        NavHost(navController, startDestination = ConnectRoute) {
                            // Screen 1: ConnectScreen
                            composable<ConnectRoute> {
                                ConnectScreen(navigateToVoiceAssistant = { _ ->
                                    val url = "wss://jarvis-2-0-1nkakx8t.livekit.cloud"
                                    val token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJleHAiOjE3ODQ1NDIwNzgsImlkZW50aXR5IjoicGFydGljaXBhbnQtYzAyMDBlOGMxNDA0IiwiaXNzIjoiQVBJbXE4dGhEem9lSDJDIiwibmFtZSI6InBhcnRpY2lwYW50LWMwMjAwZThjMTQwNCIsIm5iZiI6MTc4NDU0MTc3OCwic3ViIjoicGFydGljaXBhbnQtYzAyMDBlOGMxNDA0IiwidmlkZW8iOnsicm9vbSI6InRlc3Rfcm9vbSIsInJvb21Kb2luIjp0cnVlfX0.Cvo-3_aXyK8BuxkNm6W5BzY50mM8udOidix6Lx4Avw8"
                                    runOnUiThread {
                                        navController.navigate(
                                            VoiceAssistantRoute(
                                                sandboxId = sandboxID,
                                                hardcodedUrl = url,
                                                hardcodedToken = token
                                            )
                                        )
                                    }
                                })
                            }

                            // Screen 2: VoiceAssistantScreen
                            composable<VoiceAssistantRoute> {
                                val viewModel = viewModel<VoiceAssistantViewModel>()
                                VoiceAssistantScreen(
                                    viewModel = viewModel,
                                    onEndCall = {
                                        runOnUiThread { navController.navigateUp() }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}