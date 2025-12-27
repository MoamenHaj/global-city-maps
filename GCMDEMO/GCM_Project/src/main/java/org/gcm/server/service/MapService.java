package org.gcm.server.service;

import org.gcm.common.dto.MapDto;
import org.gcm.common.dto.MapResponseDto;
import org.gcm.common.dto.PoiDto;
import org.gcm.server.repo.GcmRepository;
import org.gcm.server.entity.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MapService {
    private static MapService instance;
    private GcmRepository repository;

    private MapService() {
        this.repository = GcmRepository.getInstance();
    }

    public static MapService getInstance() {
        if (instance == null) instance = new MapService();
        return instance;
    }


    public MapResponseDto getMapForTour(long tourId, AppUser user) throws IllegalAccessException {
        Tour tour = repository.findById(Tour.class, tourId);
        if (tour == null) throw new IllegalArgumentException("Error: Tour not found.");

        boolean isAuthorized = checkAuthorization(tourId, user);
        if (!isAuthorized) {
            throw new IllegalAccessException("Error: Map access requires a valid purchase.");
        }

        MapEntity mapEntity = tour.getMap();
        MapDto mapDto = (mapEntity != null) ? new MapDto(mapEntity.getId(), mapEntity.getProvider(), mapEntity.getZoom()) : null;

        List<PoiDto> poiDtos = repository.getTourStopsOrdered(tourId);

        return new MapResponseDto(mapDto, poiDtos);
    }

    public synchronized boolean purchaseMap(long tourId, AppUser user) {
        if (user == null) {
            System.err.println("❌ Purchase failed: User is null.");
            return false;
        }

        try {
            boolean isAlreadyPurchased = repository.hasPurchased(user.getUserId(), tourId);
            if (isAlreadyPurchased) {
                System.out.println(" Purchase already exists for user: " + user.getUsername());
                return true;
            }

            Purchase purchase = new Purchase(user.getUserId(), tourId);
            boolean isSaved = repository.save(purchase);

            if (isSaved) {
                System.out.println(" Purchase successful for user: " + user.getUsername());
                return true;
            } else {
                System.err.println(" Purchase save failed.");
                return false;
            }
        } catch (Exception e) {
            System.err.println(" Purchase failed due to exception: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private boolean checkAuthorization(long tourId, AppUser user) {
        if (user == null) {
            return false;
        }

        AppUser dbUser = repository.findById(AppUser.class, user.getUserId());
        String role = (dbUser != null) ? dbUser.getRole() : "CUSTOMER";

        if (!"CUSTOMER".equalsIgnoreCase(role)) {
            return true;
        }

        return repository.hasPurchased(user.getUserId(), tourId);
    }


    private List<PoiDto> buildPoiDtoList(Tour tour) {
        List<PoiDto> poiDtos = new ArrayList<>();
        if (tour.getStops() != null) {
            List<TourStop> sortedStops = new ArrayList<>(tour.getStops());
            sortedStops.sort(Comparator.comparingInt(TourStop::getStopOrder));

            for (TourStop stop : sortedStops) {
                Poi p = stop.getPoi();
                poiDtos.add(new PoiDto(
                        p.getPoiId(),
                        p.getPoiName(),
                        p.getDescription(),
                        p.getLat(),
                        p.getLng(),
                        p.getCityId()
                ));
            }
        }
        return poiDtos;
    }


}