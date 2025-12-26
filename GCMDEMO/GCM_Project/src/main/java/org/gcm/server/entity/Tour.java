package org.gcm.server.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tour")
public class Tour {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tour_id")
    private Long tourId;

    @Column(name = "city_id")
    private Long cityId;

    @Column(name = "tour_name")
    private String tourName;

    @Column(name = "general_desc")
    private String description;

    @Column(name = "price")
    private double price;

    @Column(name = "is_active")
    private boolean isActive = true;

    // -----------------------------------------------------------
    // 🚨 MAJOR CHANGE HERE: Switched from @ManyToMany to @OneToMany
    // -----------------------------------------------------------

    // We now point to 'TourStop' instead of 'Poi' directly.
    // 'mappedBy = "tour"' means the TourStop class has a field named 'tour' that owns the link.
    // 'orphanRemoval = true' means if you remove a stop from this list, it is DELETED from the DB.
    @OneToMany(mappedBy = "tour", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("stopOrder ASC") // Automatically sorts the list by the stop_order column
    private List<TourStop> stops = new ArrayList<>();

    // Keep the Map relationship (we will refine this in later steps if needed)
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "map_id", referencedColumnName = "id")
    private MapEntity map;

    // --- Constructors ---
    public Tour() {}

    public Tour(Long cityId, String tourName, String description, double price) {
        this.cityId = cityId;
        this.tourName = tourName;
        this.description = description;
        this.price = price;
        this.isActive = true;
    }

    // --- Getters and Setters ---

    public Long getTourId() { return tourId; }
    public void setTourId(Long tourId) { this.tourId = tourId; }

    public Long getCityId() { return cityId; }
    public void setCityId(Long cityId) { this.cityId = cityId; }

    public String getTourName() { return tourName; }
    public void setTourName(String tourName) { this.tourName = tourName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    // --- New Methods for Stops ---

    public List<TourStop> getStops() {
        return stops;
    }

    public void setStops(List<TourStop> stops) {
        this.stops = stops;
    }

    /**
     * Helper method to add a stop easily.
     * Handles the bi-directional relationship (sets the tour inside the stop).
     */
    public void addStop(Poi poi, int minutes) {
        // Calculate the next order number automatically
        int nextOrder = this.stops.size() + 1;

        TourStop newStop = new TourStop(this, poi, nextOrder, minutes);
        this.stops.add(newStop);
    }

    public MapEntity getMap() { return map; }
    public void setMap(MapEntity map) { this.map = map; }
}