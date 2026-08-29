package com.translink.api.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @Column(nullable = false)
    private String tenantId = "default";

    @Column(nullable = false)
    private String recipientUserId;

    @Column(nullable = false)
    private String type = "IN_APP";

    @Column(nullable = false)
    private String eventCode;

    @Column(nullable = false)
    private String title;

    private String body;
    private String entityType;
    private String entityId;
    private String deepLink;

    private boolean isRead = false;
    private LocalDateTime readAt;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Notification() {}

    public Notification(String tenantId, String recipientUserId, String eventCode, String title, String body, String entityType, String entityId) {
        this.tenantId = tenantId;
        this.recipientUserId = recipientUserId;
        this.eventCode = eventCode;
        this.title = title;
        this.body = body;
        this.entityType = entityType;
        this.entityId = entityId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getRecipientUserId() { return recipientUserId; }
    public void setRecipientUserId(String recipientUserId) { this.recipientUserId = recipientUserId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getEventCode() { return eventCode; }
    public void setEventCode(String eventCode) { this.eventCode = eventCode; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }

    public String getEntityId() { return entityId; }
    public void setEntityId(String entityId) { this.entityId = entityId; }

    public String getDeepLink() { return deepLink; }
    public void setDeepLink(String deepLink) { this.deepLink = deepLink; }

    // Kept as "isRead" in JSON — Jackson would otherwise emit "read" for this getter.
    @JsonProperty("isRead")
    public boolean isRead() { return isRead; }

    @JsonProperty("isRead")
    public void setRead(boolean read) { isRead = read; }

    public LocalDateTime getReadAt() { return readAt; }
    public void setReadAt(LocalDateTime readAt) { this.readAt = readAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
