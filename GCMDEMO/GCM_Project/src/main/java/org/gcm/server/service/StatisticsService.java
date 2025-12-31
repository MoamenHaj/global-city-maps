package org.gcm.server.service;

import org.gcm.common.dto.DailyStatisticsDto;
import org.gcm.server.entity.AppUser;
import org.gcm.server.repo.GcmRepository;
import org.hibernate.Session;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class StatisticsService {

    private static StatisticsService instance;
    private final GcmRepository repository;

    private StatisticsService() {
        this.repository = GcmRepository.getInstance();
    }

    public static StatisticsService getInstance() {
        if (instance == null) instance = new StatisticsService();
        return instance;
    }

    public DailyStatisticsDto getDailyStatistics(Long userId, LocalDate date) throws IllegalAccessException {
        AppUser admin = repository.findById(AppUser.class, userId);
        if (admin == null || "CUSTOMER".equals(admin.getRole())) {
            throw new IllegalAccessException("Access Denied");
        }

        LocalDateTime startLdt = date.atStartOfDay();
        LocalDateTime endLdt = date.atTime(LocalTime.MAX);

        Timestamp start = Timestamp.valueOf(startLdt);
        Timestamp end = Timestamp.valueOf(endLdt);

        try (Session session = repository.openSession()) {

            Long purchases = session.createQuery(
                            "SELECT COUNT(p) FROM Purchase p WHERE p.purchaseDate BETWEEN :s AND :e",
                            Long.class
                    ).setParameter("s", start)
                    .setParameter("e", end)
                    .uniqueResult();

            Long reqCreated = session.createQuery(
                            "SELECT COUNT(r) FROM ModificationRequest r WHERE r.requestDate BETWEEN :s AND :e",
                            Long.class
                    ).setParameter("s", start)
                    .setParameter("e", end)
                    .uniqueResult();

            Double revenue = session.createQuery(
                            "SELECT COALESCE(SUM(t.price), 0) " +
                                    "FROM Purchase p, Tour t " +
                                    "WHERE p.tourId = t.tourId AND p.purchaseDate BETWEEN :s AND :e",
                            Double.class
                    ).setParameter("s", start)
                    .setParameter("e", end)
                    .uniqueResult();

            return new DailyStatisticsDto(
                    date,
                    0, 0,                               // totalLogins, totalToursViewed (if you don’t track them yet)
                    purchases == null ? 0 : purchases,
                    reqCreated == null ? 0 : reqCreated,
                    0,                                  // totalRequestsApproved (if you don’t track it yet)
                    revenue == null ? 0.0 : revenue
            );
        }
    }
}
