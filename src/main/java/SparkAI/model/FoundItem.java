package SparkAI.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class FoundItem {
    public enum Status { AVAILABLE, CLAIMED, CLOSED }

    private int id;
    private int userId;
    private String title, category, description, location, imagePath;
    private LocalDate dateFound;
    private Status status;
    private LocalDateTime createdAt;
    private String reporterName;

    public FoundItem() {}
    public FoundItem(int userId, String title, String category,
                     String description, String location, LocalDate dateFound) {
        this.userId = userId; this.title = title; this.category = category;
        this.description = description; this.location = location;
        this.dateFound = dateFound; this.status = Status.AVAILABLE;
    }

    public int getId()                        { return id; }
    public void setId(int id)                { this.id = id; }
    public int getUserId()                    { return userId; }
    public void setUserId(int u)             { this.userId = u; }
    public String getTitle()                  { return title; }
    public void setTitle(String t)           { this.title = t; }
    public String getCategory()               { return category; }
    public void setCategory(String c)        { this.category = c; }
    public String getDescription()            { return description; }
    public void setDescription(String d)     { this.description = d; }
    public String getLocation()               { return location; }
    public void setLocation(String l)        { this.location = l; }
    public String getImagePath()              { return imagePath; }
    public void setImagePath(String i)       { this.imagePath = i; }
    public LocalDate getDateFound()           { return dateFound; }
    public void setDateFound(LocalDate d)    { this.dateFound = d; }
    public Status getStatus()                 { return status; }
    public void setStatus(Status s)          { this.status = s; }
    public LocalDateTime getCreatedAt()       { return createdAt; }
    public void setCreatedAt(LocalDateTime d){ this.createdAt = d; }
    public String getReporterName()           { return reporterName; }
    public void setReporterName(String n)    { this.reporterName = n; }
}
