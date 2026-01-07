package org.gcm.server.repo;

import org.gcm.common.dto.PoiDto;
import org.gcm.server.entity.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class GcmRepository {

    private final SessionFactory sessionFactory;

    private GcmRepository() {
        try {
            this.sessionFactory = new Configuration().configure().buildSessionFactory();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Hibernate SessionFactory", e);
        }
    }

    private static class Holder {
        private static final GcmRepository INSTANCE = new GcmRepository();
    }

    public static GcmRepository getInstance() {
        return Holder.INSTANCE;
    }

    public Session openSession() {
        return sessionFactory.openSession();
    }

    public void close() {
        if (!sessionFactory.isClosed()) sessionFactory.close();
    }

    // -----------------------------
    // Generic transaction executor
    // -----------------------------
    public <R> R tx(Function<Session, R> work) {
        Transaction tx = null;
        try (Session session = openSession()) {
            tx = session.beginTransaction();
            R result = work.apply(session);
            tx.commit();
            return result;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    // -----------------------------
    // CRUD (no deprecated update)
    // -----------------------------
    public <T> boolean save(T entity) {
        return tx(session -> { session.persist(entity); return true; });
    }

    public <T> boolean update(T entity) {
        return tx(session -> { session.merge(entity); return true; }); // ✅ not deprecated
    }

    public boolean delete(Object entity) {
        return tx(session -> {
            Object managed = session.merge(entity);
            session.remove(managed);
            return true;
        });
    }

    public <T> T findById(Class<T> type, long id) {
        try (Session session = openSession()) {
            return session.get(type, id);
        }
    }

    public <T> List<T> findAll(Class<T> type) {
        try (Session session = openSession()) {
            return session.createQuery("FROM " + type.getSimpleName(), type).list();
        }
    }

    // -----------------------------
    // Custom Queries
    // -----------------------------
    public AppUser findUserByUsername(String username) {
        try (Session session = openSession()) {
            return session.createQuery("FROM AppUser WHERE username = :u", AppUser.class)
                    .setParameter("u", username)
                    .uniqueResult();
        }
    }

    public List<Tour> findToursByCity(Long cityId) {
        try (Session session = openSession()) {
            return session.createQuery("FROM Tour WHERE cityId = :cid", Tour.class)
                    .setParameter("cid", cityId)
                    .list();
        }
    }

    public List<ModificationRequest> findPendingRequests() {
        try (Session session = openSession()) {
            return session.createQuery(
                    "FROM ModificationRequest WHERE status = 'PENDING'",
                    ModificationRequest.class
            ).list();
        }
    }

    public boolean hasPurchased(Long userId, long tourId) {
        try (Session session = openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(p) FROM Purchase p WHERE p.userId = :uid AND p.tourId = :tid",
                            Long.class
                    ).setParameter("uid", userId)
                    .setParameter("tid", tourId)
                    .uniqueResult();

            return count != null && count > 0;
        }
    }

    public List<PoiDto> getTourStopsOrdered(long tourId) {
        String hql =
                "SELECT new org.gcm.common.dto.PoiDto(p.poiId, p.poiName, p.description, p.lat, p.lng, p.cityId) " +
                        "FROM TourStop ts JOIN ts.poi p " +
                        "WHERE ts.tour.tourId = :tourId " +
                        "ORDER BY ts.stopOrder ASC";

        try (Session session = openSession()) {
            return session.createQuery(hql, PoiDto.class)
                    .setParameter("tourId", tourId)
                    .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    public java.util.Map<Long, Integer> getToursCountPerCity() {
        String hql = "SELECT t.cityId, COUNT(t) FROM Tour t GROUP BY t.cityId";

        try (Session session = openSession()) {
            List<Object[]> rows = session.createQuery(hql, Object[].class).getResultList();

            java.util.Map<Long, Integer> map = new java.util.HashMap<>();
            for (Object[] row : rows) {
                Long cityId = (Long) row[0];
                Long cnt = (Long) row[1];          // Hibernate returns COUNT as Long
                map.put(cityId, cnt.intValue());
            }
            return map;
        }
    }

}

