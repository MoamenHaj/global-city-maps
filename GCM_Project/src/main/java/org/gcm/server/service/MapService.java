package org.gcm.server.service;
import org.gcm.common.dto.MapDto;
import org.gcm.common.dto.MapResponseDto;
import org.gcm.common.dto.PoiDto;
import org.gcm.server.entity.AppUser;
import org.gcm.server.entity.MapEntity;
import org.gcm.server.entity.Purchase;
import org.gcm.server.entity.Tour;
import org.gcm.server.repo.GcmRepository;

import java.util.List;

public class MapService {

    private final GcmRepository repository;

    private MapService() {
        this.repository = GcmRepository.getInstance();
    }

    private static class Holder {
        private static final MapService INSTANCE = new MapService();
    }

    public static MapService getInstance() {
        return Holder.INSTANCE;
    }

    public MapResponseDto getMapForTour(long tourId, AppUser user) throws IllegalAccessException {
        Tour tour = repository.findById(Tour.class, tourId);
        if (tour == null) throw new IllegalArgumentException("Error: Tour not found.");

        if (!checkAuthorization(tourId, user)) {
            throw new IllegalAccessException("Error: Map access requires a valid purchase.");
        }

        MapEntity mapEntity = tour.getMap();
        MapDto mapDto = (mapEntity != null)
                ? new MapDto(mapEntity.getId(), mapEntity.getProvider(), mapEntity.getZoom())
                : null;

        // ✅ single source of truth (repository)
        List<PoiDto> poiDtos = repository.getTourStopsOrdered(tourId);

        return new MapResponseDto(mapDto, poiDtos);
    }

    public boolean purchaseMap(long tourId, AppUser user) {
        if (user == null) return false;

        boolean already = repository.hasPurchased(user.getUserId(), tourId);
        if (already) return true;

        return repository.save(new Purchase(user.getUserId(), tourId));
    }

    private boolean checkAuthorization(long tourId, AppUser user) {
        if (user == null) return false;

        AppUser dbUser = repository.findById(AppUser.class, user.getUserId());
        String role = (dbUser != null && dbUser.getRole() != null) ? dbUser.getRole() : "CUSTOMER";

        // Managers/workers/admins see maps without purchase
        if (!"CUSTOMER".equalsIgnoreCase(role)) return true;

        // Customer must purchase
        return repository.hasPurchased(user.getUserId(), tourId);
    }
}
