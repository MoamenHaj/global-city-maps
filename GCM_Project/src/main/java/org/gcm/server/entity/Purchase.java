package org.gcm.server.entity;

import jakarta.persistence.*;
import java.sql.Timestamp;

@Entity
@Table(name = "purchase") // Matches migration: CREATE TABLE IF NOT EXISTS purchase
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "purchase_id")
    private Long purchaseId;

    @Column(name = "user_id", nullable = false) // Matches bigint NOT NULL
    private Long userId;

    @Column(name = "tour_id", nullable = false) // Matches bigint NOT NULL
    private Long tourId;

    @Column(name = "purchase_date", insertable = false, updatable = false)
    private Timestamp purchaseDate;

    public Purchase() {}

    public Purchase(Long userId, Long tourId) {
        this.userId = userId;
        this.tourId = tourId;
    }

    public Long getPurchaseId() { return purchaseId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getTourId() { return tourId; }
    public void setTourId(Long tourId) { this.tourId = tourId; }
    public Timestamp getPurchaseDate() { return purchaseDate; }
}