package org.gcm.client.session;

import org.gcm.common.dto.TourDto;
import org.gcm.common.dto.UserDto;

public class ClientSession {
    private static ClientSession instance;
    private UserDto user;

    private ClientSession() {}

    public static ClientSession getInstance() {
        if (instance == null) {
            instance = new ClientSession();
        }
        return instance;
    }
    public static Long getCurrentUserId() {
        UserDto u = getInstance().getUser();
        return (u == null) ? null : u.getId();
    }
    private TourDto pendingPurchaseTour;
    public void setPendingPurchaseTour(TourDto t){ pendingPurchaseTour = t; }
    public TourDto getPendingPurchaseTour(){ return pendingPurchaseTour; }
    public void clearPendingPurchaseTour(){ pendingPurchaseTour = null; }

    public void setUser(UserDto user) {
        this.user = user;
    }

    public UserDto getUser() {
        return user;
    }

    public void logout() {
        this.user = null;
    }
}