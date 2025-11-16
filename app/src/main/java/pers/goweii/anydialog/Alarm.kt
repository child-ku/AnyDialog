package pers.goweii.anydialog

import android.os.Parcel
import android.os.Parcelable

data class Alarm(
    var id: Int = 0,
    var hour: Int = 0,
    var minute: Int = 0,
    var isEnabled: Boolean = true,
    var label: String? = null
) : Parcelable {

    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readByte() != 0.toByte(),
        parcel.readString()
    ) {
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(id)
        parcel.writeInt(hour)
        parcel.writeInt(minute)
        parcel.writeByte(if (isEnabled) 1 else 0)
        parcel.writeString(label)
    }

    override fun describeContents(): Int {
        return 0
    }

    fun getTimeString(): String {
        return String.format("%02d:%02d", hour, minute)
    }

    companion object CREATOR : Parcelable.Creator<Alarm> {
        override fun createFromParcel(parcel: Parcel): Alarm {
            return Alarm(parcel)
        }

        override fun newArray(size: Int): Array<Alarm?> {
            return arrayOfNulls(size)
        }
    }
}
