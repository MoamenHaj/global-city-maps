package org.gcm.server.service;
import org.gcm.server.entity.MapEntity; // <--- CRITICAL
import org.gcm.common.dto.CityDto;
import org.gcm.common.dto.PoiDto;
import org.gcm.common.dto.TourDto;
import org.gcm.server.HibernateUtil;
import org.gcm.server.db.GcmRepository;
import org.gcm.server.entity.*;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.ArrayList;
import java.util.List;

// ✅ Import your specific MapEntity
import org.gcm.server.entity.MapEntity;

public class CatalogService {
    private static CatalogService instance;
    private GcmRepository repository;

    private CatalogService() {
        repository = GcmRepository.getInstance();
    }

    public static CatalogService getInstance() {
        if (instance == null) instance = new CatalogService();
        return instance;
    }

    // --- GET CATALOG ---
    public List<CityDto> getCatalog() {
        List<City> cities = repository.findAll(City.class);
        List<CityDto> dtos = new ArrayList<>();
        for (City c : cities) {
            dtos.add(new CityDto(c.getCityId(), c.getCityName(), c.getCityDesc(), 0, 0.0, "$"));
        }
        return dtos;
    }

    // --- GET TOURS ---
    // -----------------------------------------------------------
    // 1. FIXED GET METHOD (Why your list showed 0 stops)
    // -----------------------------------------------------------
    public List<TourDto> getCityTours(Long cityId, Long userId) {
        List<Tour> tours = repository.findToursByCity(cityId);
        List<TourDto> dtos = new ArrayList<>();

        // Privilege check (Manager or Customer)
        boolean isPrivileged = false;
        if (userId != null) {
            AppUser user = repository.findById(AppUser.class, userId);
            if (user != null && !user.getRole().equals("CUSTOMER")) isPrivileged = true;
        }

        for (Tour t : tours) {
            TourDto dto = new TourDto(t.getTourId(), t.getCityId(), t.getTourName(), t.getDescription(), t.getPrice(), "2h");

            boolean purchased = isPrivileged || (userId != null && repository.hasPurchased(userId, t.getTourId()));
            dto.setPurchased(purchased);

            // ✅ CRITICAL FIX: Load Stops from Entity to DTO
            List<String> names = new ArrayList<>();
            List<Long> ids = new ArrayList<>();

            // Hibernate loads 'stops' automatically because of FetchType.EAGER
            if (t.getStops() != null) {
                for (TourStop stop : t.getStops()) {
                    if (stop.getPoi() != null) {
                        names.add(stop.getPoi().getPoiName()); // "Eiffel Tower"
                        ids.add(stop.getPoi().getPoiId());     // 101
                    }
                }
            }

            // Send these lists to the Client
            dto.setPoiNames(names);
            dto.setPoiIds(ids);

            dtos.add(dto);
        }
        return dtos;
    }

    // -----------------------------------------------------------
    // 2. FIXED SAVE METHOD (To ensure stops are actually saved)
    // -----------------------------------------------------------
    public void addTour(TourDto tourDto) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            // 1. Create the Tour
            Tour tourEntity = new Tour();
            tourEntity.setTourName(tourDto.getTourName());
            tourEntity.setDescription(tourDto.getDescription());
            tourEntity.setCityId(tourDto.getCityId());
            tourEntity.setPrice(tourDto.getPrice());

            // 2. Add Stops (Using your Entity's logic)
            if (tourDto.getPoiIds() != null && !tourDto.getPoiIds().isEmpty()) {
                int order = 1;
                for (Long poiId : tourDto.getPoiIds()) {
                    Poi poi = session.get(Poi.class, poiId);
                    if (poi != null) {
                        // We use the helper method or manual creation
                        // Ideally, use the helper method you have in Tour.java:
                        // tourEntity.addStop(poi, 30);

                        // Or manually (this works perfectly with CascadeType.ALL):
                        TourStop stop = new TourStop();
                        stop.setTour(tourEntity); // Link to Tour
                        stop.setPoi(poi);         // Link to POI
                        stop.setStopOrder(order++);
                        stop.setRecommendedMinutes(30);

                        // Add to the list inside Tour
                        tourEntity.getStops().add(stop);
                    }
                }
            }

            // 3. Save EVERYTHING (CascadeType.ALL saves the stops too!)
            session.save(tourEntity);

            tx.commit();
            System.out.println("✅ Tour Saved with " + tourEntity.getStops().size() + " stops.");

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
    // --- GET POIS ---
    public List<PoiDto> getCityPois(Long cityId) {
        List<Poi> pois = repository.findAll(Poi.class);
        List<PoiDto> dtos = new ArrayList<>();
        for (Poi p : pois) {
            if (p.getCityId().equals(cityId)) {
                dtos.add(new PoiDto(p.getPoiId(), p.getPoiName(), p.getDescription(), p.getLat(), p.getLng(), 0));
            }
        }
        return dtos;
    }

    // --- ADD CITY ---
   public void addCity(CityDto cityDto) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            City cityEntity = new City();
            cityEntity.setCityName(cityDto.getCityName());
            cityEntity.setCityDesc(cityDto.getDescription());
            session.save(cityEntity);
            tx.commit();
            System.out.println("✅ City added: " + cityEntity.getCityName());
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
/*
    // --- ADD TOUR ---
    public void addTour(TourDto tourDto) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();

            Tour tourEntity = new Tour();
            tourEntity.setTourName(tourDto.getTourName());
            tourEntity.setDescription(tourDto.getDescription());
            tourEntity.setCityId(tourDto.getCityId());
            tourEntity.setPrice(tourDto.getPrice() > 0 ? tourDto.getPrice() : 100.0);
            session.save(tourEntity);

            if (tourDto.getPoiIds() != null) {
                int order = 1;
                for (Long poiId : tourDto.getPoiIds()) {
                    Poi poi = session.get(Poi.class, poiId);
                    if (poi != null) {
                        TourStop stop = new TourStop();
                        stop.setTour(tourEntity);
                        stop.setPoi(poi);
                        stop.setStopOrder(order++);
                        stop.setRecommendedMinutes(30);
                        session.save(stop);
                    }
                }
            }
            tx.commit();
            System.out.println("✅ Tour created.");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
*/
    // --- ADD POI ---
    public void addPoi(PoiDto poiDto) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            // 1. Basic POI Info
            Poi poiEntity = new Poi();
            poiEntity.setPoiName(poiDto.getName());
            poiEntity.setDescription(poiDto.getDescription());
            poiEntity.setLat(poiDto.getLat());
            poiEntity.setLng(poiDto.getLng());

            // 2. Link to City
            City city = session.get(City.class, poiDto.getCityId());
            if (city != null) {
                poiEntity.setCityId(city.getCityId());
            }

            // 3. Assign Default Category (Using Correct Setter)
            PoiCategory defaultCategory = session.get(PoiCategory.class, 1L);
            if (defaultCategory == null) {
                defaultCategory = new PoiCategory();
                // ✅ CORRECTED: Matches your Entity exactly
                defaultCategory.setCategoryName("General");
                session.save(defaultCategory);
            }
            poiEntity.setCategory(defaultCategory);

            // 4. Assign Map (Generic logic since MapEntity has no City link)
            List<MapEntity> maps = session.createQuery("FROM MapEntity", MapEntity.class)
                    .setMaxResults(1)
                    .list();

            MapEntity mapToUse;
            if (!maps.isEmpty()) {
                mapToUse = maps.get(0);
            } else {
                mapToUse = new MapEntity();
                mapToUse.setProvider("Google");
                mapToUse.setZoom(10);
                session.save(mapToUse);
            }

            poiEntity.setMap(mapToUse);

            // 5. Save
            session.save(poiEntity);

            tx.commit();
            System.out.println("✅ POI Added successfully!");

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
}