package org.gcm.common.dto;

import java.io.Serializable;

public class EmployeeCardDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String firstName;
    private String lastName;
    private String employeeNumber;
    private String email;
    private String role;

    public EmployeeCardDto(Long userId, String firstName, String lastName,
                           String employeeNumber, String email, String role) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.employeeNumber = employeeNumber;
        this.email = email;
        this.role = role;
    }

    public Long getUserId() { return userId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmployeeNumber() { return employeeNumber; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
}
