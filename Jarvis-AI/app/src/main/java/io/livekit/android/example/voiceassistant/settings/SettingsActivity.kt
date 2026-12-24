package io.livekit.android.example.voiceassistant.settings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class SettingsActivity : ComponentActivity() {
    private val vm: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(color = MaterialTheme.colorScheme.background) {
                val apiKey by vm.apiKey.collectAsState()
                val alwaysListen by vm.alwaysListen.collectAsState()
                val wakeWord by vm.wakeWord.collectAsState()

                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Jarvis Settings", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { vm.setApiKey(it) },
                        label = { Text("Gemini API Key") },
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                        Text(
                            text = "Or run the Python backend proxy ('agent.py') locally to securely tunnel API calls.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(onClick = { finish() }) {
                        Text(text = "Save and Close")
                    }
                }
            }
        }
    }
}
