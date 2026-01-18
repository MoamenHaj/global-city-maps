package org.gcm.server.service;

import org.gcm.common.dto.PeriodicalReportDto;
import org.gcm.server.repo.GcmRepository;
import org.hibernate.Session;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;

public class ReportService {

    private static ReportService instance;
    private final GcmRepository repository;

    private ReportService() {
        this.repository = GcmRepository.getInstance();
    }

    public static ReportService getInstance() {
        if (instance == null) instance = new ReportService();
        return instance;
    }

    public PeriodicalReportDto generateReport(Long cityId, LocalDate from, LocalDate to) {
        // Convert Dates to Timestamps
        Timestamp start = Timestamp.valueOf(from.atStartOfDay());
        Timestamp end = Timestamp.valueOf(to.atTime(LocalTime.MAX));

        String cityName = (cityId == null) ? "All Cities" : "City ID " + cityId; // Ideally fetch real name

        try (Session session = repository.openSession()) {

            // 1. Number of Maps
            // If cityId is null, count ALL maps. If specific, count maps for that city.
            String hqlMaps = "SELECT COUNT(cm) FROM CityMap cm WHERE cm.isActive = true";
            if (cityId != null) hqlMaps += " AND cm.cityId = :cid";

            var queryMaps = session.createQuery(hqlMaps, Long.class);
            if (cityId != null) queryMaps.setParameter("cid", cityId);
            Long totalMaps = queryMaps.uniqueResult();

            // 2. One-Time Purchases (From 'Purchase' table, linked to Tour/City)
            // Assuming Purchases are linked to Tours, and Tours are linked to Cities.
            String hqlPurchases = "SELECT COUNT(p) FROM Purchase p, Tour t " +
                    "WHERE p.tourId = t.tourId AND p.purchaseDate BETWEEN :s AND :e";
            if (cityId != null) hqlPurchases += " AND t.cityId = :cid";

            var queryPurchases = session.createQuery(hqlPurchases, Long.class);
            queryPurchases.setParameter("s", start);
            queryPurchases.setParameter("e", end);
            if (cityId != null) queryPurchases.setParameter("cid", cityId);
            Long oneTime = queryPurchases.uniqueResult();

            // 3. New Subscribers (From 'CustomerCityAccess')
            String hqlSubs = "SELECT COUNT(cca) FROM CustomerCityAccess cca WHERE cca.startAt BETWEEN :s AND :e";
            if (cityId != null) hqlSubs += " AND cca.cityId = :cid";

            var querySubs = session.createQuery(hqlSubs, Long.class);
            querySubs.setParameter("s", start);
            querySubs.setParameter("e", end);
            if (cityId != null) querySubs.setParameter("cid", cityId);
            Long subscribers = querySubs.uniqueResult();

            // 4. Renewals (For now, treat as 0 or logic needs 'renewalDate' column)
            int renewals = 0;

            // 5. Views & Downloads (From new 'UserActivity' table)
            Long views = countActivity(session, cityId, "VIEW", start, end);
            Long downloads = countActivity(session, cityId, "DOWNLOAD", start, end);

            return new PeriodicalReportDto(
                    cityName,
                    totalMaps.intValue(),
                    oneTime.intValue(),
                    subscribers.intValue(),
                    renewals,
                    views.intValue(),
                    downloads.intValue()
            );
        }
    }

    private Long countActivity(Session session, Long cityId, String type, Timestamp start, Timestamp end) {
        String hql = "SELECT COUNT(ua) FROM UserActivity ua " +
                "WHERE ua.activityType = :type AND ua.activityDate BETWEEN :s AND :e";
        if (cityId != null) hql += " AND ua.cityId = :cid";

        var query = session.createQuery(hql, Long.class);
        query.setParameter("type", type);
        query.setParameter("s", start);
        query.setParameter("e", end);
        if (cityId != null) query.setParameter("cid", cityId);

        return query.uniqueResult();
    }


    public void saveActivity(Long userId, Long cityId, String type) {
        org.gcm.server.entity.UserActivity activity =
                new org.gcm.server.entity.UserActivity(userId, cityId, type);

        try (Session session = repository.openSession()) {
            session.beginTransaction();
            session.save(activity);
            session.getTransaction().commit();
            System.out.println("Saved activity: " + type + " for user " + userId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}