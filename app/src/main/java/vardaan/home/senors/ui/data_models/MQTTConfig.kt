package vardaan.home.senors.ui.data_models

import android.os.Parcel
import android.os.Parcelable

data class MQTTConfig(
    val topic: String,
    val brokerIp: String,
    val qos: Int,
    val clientId: String
) : Parcelable {

    override fun describeContents(): Int {
        return 0
    }

    constructor(parcel: Parcel) : this(
        topic = parcel.readString() ?: "default-topic",
        brokerIp = parcel.readString() ?: "default-ip",
        qos = parcel.readInt(),
        clientId = parcel.readString() ?: "default-client",
    )

    override fun writeToParcel(
        parcel: Parcel,
        flags: Int
    ) {
        parcel.writeString(topic)
        parcel.writeString(brokerIp)
        parcel.writeInt(qos)
        parcel.writeString(clientId)
    }

    companion object CREATOR : Parcelable.Creator<MQTTConfig> {
        override fun createFromParcel(parcel: Parcel): MQTTConfig? {
            return MQTTConfig(parcel)
        }

        override fun newArray(size: Int): Array<out MQTTConfig?>? {
            return arrayOfNulls<MQTTConfig>(size);
        }

    }
}