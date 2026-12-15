package vardaan.home.senors.ui.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttException
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import vardaan.home.senors.data.repo.Repository
import vardaan.home.senors.data.repo.Status
import vardaan.home.senors.ui.data_models.MQTTConfig

class MqttService : Service() {

    private val tag = "MQTT-Service"
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val persistence: MemoryPersistence = MemoryPersistence()

    override fun onCreate() {
        super.onCreate()
        Repository.msgWatcher()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        Toast.makeText(
            this,
            "MQTT service up ...",
            Toast.LENGTH_SHORT
        ).show()

        serviceScope.launch {

            val config = MQTTConfig(
                "sensors/water-sensor",
                "tcp://harsh-raspberry-pi-0wh.local:1883",
                2,
                "WS-Monitor"
            )

            val ESP8266WS = MqttClient(
                config.brokerIp,
                config.clientId,
                persistence
            )
            try {

                Repository.setBrokerStatus(Status.Up)
                val connOpts = MqttConnectOptions()
                connOpts.isCleanSession = true
                ESP8266WS.connect(connOpts)

                ESP8266WS.setCallback(object : MqttCallback {

                    override fun connectionLost(error: Throwable?) {
                        error?.let {
                            Log.d(
                                tag,
                                "Something went wrong! ${it.message}"
                            )
                        }
                        Repository.setBrokerStatus(Status.Down)
                    }

                    override fun messageArrived(
                        topic: String?,
                        msg: MqttMessage?
                    ) {
                        Repository.setWaterSensorStatus(Status.Up)
                        Repository.updateDistance(msg.let { msg.toString() })
                        Repository.setLastMsgTimestamp()
                    }

                    override fun deliveryComplete(p0: IMqttDeliveryToken?) {}
                })
                ESP8266WS.subscribe(config.topic)

            } catch (me: MqttException) {

                withContext(Dispatchers.Main) {
                    println("${me.message} :  ${me.cause}")
                    Toast.makeText(
                        this@MqttService,
                        "${me.message} : ${me.cause}",
                        Toast.LENGTH_SHORT
                    ).show()
                    Repository.setBrokerStatus(Status.Down)
                }
            }
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onDestroy() {
        serviceScope.cancel()
    }

}