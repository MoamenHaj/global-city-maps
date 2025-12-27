package org.gcm.server.service;
import com.google.gson.Gson;
import org.gcm.common.dto.PoiDto;
import org.gcm.common.dto.CityDto;

import org.gcm.common.dto.ModificationRequestDto;
import org.gcm.common.dto.TourDto;
import org.gcm.server.common.JavaSerializer;
import org.gcm.server.repo.GcmRepository;
import org.gcm.server.entity.*;
import java.util.ArrayList;
import java.util.List;

public class RequestService {
    private static RequestService instance;
    private GcmRepository repository;
    private final Gson gson = new Gson();
    private RequestService() { repository = GcmRepository.getInstance(); }

    public static RequestService getInstance() {
        if (instance == null) instance = new RequestService();
        return instance;
    }

    public boolean createRequest(Long userId, String entity, Long relatedId, String action, String data) {
        ModificationRequest req = new ModificationRequest(userId, entity, relatedId, action, data, "PENDING");
        return repository.save(req);
    }

    public List<ModificationRequestDto> getPendingRequests() {
        List<ModificationRequest> list = repository.findPendingRequests();
        List<ModificationRequestDto> dtos = new ArrayList<>();
        for (ModificationRequest req : list) {
            dtos.add(new ModificationRequestDto(
                    req.getRequestId(),
                    "Worker " + req.getUserId(),
                    req.getRelatedEntity(),
                    req.getChangeType(),
                    "Request to " + req.getChangeType(),
                    req.getNewDataJson(),
                    req.getStatus()
            ));
        }
        return dtos;
    }

    public boolean approveRequest(Long requestId) {
        ModificationRequest req = repository.findById(ModificationRequest.class, requestId);
        if (req == null) return false;

        boolean success = false;


        if ("DELETE".equalsIgnoreCase(req.getChangeType())) {
            success = handleDelete(req);
        } else {

            if ("TOUR".equalsIgnoreCase(req.getRelatedEntity())) {
                success = handleTourRequest(req);
            } else if ("CITY".equalsIgnoreCase(req.getRelatedEntity())) {
                success = handleCityRequest(req);
            } else if ("POI".equalsIgnoreCase(req.getRelatedEntity())) {
                success = handlePoiRequest(req);
            }
        }

        if (success) {
            req.setStatus("APPROVED");
            repository.update(req);
            System.out.println("✅ Request " + requestId + " APPROVED.");
        }
        return success;
    }

    private boolean handleDelete(ModificationRequest req) {
        Long id = req.getRelatedId();
        if (id == null) return false;

        String entity = req.getRelatedEntity();

        if ("TOUR".equalsIgnoreCase(entity)) {
            Tour t = repository.findById(Tour.class, id);
            return (t != null) && repository.delete(t);
        }

        if ("POI".equalsIgnoreCase(entity)) {
            Poi p = repository.findById(Poi.class, id);
            if (p == null) return false;
            try {
                return repository.delete(p);
            } catch (Exception e) {

                System.err.println("❌ Cannot delete POI ID " + id + ": It is part of an existing Tour.");
                return false;
            }
        }

        if ("CITY".equalsIgnoreCase(entity)) {
            City c = repository.findById(City.class, id);
            return (c != null) && repository.delete(c);
        }

        return false;
    }
    public boolean rejectRequest(Long requestId) {
        ModificationRequest req = repository.findById(ModificationRequest.class, requestId);
        if (req != null) {
            req.setStatus("REJECTED");
            repository.update(req);
            System.out.println("⛔ Request " + requestId + " REJECTED.");
            return true;
        }
        return false;
    }

    private boolean handleTourRequest(ModificationRequest req) {
        String rawData = req.getNewDataJson();
        if (rawData == null || rawData.isEmpty()) return false;

        try {
            Object obj = JavaSerializer.fromString(rawData);

            if (!(obj instanceof TourDto dto)) return false;


            CatalogService catalog = CatalogService.getInstance();

            if ("UPDATE".equalsIgnoreCase(req.getChangeType())) {
                if (req.getRelatedId() == null || req.getRelatedId() <= 0) return false;

                dto.setTourId(req.getRelatedId());
                catalog.addTour(dto);
                return true;
            }

            catalog.addTour(dto);
            return true;

        } catch (Exception e) {
            System.err.println("❌ Tour approve error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }



    private boolean handleCityRequest(ModificationRequest req) {
        String rawData = req.getNewDataJson();
        try {
            Object obj = JavaSerializer.fromString(rawData);

            if (obj instanceof CityDto) {
                CityDto dto = (CityDto) obj;

                if ("UPDATE".equalsIgnoreCase(req.getChangeType())) {
                    City existing = repository.findById(City.class, req.getRelatedId());
                    if (existing != null) {
                        existing.setCityName(dto.getCityName());
                        existing.setCityDesc(dto.getDescription());
                        return repository.update(existing);
                    }
                } else {
                    City newCity = new City(dto.getCityName(), dto.getDescription());
                    return repository.save(newCity);
                }
            }
        } catch (Exception e) {
            System.err.println("❌ City Serialization Error: " + e.getMessage());
        }
        return false;
    }

    private boolean handlePoiRequest(ModificationRequest req) {
        String rawData = req.getNewDataJson();
        if (rawData == null || rawData.isEmpty()) return false;

        try {
            Object obj = JavaSerializer.fromString(rawData);

            if (obj instanceof PoiDto) {
                PoiDto dto = (PoiDto) obj;

                if ("UPDATE".equalsIgnoreCase(req.getChangeType())) {
                    Poi existing = repository.findById(Poi.class, req.getRelatedId());
                    if (existing != null) {
                        existing.setPoiName(dto.getName());
                        existing.setDescription(dto.getDescription());
                        existing.setLat(dto.getLat());
                        existing.setLng(dto.getLng());
                        return repository.update(existing);
                    }
                } else {
                    Poi newPoi = new Poi();
                    newPoi.setPoiName(dto.getName());
                    newPoi.setDescription(dto.getDescription());
                    newPoi.setLat(dto.getLat());
                    newPoi.setLng(dto.getLng());
                    newPoi.setCityId(dto.getCityId());

                    PoiCategory defaultCat = repository.findById(PoiCategory.class, 1L);
                    newPoi.setCategory(defaultCat);

                    MapEntity defaultMap = repository.findById(MapEntity.class, 1L);
                    if (defaultMap != null) {
                        newPoi.setMap(defaultMap);
                    } else {
                        System.err.println("❌ Error: Default Map ID 1 not found.");
                        return false;
                    }

                    return repository.save(newPoi);
                }
            }
        } catch (Exception e) {
            System.err.println("❌ POI Serialization Error: " + e.getMessage());
        }
        return false;
    }

}