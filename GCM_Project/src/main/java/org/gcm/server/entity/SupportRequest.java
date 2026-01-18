package org.gcm.server.entity;

import jakarta.persistence.*; // CHANGED FROM javax.persistence
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "support_request")
public class SupportRequest implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Long requestId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "query_subject")
    private String subject;

    @Column(name = "description")
    private String description;

    @Column(name = "response")
    private String response;

    @Column(name = "status")
    private String status; // OPEN, CLOSED, TREATED_BY_BOT

    @Column(name = "created_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdDate;

    public SupportRequest() {}

    public SupportRequest(Long userId, String subject, String description, String response, String status) {
        this.userId = userId;
        this.subject = subject;
        this.description = description;
        this.response = response;
        this.status = status;
        this.createdDate = new Date();
    }

    // Getters and Setters
    public Long getRequestId() { return requestId; }
    public Long getUserId() { return userId; }
    public String getSubject() { return subject; }
    public String getDescription() { return description; }
    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Date getCreatedDate() { return createdDate; }
}