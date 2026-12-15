package vardaan.home.senors.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vardaan.home.senors.data.repo.Repository
import vardaan.home.senors.data.repo.Status

@Composable
fun MainScreen() {

    val tankHeight = 115f //remember to change repositories default distance before changing this

    Scaffold { paddingValues ->

        val brokerStatus = Repository.getBrokerStatus().collectAsState().value
        val waterSensorStatus = Repository.getWaterSensorStatus().collectAsState().value
        val distanceFromWater =
            Repository.getDistance().collectAsState().value.toFloatOrNull() ?: tankHeight

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxWidth()
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {

            if (brokerStatus == Status.Down) {
                Text(
                    text = "Broker Down",
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = MaterialTheme.typography.bodyLarge.fontWeight,
                    ),
                )
            } else {
                if (waterSensorStatus == Status.Down) {
                    Text(
                        text = "Water Sensor Down !",
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Box {

                    CircularProgressIndicator(
                        progress = { (1f - (distanceFromWater / tankHeight)) },
                        color = Color.Black,
                        strokeWidth = 5.dp,
                        modifier = Modifier
                            .size(100.dp)
                            .align(Alignment.Center)
                    )

                    Text(
                        text = "${((tankHeight - distanceFromWater) / tankHeight * 100).toInt()}",
                        modifier = Modifier.align(Alignment.Center)
                    )

                }
            }
        }
    }
}