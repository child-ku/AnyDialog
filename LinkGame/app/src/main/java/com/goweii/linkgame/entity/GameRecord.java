package com.goweii.linkgame.entity;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Generated;

@Entity
public class GameRecord {
    @Id(autoincrement = true)
    private Long id;
    private long startTime;
    private long endTime;
    private long useTime;
    private int score;
    private String date;

    @Generated(hash = 1156293553)
    public GameRecord(Long id, long startTime, long endTime, long useTime, int score, String date) {
        this.id = id;
        this.startTime = startTime;
        this.endTime = endTime;
        this.useTime = useTime;
        this.score = score;
        this.date = date;
    }

    @Generated(hash = 620714294)
    public GameRecord() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public long getUseTime() {
        return useTime;
    }

    public void setUseTime(long useTime) {
        this.useTime = useTime;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}