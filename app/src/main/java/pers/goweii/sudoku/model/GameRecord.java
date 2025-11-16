package pers.goweii.sudoku.model;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Generated;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Property;

@Entity(nameInDb = "game_record")
public class GameRecord {
    @Id(autoincrement = true)
    private Long id;
    
    @Property(nameInDb = "start_time")
    private long startTime;
    
    @Property(nameInDb = "end_time")
    private long endTime;
    
    @Property(nameInDb = "elapsed_time")
    private long elapsedTime;
    
    @Property(nameInDb = "difficulty")
    private int difficulty;
    
    @Property(nameInDb = "is_won")
    private boolean isWon;
    
    @Property(nameInDb = "grid_data")
    private String gridData;
    
    @Property(nameInDb = "solution_data")
    private String solutionData;
    
    @Property(nameInDb = "moves_data")
    private String movesData;

    @Generated(hash = 335444311)
    public GameRecord(Long id, long startTime, long endTime, long elapsedTime, int difficulty, boolean isWon, String gridData, String solutionData, String movesData) {
        this.id = id;
        this.startTime = startTime;
        this.endTime = endTime;
        this.elapsedTime = elapsedTime;
        this.difficulty = difficulty;
        this.isWon = isWon;
        this.gridData = gridData;
        this.solutionData = solutionData;
        this.movesData = movesData;
    }

    @Generated(hash = 651595281)
    public GameRecord() {
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getStartTime() {
        return this.startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return this.endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public long getElapsedTime() {
        return this.elapsedTime;
    }

    public void setElapsedTime(long elapsedTime) {
        this.elapsedTime = elapsedTime;
    }

    public int getDifficulty() {
        return this.difficulty;
    }

    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;
    }

    public boolean getIsWon() {
        return this.isWon;
    }

    public void setIsWon(boolean isWon) {
        this.isWon = isWon;
    }

    public String getGridData() {
        return this.gridData;
    }

    public void setGridData(String gridData) {
        this.gridData = gridData;
    }

    public String getSolutionData() {
        return this.solutionData;
    }

    public void setSolutionData(String solutionData) {
        this.solutionData = solutionData;
    }

    public String getMovesData() {
        return this.movesData;
    }

    public void setMovesData(String movesData) {
        this.movesData = movesData;
    }

    public boolean isWon() {
        return isWon;
    }

    public void setWon(boolean won) {
        isWon = won;
    }
}
