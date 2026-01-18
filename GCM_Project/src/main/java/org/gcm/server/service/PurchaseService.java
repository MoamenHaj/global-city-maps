package org.gcm.server.service;

import org.gcm.common.dto.PurchaseReportDto;
import org.gcm.server.entity.Purchase;
import org.gcm.server.repo.GcmRepository;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;

public class PurchaseService {
    private static PurchaseService instance;
    private final GcmRepository repository;

    private PurchaseService() {
        this.repository = GcmRepository.getInstance();
    }

    public static PurchaseService getInstance() {
        if (instance == null) instance = new PurchaseService();
        return instance;
    }

    public boolean hasPurchased(Long userId, Long tourId) {
        try (Session session = repository.openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(p) FROM Purchase p WHERE p.userId = :uid AND p.tourId = :tid",
                            Long.class
                    ).setParameter("uid", userId)
                    .setParameter("tid", tourId)
                    .uniqueResult();

            return count != null && count > 0;
        }
    }

    public String purchaseTour(Long userId, Long tourId) {
        Transaction tx = null;
        try (Session session = repository.openSession()) {
            tx = session.beginTransaction();

            // ✅ use the SAME session (avoid opening a second session inside hasPurchased)
            Long count = session.createQuery(
                            "SELECT COUNT(p) FROM Purchase p WHERE p.userId = :uid AND p.tourId = :tid",
                            Long.class
                    ).setParameter("uid", userId)
                    .setParameter("tid", tourId)
                    .uniqueResult();

            boolean already = count != null && count > 0;

            if (already) {
                tx.commit();
                return "ALREADY_PURCHASED";
            }

            session.persist(new Purchase(userId, tourId));
            tx.commit();
            return "SUCCESS";

        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            e.printStackTrace();
            return "FAILED";
        }
    }
    public List<PurchaseReportDto> getPurchaseReport(Long customerId) {
        return repository.getPurchaseReport(customerId);
    }

    public List<PurchaseReportDto> getPurchaseReport() {
        try (Session session = repository.openSession()) {
            List<Object[]> rows = session.createQuery(
                    "SELECT p.purchaseId, u.username, t.tourName, c.cityName, t.price, p.purchaseDate " +
                            "FROM Purchase p, AppUser u, Tour t, City c " +
                            "WHERE p.userId = u.userId " +
                            "AND p.tourId = t.tourId " +
                            "AND t.cityId = c.cityId " +
                            "ORDER BY p.purchaseDate DESC",
                    Object[].class
            ).list();

            return rows.stream().map(r -> new PurchaseReportDto(
                    (Long) r[0],
                    (String) r[1],
                    (String) r[2],
                    (String) r[3],
                    r[4] == null ? 0.0 : (Double) r[4],
                    r[5] == null ? "N/A" : ((Timestamp) r[5]).toString()
            )).collect(Collectors.toList());
        }
    }
}
