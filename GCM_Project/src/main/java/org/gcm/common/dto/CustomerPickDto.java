package org.gcm.common.dto;

import java.io.Serializable;

public class CustomerPickDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String username;

    public CustomerPickDto(Long userId, String username) {
        this.userId = userId;
        this.username = username;
    }

    public Long getUserId() { return userId; }
    public String getUsername() { return username; }

    @Override
    public String toString() { return username; }
}
