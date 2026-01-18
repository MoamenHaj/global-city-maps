package org.gcm.server.service;
import org.gcm.common.dto.*;
import org.gcm.server.entity.MapEntity; // <--- CRITICAL
import org.gcm.server.repo.GcmRepository;
import org.gcm.server.entity.*;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.gcm.common.dto.*;
import org.gcm.server.entity.*;


import java.util.*;
import java.util.*;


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
    public boolean updateTour(TourDto dto) {
        Transaction tx = null;

        try (Session session = repository.openSession()) {
            tx = session.beginTransaction();

            Tour tour = session.get(Tour.class, dto.getTourId());
            if (tour == null) return false;

            // update basic fields
            tour.setTourName(dto.getTourName());
            tour.setDescription(dto.getDescription());
            tour.setPrice(dto.getPrice());
            tour.setActive(true);

            // IMPORTANT: clear old stops (requires orphanRemoval=true on mapping)
            tour.getStops().clear();
            session.flush(); // force delete before inserting new ones

            // re-add stops in order
            int order = 1;
            for (Long poiId : dto.getPoiIds()) {
                Poi poi = session.get(Poi.class, poiId);
                if (poi == null) continue;

                TourStop ts = new TourStop();
                ts.setTour(tour);
                ts.setPoi(poi);
                ts.setStopOrder(order++);
                ts.setRecommendedMinutes(10); // or from dto list

                tour.getStops().add(ts);
            }

            tx.commit();
            return true;

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    public Map<Long, Integer> getToursCountPerCity() {
        return repository.getToursCountPerCity();
    }

    public boolean addCityWithDetails(CityCreationBundleDto bundle) {
        return repository.tx((Session session) -> {
            try {
                // --- Defaults (required for Poi.map and Poi.category) ---
                MapEntity defaultMap = session.get(MapEntity.class, 1L);
                PoiCategory defaultCategory = session.get(PoiCategory.class, 1L);

                if (defaultMap == null || defaultCategory == null) {
                    System.err.println("❌ Missing default MapEntity(1) or PoiCategory(1) in DB.");
                    return false;
                }

                // --- 1) Create City ---
                CityDto cd = bundle.getCity();
                City city = new City();
                city.setCityName(cd.getCityName());
                city.setCityDesc(cd.getDescription());
                session.persist(city);
                session.flush(); // ✅ force INSERT now so ID is generated

                Long cityId = city.getCityId(); // ✅ now available

                // --- 2) Create Tours ---
                if (bundle.getTours() != null) {
                    for (TourDto t : bundle.getTours()) {
                        Tour tour = new Tour();
                        tour.setTourName(t.getTourName());
                        tour.setDescription(t.getDescription());
                        tour.setPrice(t.getPrice());
                        tour.setCityId(cityId);      // your schema uses cityId in Tour
                        session.persist(tour);
                    }
                }

                // --- 3) Create POIs ---
                if (bundle.getPois() != null) {
                    for (PoiDto p : bundle.getPois()) {
                        Poi poi = new Poi();
                        poi.setPoiName(p.getName());            // ✅ entity field is poiName
                        poi.setDescription(p.getDescription());
                        poi.setLat(p.getLat());
                        poi.setLng(p.getLng());
                        poi.setCityId(cityId);                  // ✅ your entity stores city_id
                        poi.setMap(defaultMap);                 // ✅ required
                        poi.setCategory(defaultCategory);       // ✅ required
                        session.persist(poi);
                    }
                }

                return true;

            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        });
    }
    public List<TourDto> getCityTours(Long cityId, Long userId) {
        List<Tour> tours = repository.findToursByCity(cityId);
        List<TourDto> dtos = new ArrayList<>();

        boolean isPrivileged = false;
        if (userId != null) {
            AppUser user = repository.findById(AppUser.class, userId);
            if (user != null && !user.getRole().equals("CUSTOMER")) isPrivileged = true;
        }

        for (Tour t : tours) {
            TourDto dto = new TourDto(t.getTourId(), t.getCityId(), t.getTourName(), t.getDescription(), t.getPrice(), "2h");
            dto.setVersionNo(t.getVersionNo());   // ✅ ADD THIS

            boolean purchased = isPrivileged || (userId != null && repository.hasPurchased(userId, t.getTourId()));
            dto.setPurchased(purchased);

            List<String> names = new ArrayList<>();
            List<Long> ids = new ArrayList<>();

            if (t.getStops() != null) {
                for (TourStop stop : t.getStops()) {
                    if (stop.getPoi() != null) {
                        names.add(stop.getPoi().getPoiName()); // "Eiffel Tower"
                        ids.add(stop.getPoi().getPoiId());     // 101
                    }
                }
            }

            dto.setPoiNames(names);
            dto.setPoiIds(ids);

            dtos.add(dto);
        }
        return dtos;
    }


    public void addTour(TourDto tourDto) {
        Session session = repository.openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            Tour tourEntity = new Tour();
            tourEntity.setTourName(tourDto.getTourName());
            tourEntity.setDescription(tourDto.getDescription());
            tourEntity.setCityId(tourDto.getCityId());
            tourEntity.setPrice(tourDto.getPrice());
            tourEntity.setVersionNo(1); // ✅ NEW (safe)

            if (tourDto.getPoiIds() != null && !tourDto.getPoiIds().isEmpty()) {
                int order = 1;
                for (Long poiId : tourDto.getPoiIds()) {
                    Poi poi = session.get(Poi.class, poiId);
                    if (poi != null) {

                        TourStop stop = new TourStop();
                        stop.setTour(tourEntity);
                        stop.setPoi(poi);
                        stop.setStopOrder(order++);
                        stop.setRecommendedMinutes(30);


                        tourEntity.getStops().add(stop);
                    }
                }
            }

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
    public List<PoiDto> getCityPois(Long cityId) {
        List<Poi> pois = repository.findAll(Poi.class);
        List<PoiDto> dtos = new ArrayList<>();
        for (Poi p : pois) {
            if (p.getCityId().equals(cityId)) {
                dtos.add(new PoiDto(p.getPoiId(), p.getPoiName(), p.getDescription(), p.getLat(), p.getLng(), p.getCityId()));            }
        }
        return dtos;
    }

    // CatalogService.java

    public boolean addCity(CityDto dto) {
        Transaction tx = null;
        try (Session session = repository.openSession()) {
            tx = session.beginTransaction();

            City city = new City(dto.getCityName(), dto.getDescription());
            session.persist(city);

            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateCity(Long cityId, CityDto dto) {
        Transaction tx = null;
        try (Session session = repository.openSession()) {
            tx = session.beginTransaction();

            City existing = session.get(City.class, cityId);
            if (existing == null) return false;

            existing.setCityName(dto.getCityName());
            existing.setCityDesc(dto.getDescription());

            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    public boolean addPoi(PoiDto dto) {
        Transaction tx = null;
        try (Session session = repository.openSession()) {
            tx = session.beginTransaction();

            Poi poi = new Poi();
            poi.setPoiName(dto.getName());
            poi.setDescription(dto.getDescription());
            poi.setLat(dto.getLat());
            poi.setLng(dto.getLng());
            poi.setCityId(dto.getCityId());

            PoiCategory defaultCat = session.get(PoiCategory.class, 1L);
            if (defaultCat == null) return false;
            poi.setCategory(defaultCat);

            MapEntity defaultMap = session.get(MapEntity.class, 1L);
            if (defaultMap == null) return false;
            poi.setMap(defaultMap);

            session.persist(poi);

            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePoi(Long poiId, PoiDto dto) {
        Transaction tx = null;
        try (Session session = repository.openSession()) {
            tx = session.beginTransaction();

            Poi existing = session.get(Poi.class, poiId);
            if (existing == null) return false;

            existing.setPoiName(dto.getName());
            existing.setDescription(dto.getDescription());
            existing.setLat(dto.getLat());
            existing.setLng(dto.getLng());

            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }


    public List<CustomerPickDto> searchCustomers(Long requesterId, String query) {
        // הרשאה: רק מנהלת/אדמין (לפי אצלך)
        AppUser requester = repository.findById(AppUser.class, requesterId);
        if (requester == null) return null;

        String role = requester.getRole() == null ? "" : requester.getRole().toUpperCase();

        // התאימי אם אצלך מנהלת נקראת ADMIN / MANAGER
        boolean isManager = role.equals("ADMIN") || role.equals("MANAGER");
        if (!isManager) return null;

        List<Object[]> rows = repository.searchCustomersBasic(query, 20);

        List<CustomerPickDto> out = new ArrayList<>();
        for (Object[] r : rows) {
            out.add(new CustomerPickDto((Long) r[0], (String) r[1]));
        }
        return out;
    }
    public List<SearchResultDto> searchCatalog(String q) {
        String needle = (q == null) ? "" : q.trim().toLowerCase();
        if (needle.isEmpty()) return new ArrayList<>();

        String pattern = "%" + needle + "%";

        // 1) Tours by name/desc (case-insensitive)
        List<Tour> tourMatches = repository.findToursByNameOrDescLikeCI(pattern);

        // 2) City/POI -> cityIds (case-insensitive)
        List<Long> fromCity = repository.findCityIdsByCityNameOrDescLikeCI(pattern);
        List<Long> fromPoi  = repository.findCityIdsByPoiNameOrDescLikeCI(pattern);

        LinkedHashSet<Long> mergedCityIds = new LinkedHashSet<>();
        if (fromCity != null) mergedCityIds.addAll(fromCity);
        if (fromPoi  != null) mergedCityIds.addAll(fromPoi);

        List<Long> cityIds = new ArrayList<>(mergedCityIds);

        // 3) If we have matched cities -> bring ALL tours in those cities
        List<Tour> toursInMatchedCities = cityIds.isEmpty()
                ? new ArrayList<>()
                : repository.findToursByCityIds(cityIds);

        // 4) Union tours (dedup by tourId)
        LinkedHashMap<Long, Tour> union = new LinkedHashMap<>();
        if (toursInMatchedCities != null) {
            for (Tour t : toursInMatchedCities) union.put(t.getTourId(), t);
        }
        if (tourMatches != null) {
            for (Tour t : tourMatches) union.put(t.getTourId(), t);
        }

        if (union.isEmpty()) return new ArrayList<>();

        // 5) Load cities details for header
        Set<Long> neededCityIds = new HashSet<>();
        for (Tour t : union.values()) neededCityIds.add(t.getCityId());

        Map<Long, City> cityById = new HashMap<>();
        for (City c : repository.findCitiesByIds(new ArrayList<>(neededCityIds))) {
            cityById.put(c.getCityId(), c);
        }

        // 6) Build DTOs
        List<SearchResultDto> out = new ArrayList<>();
        for (Tour t : union.values()) {
            City c = cityById.get(t.getCityId());
            out.add(SearchResultDto.forTour(
                    t.getCityId(),
                    t.getTourId(),
                    t.getTourName(),
                    t.getDescription(),
                    c != null ? c.getCityName() : null,
                    c != null ? c.getCityDesc() : null
            ));
        }
        return out;
    }
}