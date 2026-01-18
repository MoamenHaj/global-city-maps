package org.gcm.server.entity;

import jakarta.persistence.*;
import java.sql.Timestamp;

@Entity
@Table(name = "customer_city_access")
public class CustomerCityAccess {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "access_id")
    private Long accessId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "city_id", nullable = false)
    private Long cityId;

    @Column(name = "is_active", nullable = false)
    private boolean isActive;

    @Column(name = "start_at")
    private Timestamp startAt;

    @Column(name = "end_at")
    private Timestamp endAt;

    public CustomerCityAccess() {}

    public Long getAccessId() { return accessId; }
    public Long getCustomerId() { return customerId; }
    public Long getCityId() { return cityId; }
    public boolean isActive() { return isActive; }
    public Timestamp getStartAt() { return startAt; }
    public Timestamp getEndAt() { return endAt; }
}
