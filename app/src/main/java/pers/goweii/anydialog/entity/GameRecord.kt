package pers.goweii.anydialog.entity

import org.greenrobot.greendao.annotation.Entity
import org.greenrobot.greendao.annotation.Generated
import org.greenrobot.greendao.annotation.Id
import org.greenrobot.greendao.annotation.Transient

@Entity
class GameRecord {
    @Id(autoincrement = true)
    var id: Long = 0
    var startTime: Long = 0
    var endTime: Long = 0
    var duration: Long = 0
    var winner: Int = 0 // 0: 黑方赢, 1: 白方赢, 2: 和局
    var blackName: String = "黑方"
    var whiteName: String = "白方"
    var date: String = ""

    @Generated(hash = 1723833727)
    constructor(id: Long, startTime: Long, endTime: Long, duration: Long, winner: Int, blackName: String, whiteName: String, date: String) {
        this.id = id
        this.startTime = startTime
        this.endTime = endTime
        this.duration = duration
        this.winner = winner
        this.blackName = blackName
        this.whiteName = whiteName
        this.date = date
    }

    @Generated(hash = 294267444)
    constructor() {}
}