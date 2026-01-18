package org.gcm.client.session;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.gcm.common.dto.TourDto;
import java.util.HashSet;
import java.util.Set;

public class ClientData {
    // 1. The Singleton Instance (One memory for the whole app)
    private static ClientData instance;


    private ObservableList<TourDto> allTours = FXCollections.observableArrayList();
    private Set<Long> ownedTourIds = new HashSet<>();

    public static ClientData getInstance() {
        if (instance == null) instance = new ClientData();
        return instance;
    }

    // Getters
    public ObservableList<TourDto> getAllTours() { return allTours; }
    public Set<Long> getOwnedTourIds() { return ownedTourIds; }
}