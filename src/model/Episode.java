package model;

import java.time.LocalDateTime;

public abstract class Episode implements Publishable {
    private String id;
    private String title;
    private int durationMinutes;
    private EpisodeStatus status;
    private LocalDateTime scheduledDateTime;

    public Episode(String id, String title, int durationMinutes) {
        this.id = id;
        this.title = title;
        this.durationMinutes = durationMinutes;
        this.status = EpisodeStatus.DRAFT;
        this.scheduledDateTime = null;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public EpisodeStatus getStatus() {
        return status;
    }

    protected void setStatus(EpisodeStatus status) {
        this.status = status;
    }

    public LocalDateTime getScheduledDateTime() {
        return scheduledDateTime;
    }

    protected void setScheduledDateTime(LocalDateTime scheduledDateTime) {
        this.scheduledDateTime = scheduledDateTime;
    }

    @Override
    public void schedule(LocalDateTime dateTime) throws ScheduleConflictException {
        // Default implementation, will be overridden in repository for conflict check
        this.scheduledDateTime = dateTime;
        this.status = EpisodeStatus.SCHEDULED;
    }

    @Override
    public void publish(LocalDateTime now) {
        if (canPublish(now)) {
            this.status = EpisodeStatus.PUBLISHED;
        }
    }

    @Override
    public boolean canPublish(LocalDateTime now) {
        return this.status == EpisodeStatus.SCHEDULED && this.scheduledDateTime != null && this.scheduledDateTime.isBefore(now) || this.scheduledDateTime.isEqual(now);
    }

    public abstract String getTypeLabel();

    @Override
    public String toString() {
        String type = "[" + getTypeLabel() + "] ";
        String details = title + " (" + durationMinutes + " min) - " + status;
        if (scheduledDateTime != null) {
            details += " | " + scheduledDateTime;
        } else {
            details += " | Not scheduled";
        }
        return type + details;
    }
}