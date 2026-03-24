package SparkAI.model;

import java.time.LocalDateTime;

public class ItemMatch {
    public enum Status { PENDING, CONFIRMED, REJECTED }

    private int id, lostItemId, foundItemId, score;
    private Status status;
    private LocalDateTime createdAt;
    // display helpers
    private String lostTitle, foundTitle;

    public ItemMatch() {}
    public ItemMatch(int lostItemId, int foundItemId, int score) {
        this.lostItemId = lostItemId; this.foundItemId = foundItemId;
        this.score = score; this.status = Status.PENDING;
    }

    public int getId()                        { return id; }
    public void setId(int id)                { this.id = id; }
    public int getLostItemId()                { return lostItemId; }
    public void setLostItemId(int l)         { this.lostItemId = l; }
    public int getFoundItemId()               { return foundItemId; }
    public void setFoundItemId(int f)        { this.foundItemId = f; }
    public int getScore()                     { return score; }
    public void setScore(int s)              { this.score = s; }
    public Status getStatus()                 { return status; }
    public void setStatus(Status s)          { this.status = s; }
    public LocalDateTime getCreatedAt()       { return createdAt; }
    public void setCreatedAt(LocalDateTime d){ this.createdAt = d; }
    public String getLostTitle()              { return lostTitle; }
    public void setLostTitle(String t)       { this.lostTitle = t; }
    public String getFoundTitle()             { return foundTitle; }
    public void setFoundTitle(String t)      { this.foundTitle = t; }
}
