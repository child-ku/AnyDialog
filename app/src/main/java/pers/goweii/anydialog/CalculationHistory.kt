package pers.goweii.anydialog

import android.os.Parcel
import android.os.Parcelable

data class CalculationHistory(
    val id: Long,
    val expression: String,
    val result: String,
    val timestamp: Long
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readLong(),
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readLong()
    ) {
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeLong(id)
        parcel.writeString(expression)
        parcel.writeString(result)
        parcel.writeLong(timestamp)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<CalculationHistory> {
        override fun createFromParcel(parcel: Parcel): CalculationHistory {
            return CalculationHistory(parcel)
        }

        override fun newArray(size: Int): Array<CalculationHistory?> {
            return arrayOfNulls(size)
        }
    }
}