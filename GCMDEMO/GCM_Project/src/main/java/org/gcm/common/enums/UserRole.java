package org.gcm.common.enums;

public enum UserRole {
    CUSTOMER,
    CONTENT_WORKER,  // ✅ Added this for Workers
    CONTENT_MANAGER, // This represents the "Manager" who approves requests
    ADMIN            // Admin
}