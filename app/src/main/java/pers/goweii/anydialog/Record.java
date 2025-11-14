package pers.goweii.anydialog;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Generated;
import org.greenrobot.greendao.annotation.Id;

@Entity
public class Record {
    @Id(autoincrement = true)
    private Long id;
    private String path;
    private long duration;
    private long time;

    @Generated(hash = 1894914710)
    public Record(Long id, String path, long duration, long time) {
        this.id = id;
        this.path = path;
        this.duration = duration;
        this.time = time;
    }

    @Generated(hash = 477726293)
    public Record() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }
}