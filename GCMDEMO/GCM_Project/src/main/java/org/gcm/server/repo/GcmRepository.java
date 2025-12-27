package org.gcm.server.repo;

import org.gcm.common.dto.PoiDto;
import org.gcm.common.dto.PurchaseReportDto;
import org.gcm.server.entity.*;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GcmRepository {
    private static GcmRepository instance;
    private SessionFactory sessionFactory;

    public GcmRepository() {
        try {
            sessionFactory = new Configuration().configure().buildSessionFactory();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public SessionFactory getSessionFactory() { return sessionFactory; }

    public static GcmRepository getInstance() {
        if (instance == null) instance = new GcmRepository();
        return instance;
    }


    public <T> boolean save(T entity) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.persist(entity);
            tx.commit();
            return true;
        } catch (Exception e) {
            try {
                if (tx != null && tx.isActive()) tx.rollback();
            } catch (Exception ignored) {}
            e.printStackTrace();
            return false;
        }
    }

    public <T> boolean update(T entity) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.update(entity);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    public <T> boolean delete(Object entity) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.remove(entity);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    public <T> T findById(Class<T> type, Long id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(type, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public <T> List<T> findAll(Class<T> type) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM " + type.getSimpleName(), type).list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    public AppUser findUserByUsername(String username) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM AppUser WHERE username = :u", AppUser.class)
                    .setParameter("u", username)
                    .uniqueResult();
        }
    }

    public List<Tour> findToursByCity(Long cityId) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM Tour WHERE cityId = :cid", Tour.class)
                    .setParameter("cid", cityId)
                    .list();
        }
    }

    public List<ModificationRequest> findPendingRequests() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM ModificationRequest WHERE status = 'PENDING'", ModificationRequest.class).list();
        }
    }


    public boolean hasPurchased(Long userId, Long tourId) {
        try (Session session = sessionFactory.openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(p) FROM Purchase p WHERE p.userId = :uid AND p.tourId = :tid",
                            Long.class
                    ).setParameter("uid", userId)
                    .setParameter("tid", tourId)
                    .uniqueResult();

            return count != null && count > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean purchaseTour(Long userId, Long tourId) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();

            Long count = session.createQuery(
                            "SELECT COUNT(p) FROM Purchase p WHERE p.userId = :uid AND p.tourId = :tid",
                            Long.class
                    ).setParameter("uid", userId)
                    .setParameter("tid", tourId)
                    .uniqueResult();

            if (count != null && count > 0) {
                tx.commit();
                return true; // already purchased
            }

            session.persist(new Purchase(userId, tourId));
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }
    public Session openSession() {
        return sessionFactory.openSession();
    }
    public List<PurchaseReportDto> getPurchaseReport() {
        try (Session session = sessionFactory.openSession()) {

            List<Object[]> rows = session.createQuery(
                    "SELECT p.purchaseId, u.username, t.tourName, c.cityName, t.price, p.purchaseDate " +
                            "FROM Purchase p, AppUser u, Tour t, City c " +
                            "WHERE p.userId = u.userId " +
                            "AND p.tourId = t.tourId " +
                            "AND t.cityId = c.cityId " +
                            "ORDER BY p.purchaseDate DESC",
                    Object[].class
            ).list();

            return rows.stream().map(r -> {
                Long purchaseId = (Long) r[0];
                String username = (String) r[1];
                String tourName = (String) r[2];
                String cityName = (String) r[3];
                Double price = (Double) r[4];
                Timestamp date = (Timestamp) r[5];

                String dateStr = (date == null) ? "N/A" : date.toString();

                return new PurchaseReportDto(
                        purchaseId,
                        username,
                        tourName,
                        cityName,
                        price == null ? 0.0 : price,
                        dateStr
                );
            }).collect(Collectors.toList());

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
    public List<PoiDto> getTourStopsOrdered(Long tourId) {
        String hql = "SELECT new org.gcm.common.dto.PoiDto(p.poiId, p.poiName, p.description, p.lat, p.lng, p.cityId) " +
                "FROM TourStop ts JOIN ts.poi p " +
                "WHERE ts.tour.tourId = :tourId " +
                "ORDER BY ts.stopOrder ASC";

        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(hql, PoiDto.class)
                    .setParameter("tourId", tourId)
                    .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}

