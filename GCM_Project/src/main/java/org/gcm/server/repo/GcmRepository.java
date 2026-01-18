package org.gcm.server.repo;

import org.gcm.common.dto.PoiDto;
import org.gcm.common.dto.SupportRequestDto;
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
import org.gcm.common.dto.PurchaseReportDto;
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
        Session session = null;
        Transaction tx = null;

        try {
            session = openSession();
            tx = session.beginTransaction();

            R result = work.apply(session);

            tx.commit();
            return result;

        } catch (Exception e) {
            // rollback only while session/connection is still open
            if (tx != null) {
                try {
                    tx.rollback();
                } catch (Exception ignore) {
                    // ignore rollback failure
                }
            }
            throw e;

        } finally {
            if (session != null) {
                try {
                    session.close();
                } catch (Exception ignore) {}
            }
        }
    }

    public List<Long> findCityMapIdsByCityId(Long cityId) {
        try (Session session = openSession()) {
            return session.createQuery(
                    "select cm.mapId from CityMap cm where cm.cityId = :cid and cm.isActive = true",
                    Long.class
            ).setParameter("cid", cityId).list();
        }
    }
    public int getNextMapVersionNo(Long mapId) {
        try (Session session = openSession()) {
            Integer max = session.createQuery(
                    "select max(mv.versionNo) from MapVersion mv where mv.mapId = :mid",
                    Integer.class
            ).setParameter("mid", mapId).uniqueResult();

            return (max == null) ? 1 : (max + 1);
        }
    }
    public List<Long> findActiveCustomerIdsForCity(Long cityId) {
        try (Session session = openSession()) {
            return session.createQuery(
                    "select distinct a.customerId from CustomerCityAccess a " +
                            "where a.cityId = :cid and a.isActive = true",
                    Long.class
            ).setParameter("cid", cityId).list();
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
    public boolean bumpTourVersion(Long tourId) {
        return tx(session -> {
            int updated = session.createNativeQuery(
                    "UPDATE tour SET version_no = version_no + 1 WHERE tour_id = :tid"
            ).setParameter("tid", tourId).executeUpdate();
            return updated > 0;
        });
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
    public List<Long> findUsersWhoPurchasedTour(Long tourId) {
        try (Session session = openSession()) {
            return session.createNativeQuery(
                    "SELECT DISTINCT user_id FROM purchase WHERE tour_id = :tid",
                    Long.class
            ).setParameter("tid", tourId).getResultList();
        }
    }

    public Integer getTourVersionNo(Long tourId) {
        try (Session session = openSession()) {
            Object res = session.createNativeQuery(
                    "SELECT version_no FROM tour WHERE tour_id = :tid"
            ).setParameter("tid", tourId).uniqueResult();

            return (res == null) ? null : ((Number) res).intValue();
        }
    }

    /**
     * "System notifications" are stored in the same table as support requests.
     * We distinguish them by their subject.
     */
    public List<SupportRequestDto> findNotificationRequestsByUserId(Long userId) {
        try (Session session = openSession()) {
            // OLD CODE: filtered by "Tour map updated", etc.
            // H- added a NEW CODE: Returns EVERYTHING (Support requests + System notifications)
            return session.createQuery(
                            "SELECT new org.gcm.common.dto.SupportRequestDto(" +
                                    "sr.requestId, sr.userId, sr.subject, sr.description, sr.response, sr.status, sr.createdDate" +
                                    ") " +
                                    "FROM SupportRequest sr " +
                                    "WHERE sr.userId = :uid " +
                                    "ORDER BY sr.createdDate DESC",
                            SupportRequestDto.class
                    )
                    .setParameter("uid", userId)
                    .list();
        }
    }




    public List<SupportRequest> findUserNotifications(Long userId) {
        try (Session session = openSession()) {
            return session.createQuery(
                            "FROM SupportRequest WHERE userId = :uid ORDER BY createdDate DESC",
                            SupportRequest.class
                    ).setParameter("uid", userId)
                    .list();
        }
    }
    public java.util.List<Object[]> searchCustomersBasic(String query, int limit) {
        String hql =
                "SELECT u.userId, u.username " +
                        "FROM AppUser u " +
                        "WHERE LOWER(u.role) = 'customer' " +
                        "AND LOWER(u.username) LIKE :q " +
                        "ORDER BY u.username";

        try (org.hibernate.Session session = openSession()) {
            return session.createQuery(hql, Object[].class)
                    .setParameter("q", "%" + (query == null ? "" : query.toLowerCase()) + "%")
                    .setMaxResults(limit)
                    .getResultList();
        }
    }
    public Object[] findCustomerCardBase(Long customerId) {
        String hql = """
        SELECT u.userId, u.username, u.email, u.phone, cp.firstName, cp.lastName
        FROM AppUser u
        LEFT JOIN CustomerProfile cp ON cp.userId = u.userId
        WHERE u.userId = :uid AND LOWER(u.role) = 'customer'
    """;

        try (Session session = openSession()) {
            return session.createQuery(hql, Object[].class)
                    .setParameter("uid", customerId)
                    .uniqueResult();
        }
    }
    public Object[] findEmployeeCardBase(Long userId) {
        String hql = """
        SELECT u.userId, ep.firstName, ep.lastName, ep.employeeNumber, u.email, u.role
        FROM AppUser u
        LEFT JOIN EmployeeProfile ep ON ep.userId = u.userId
        WHERE u.userId = :uid AND LOWER(u.role) <> 'customer'
    """;

        try (Session session = openSession()) {
            return session.createQuery(hql, Object[].class)
                    .setParameter("uid", userId)
                    .uniqueResult();
        }
    }
    public Map<Long, Integer> countDistinctMapsByCityIds(List<Long> cityIds) {
        if (cityIds == null || cityIds.isEmpty()) return new HashMap<>();
        String hql = """
        SELECT p.cityId, COUNT(DISTINCT p.map)
        FROM Poi p
        WHERE p.cityId IN (:ids) AND p.map IS NOT NULL
        GROUP BY p.cityId
    """;
        try (Session session = openSession()) {
            List<Object[]> rows = session.createQuery(hql, Object[].class)
                    .setParameterList("ids", cityIds)
                    .getResultList();

            Map<Long, Integer> out = new HashMap<>();
            for (Object[] r : rows) {
                Long cid = (Long) r[0];
                Long cnt = (Long) r[1];
                out.put(cid, cnt.intValue());
            }
            return out;
        }
    }

    public List<MapEntity> findDistinctMapsByCityId(Long cityId) {
        String hql = """
        SELECT DISTINCT p.map
        FROM Poi p
        WHERE p.cityId = :cid AND p.map IS NOT NULL
    """;
        try (Session session = openSession()) {
            return session.createQuery(hql, MapEntity.class)
                    .setParameter("cid", cityId)
                    .getResultList();
        }
    }
    public List<PurchaseReportDto> getPurchaseReport(Long userId) {
        String hql = """
        SELECT p.purchaseId, u.username, t.tourName, c.cityName, t.price, p.purchaseDate
        FROM Purchase p, AppUser u, Tour t, City c
        WHERE p.userId = u.userId
          AND p.tourId = t.tourId
          AND t.cityId = c.cityId
          AND p.userId = :uid
        ORDER BY p.purchaseDate DESC
    """;

        try (Session session = openSession()) {
            List<Object[]> rows = session.createQuery(hql, Object[].class)
                    .setParameter("uid", userId)
                    .getResultList();

            List<org.gcm.common.dto.PurchaseReportDto> out = new java.util.ArrayList<>();
            for (Object[] r : rows) {
                Long purchaseId = (Long) r[0];
                String username = (String) r[1];
                String tourName = (String) r[2];
                String cityName = (String) r[3];
                Double price = (Double) r[4];
                java.sql.Timestamp ts = (java.sql.Timestamp) r[5];

                out.add(new org.gcm.common.dto.PurchaseReportDto(
                        purchaseId,
                        username,
                        tourName,
                        cityName,
                        price == null ? 0.0 : price,
                        ts == null ? "" : ts.toString()
                ));
            }
            return out;
        }
    }


    public boolean updateCustomerContact(Long userId,String username, String email, String phone) {
        return tx(session -> {
            AppUser user = session.get(AppUser.class, userId);
            if (user == null) return false;

            user.setEmail(email);
            user.setPhone(phone);
            user.setUsername(username);

            session.merge(user);
            return true;
        });
    }
    public List<org.gcm.common.dto.CustomerLookupDto> searchCustomers(String query) {
        String q = (query == null) ? "" : query.trim().toLowerCase();

        String hql = """
        SELECT new org.gcm.common.dto.CustomerLookupDto(u.userId, u.username, u.email, u.phone)
        FROM AppUser u
        WHERE lower(u.role) = 'customer'
          AND ( :q = '' 
                OR lower(u.username) LIKE :like
                OR lower(u.email) LIKE :like
                OR u.phone LIKE :like )
        ORDER BY u.username
    """;

        try (Session session = openSession()) {
            return session.createQuery(hql, org.gcm.common.dto.CustomerLookupDto.class)
                    .setParameter("q", q)
                    .setParameter("like", "%" + q + "%")
                    .getResultList();
        }
    }
    // City
    public List<City> findCitiesByIds(List<Long> cityIds) {
        if (cityIds == null || cityIds.isEmpty()) return new ArrayList<>();
        String hql = "FROM City c WHERE c.cityId IN (:ids) ORDER BY c.cityName ASC";
        try (Session session = openSession()) {
            return session.createQuery(hql, City.class)
                    .setParameterList("ids", cityIds)
                    .getResultList();
        }
    }


    public List<Tour> findToursByCityIds(List<Long> cityIds) {
        if (cityIds == null || cityIds.isEmpty()) return new ArrayList<>();
        String hql = """
        FROM Tour t
        WHERE t.cityId IN (:ids)
        ORDER BY t.cityId, t.tourName
    """;
        try (Session session = openSession()) {
            return session.createQuery(hql, Tour.class)
                    .setParameterList("ids", cityIds)
                    .getResultList();
        }
    }

    public List<Tour> findToursByNameOrDescLikeCI(String patternLower) {
        try (Session s = openSession()) {
            return s.createQuery("""
            from Tour t
            where lower(t.tourName) like :p
               or lower(t.description) like :p
        """, Tour.class)
                    .setParameter("p", patternLower)
                    .list();
        }
    }
    public List<Long> findCityIdsByCityNameOrDescLikeCI(String patternLower) {
        try (Session s = openSession()) {
            return s.createQuery("""
            select c.cityId
            from City c
            where lower(c.cityName) like :p
               or lower(c.cityDesc) like :p
        """, Long.class)
                    .setParameter("p", patternLower)
                    .list();
        }
    }
    public List<Long> findCityIdsByPoiNameOrDescLikeCI(String patternLower) {
        try (Session s = openSession()) {
            return s.createQuery("""
            select distinct p.cityId
            from Poi p
            where lower(p.poiName) like :p
               or lower(p.description) like :p
        """, Long.class)
                    .setParameter("p", patternLower)
                    .list();
        }
    }

}

