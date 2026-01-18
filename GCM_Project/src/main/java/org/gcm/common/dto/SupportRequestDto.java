package org.gcm.common.dto;

import java.io.Serializable;
import java.util.Date;

public class SupportRequestDto implements Serializable {
    private Long requestId;
    private Long userId;
    private String subject;
    private String description;
    private String response;
    private String status;
    private Date createdDate;

    public SupportRequestDto(Long requestId, Long userId, String subject, String description, String response, String status, Date createdDate) {
        this.requestId = requestId;
        this.userId = userId;
        this.subject = subject;
        this.description = description;
        this.response = response;
        this.status = status;
        this.createdDate = createdDate;
    }

    // Getters
    public Long getRequestId() { return requestId; }
    public Long getUserId() { return userId; }
    public String getSubject() { return subject; }
    public String getDescription() { return description; }
    public String getResponse() { return response; }
    public String getStatus() { return status; }
    public Date getCreatedDate() { return createdDate; }
}
