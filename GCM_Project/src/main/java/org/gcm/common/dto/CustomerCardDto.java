package org.gcm.common.dto;

import java.io.Serializable;
import java.util.List;

public class CustomerCardDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String username;
    private String email;
    private String phone;

    private String firstName;
    private String lastName;

    // מנהלת רואה בעיקר purchases; לקוחה יכולה לראות גם הכל
    private List<PurchaseReportDto> purchases;

    public CustomerCardDto(Long userId, String email, String username, String phone,
                           List<PurchaseReportDto> purchases) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.firstName = firstName;
        this.lastName = lastName;
        this.purchases = purchases;
    }

    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public List<PurchaseReportDto> getPurchases() { return purchases; }

    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setUsername (String username) {this.username=username; }

}
