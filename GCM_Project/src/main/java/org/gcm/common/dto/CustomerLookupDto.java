package org.gcm.common.dto;

import java.io.Serializable;

public class CustomerLookupDto implements Serializable {
    private Long userId;
    private String username;
    private String email;
    private String phone;

    public CustomerLookupDto(Long userId, String username, String email, String phone) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.phone = phone;
    }

    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    @Override
    public String toString() {
        return username;
    }
}
