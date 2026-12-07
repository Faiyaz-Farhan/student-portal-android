package com.studentportal.android.model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class Notice {
    private String id;
    private String title;
    private String content;
    private String authorId;
    private String targetRole;
    private NoticePriority priority;
    private String createdAt;
    private boolean active;

    public Notice() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(new Date());
        this.priority = NoticePriority.NORMAL;
        this.targetRole = "ALL";
        this.active = true;
    }

    public Notice(String title, String content, String authorId, String targetRole, NoticePriority priority) {
        this();
        this.title = title;
        this.content = content;
        this.authorId = authorId;
        this.targetRole = targetRole;
        this.priority = priority;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getAuthorId() { return authorId; }
    public void setAuthorId(String authorId) { this.authorId = authorId; }

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }

    public NoticePriority getPriority() { return priority; }
    public void setPriority(NoticePriority priority) { this.priority = priority; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
