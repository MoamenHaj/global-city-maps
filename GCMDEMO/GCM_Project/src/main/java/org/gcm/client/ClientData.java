package org.gcm.client;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.gcm.common.dto.TourDto;
import java.util.HashSet;
import java.util.Set;

public class ClientData {
    // 1. The Singleton Instance (One memory for the whole app)
    private static ClientData instance;

    // 2. The Shared Data
    private ObservableList<TourDto> allTours = FXCollections.observableArrayList();
    private Set<Long> ownedTourIds = new HashSet<>();

  /*  private ClientData() {
        // Initialize with some dummy data so the app isn't empty
        allTours.add(new TourDto(1L, "Paris Classic", "The best of Paris", 50.0));
        allTours.add(new TourDto(2L, "London Royal", "Kings and Queens", 75.0));
        allTours.add(new TourDto(3L, "Rome History", "Colosseum tour", 40.0));

        // Simulate owning the first tour
        ownedTourIds.add(1L);
    }*/

    public static ClientData getInstance() {
        if (instance == null) instance = new ClientData();
        return instance;
    }

    // Getters
    public ObservableList<TourDto> getAllTours() { return allTours; }
    public Set<Long> getOwnedTourIds() { return ownedTourIds; }
}