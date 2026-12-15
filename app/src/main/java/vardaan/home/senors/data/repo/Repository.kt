package vardaan.home.senors.data.repo

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object Repository {

    private lateinit var applicationScope: CoroutineScope
    private var _isBrokerDown = MutableStateFlow(Status.Up)
    private var isBrokerDown = _isBrokerDown.asStateFlow()
    private var _distanceFromWater = MutableStateFlow("115")
    private var distanceFromWater = _distanceFromWater.asStateFlow()
    private var _isWaterSensorDown = MutableStateFlow(Status.Up)
    private var isWaterSensorDown = _isWaterSensorDown.asStateFlow()
    private var lastMsgTimestamp = System.currentTimeMillis()

    fun init(applicationScope: CoroutineScope) {
        Repository.applicationScope = applicationScope
    }

    fun msgWatcher() = applicationScope.launch {

        while (true) {
            if (System.currentTimeMillis() - lastMsgTimestamp >= 15000) {
                setWaterSensorStatus(Status.Down)
                delay(5000)
            } else {
                setWaterSensorStatus(Status.Up)
                delay(15000)
            }
        }
    }

    fun setBrokerStatus(status: Status) {
        _isBrokerDown.value = status
    }

    fun getBrokerStatus() = isBrokerDown

    fun setWaterSensorStatus(status: Status) {
        _isWaterSensorDown.value = status
    }

    fun getWaterSensorStatus() = isWaterSensorDown

    fun updateDistance(x: String) {
        _distanceFromWater.value = x
    }

    fun getDistance() = distanceFromWater

    fun setLastMsgTimestamp() {
        lastMsgTimestamp = System.currentTimeMillis()
    }


}