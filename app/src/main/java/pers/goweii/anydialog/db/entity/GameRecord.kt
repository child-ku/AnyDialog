package pers.goweii.anydialog.db.entity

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
    var winner: Int = 0 // 0: 平局, 1: 红方, 2: 黑方
    var recordContent: String = "" // 存储走棋记录，格式：时间戳,红/黑,起始位置,目标位置

    @Transient
    var isSelected: Boolean = false

    @Generated(hash = 1455999534)
    constructor(id: Long, startTime: Long, endTime: Long, duration: Long, winner: Int, recordContent: String) {
        this.id = id
        this.startTime = startTime
        this.endTime = endTime
        this.duration = duration
        this.winner = winner
        this.recordContent = recordContent
    }

    @Generated(hash = 602703282)
    constructor()
}
