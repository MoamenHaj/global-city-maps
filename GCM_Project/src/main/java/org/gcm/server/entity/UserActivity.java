package org.gcm.server.entity;

import jakarta.persistence.*;
import java.sql.Timestamp;

@Entity
@Table(name = "user_activity")
public class UserActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "city_id")
    private Long cityId;

    @Column(name = "activity_type") // "VIEW" or "DOWNLOAD"
    private String activityType;

    @Column(name = "activity_date")
    private Timestamp activityDate;

    public UserActivity() {}

    public UserActivity(Long userId, Long cityId, String activityType) {
        this.userId = userId;
        this.cityId = cityId;
        this.activityType = activityType;
        this.activityDate = new Timestamp(System.currentTimeMillis());
    }
}
