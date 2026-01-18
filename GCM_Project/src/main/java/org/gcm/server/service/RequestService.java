package org.gcm.server.service;

import org.gcm.common.dto.*;
import org.gcm.common.serialization.JavaSerializer;
import org.gcm.server.entity.*;
import org.gcm.server.repo.GcmRepository;

import java.util.ArrayList;
import java.util.List;

public class RequestService {

    private static RequestService instance;
    private final GcmRepository repository;

    private RequestService() {
        repository = GcmRepository.getInstance();
    }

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

        boolean success;

        // ✅ capture tourId BEFORE delete (only relevant if deleting a tour)
        Long tourIdBeforeDelete = null;
        if ("DELETE".equalsIgnoreCase(req.getChangeType()) && "TOUR".equalsIgnoreCase(req.getRelatedEntity())) {
            tourIdBeforeDelete = req.getRelatedId();
        }

        if ("DELETE".equalsIgnoreCase(req.getChangeType())) {
            success = handleDelete(req);
        } else if ("TOUR".equalsIgnoreCase(req.getRelatedEntity())) {
            success = handleTourRequest(req);
        } else if ("CITY".equalsIgnoreCase(req.getRelatedEntity())) {
            success = handleCityRequest(req);
        } else if ("POI".equalsIgnoreCase(req.getRelatedEntity())) {
            success = handlePoiRequest(req);
        } else {
            success = false;
        }

        if (success) {
            req.setStatus("APPROVED");
            repository.update(req);
            afterApproveNotifyTourBuyers(req, null);
            // ✅ bump version + notify ONLY for TOUR changes (create/update/delete)
            if ("TOUR".equalsIgnoreCase(req.getRelatedEntity())) {
                afterApproveBumpTourVersionAndNotify(req, tourIdBeforeDelete);
            }

            System.out.println("✅ Request " + requestId + " APPROVED.");
        } else {
            System.out.println("❌ Request " + requestId + " NOT approved (handler returned false).");
        }

        return success;
    }

    public boolean rejectRequest(Long requestId) {
        ModificationRequest req = repository.findById(ModificationRequest.class, requestId);
        if (req != null) {
            req.setStatus("REJECTED");
            repository.update(req);
            System.out.println("Request " + requestId + " REJECTED.");
            return true;
        }
        return false;
    }

    // ----------------------------
    // Handlers
    // ----------------------------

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
                System.err.println("Cannot delete POI ID " + id + ": It is part of an existing Tour.");
                return false;
            }
        }

        if ("CITY".equalsIgnoreCase(entity)) {
            City c = repository.findById(City.class, id);
            return (c != null) && repository.delete(c);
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
                return catalog.updateTour(dto);
            }

            // CREATE
            catalog.addTour(dto);
            return true;

        } catch (Exception e) {
            System.err.println("Tour approve error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private boolean handleCityRequest(ModificationRequest req) {
        String rawData = req.getNewDataJson();
        if (rawData == null || rawData.isEmpty()) return false;

        try {
            Object obj = JavaSerializer.fromString(rawData);
            CatalogService catalog = CatalogService.getInstance();

            // Bundle create (City + Tours + POIs)
            if (obj instanceof CityCreationBundleDto bundle) {
                if (!"CREATE".equalsIgnoreCase(req.getChangeType())) return false;
                return catalog.addCityWithDetails(bundle);
            }

            // CityDto only
            if (!(obj instanceof CityDto dto)) return false;

            if ("UPDATE".equalsIgnoreCase(req.getChangeType())) {
                return catalog.updateCity(req.getRelatedId(), dto);
            } else {
                return catalog.addCity(dto);
            }

        } catch (Exception e) {
            System.err.println("City approve error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private boolean handlePoiRequest(ModificationRequest req) {
        String rawData = req.getNewDataJson();
        if (rawData == null || rawData.isEmpty()) return false;

        try {
            Object obj = JavaSerializer.fromString(rawData);
            if (!(obj instanceof PoiDto dto)) return false;

            CatalogService catalog = CatalogService.getInstance();

            if ("UPDATE".equalsIgnoreCase(req.getChangeType())) {
                return catalog.updatePoi(req.getRelatedId(), dto);
            } else {
                return catalog.addPoi(dto);
            }

        } catch (Exception e) {
            System.err.println("POI approve error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ----------------------------
    // Tour Version + Notify Buyers
    // ----------------------------
    private void afterApproveNotifyTourBuyers(ModificationRequest req, Long tourIdOverride) {
        try {
            // 1) Which tour was affected?
            Long tourId = (tourIdOverride != null) ? tourIdOverride : resolveTourIdFromRequest(req);
            if (tourId == null) return;

            // 2) Current version
            Integer ver = repository.getTourVersionNo(tourId);
            int v = (ver == null) ? 1 : ver;

            // 3) All customers who purchased this tour
            List<Long> userIds = repository.findUsersWhoPurchasedTour(tourId);
            if (userIds == null || userIds.isEmpty()) return;

            String subject = "Tour map updated";
            String body =
                    "A new approved version is available for Tour ID " + tourId +
                            ". Version: v" + v + ".0";

            // 4) Create a SupportRequest notification for each user
            for (Long uid : userIds) {
                SupportRequest msg = new SupportRequest(
                        uid,
                        subject,
                        body,
                        null,      // response
                        "OPEN"     // status
                );
                repository.save(msg);
            }

            System.out.println("✅ Notified " + userIds.size() + " buyers for tourId=" + tourId + " version=" + v);

        } catch (Exception e) {
            System.err.println("Notify buyers failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void afterApproveBumpTourVersionAndNotify(ModificationRequest req, Long tourIdOverride) {
        try {
            // If deleting a tour, we captured tourIdBeforeDelete and pass it here.
            Long tourId = (tourIdOverride != null) ? tourIdOverride : req.getRelatedId();
            if (tourId == null) return;

            // 1) bump tour.version_no
            repository.bumpTourVersion(tourId);

            // 2) get new version_no for message
            Integer newVer = repository.getTourVersionNo(tourId);
            if (newVer == null) newVer = 1;

            // 3) notify users who purchased THIS tour
            List<Long> userIds = repository.findUsersWhoPurchasedTour(tourId);
            if (userIds != null) {
                for (Long uid : userIds) {
                    SupportRequest msg = new SupportRequest(
                            uid,
                            "Tour update available",
                            "A new approved tour version is available for tour " + tourId +
                                    ". Version: v" + newVer + ".0",
                            null,
                            "OPEN"
                    );
                    repository.save(msg);
                }
            }

        } catch (Exception e) {
            System.err.println("Tour version bump/notify failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private Long resolveTourIdFromRequest(ModificationRequest req) {
        String entity = req.getRelatedEntity();
        String change = req.getChangeType();

        // If request is about TOUR -> relatedId is the tourId
        if ("TOUR".equalsIgnoreCase(entity)) {
            return req.getRelatedId();
        }

        // If request is about POI -> we need to find which tours include this POI (optional)
        // Minimal approach: notify only on TOUR updates.
        // So for POI/CITY changes we skip notifications:
        if ("POI".equalsIgnoreCase(entity) || "CITY".equalsIgnoreCase(entity)) {
            return null;
        }

        // DELETE TOUR (still a tour request)
        if ("DELETE".equalsIgnoreCase(change) && "TOUR".equalsIgnoreCase(entity)) {
            return req.getRelatedId();
        }

        return null;
    }

}
