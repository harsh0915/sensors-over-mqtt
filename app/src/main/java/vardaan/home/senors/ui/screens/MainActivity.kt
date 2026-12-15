package vardaan.home.senors.ui.screens

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import vardaan.home.senors.ui.service.MqttService
import vardaan.home.senors.ui.theme.VardaanSensorsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        startMQTT()

        setContent {
            VardaanSensorsTheme {
                MainScreen()
            }
        }
    }

    private fun startMQTT() {
        val intent = Intent(
            this,
            MqttService::class.java
        )

        startService(intent)
    }
}
