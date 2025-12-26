package org.gcm.common.dto;

import java.io.Serializable;

public class PoiDto implements Serializable {
    // ... existing fields ...
    private Long poiId;
    private String name;
    private String description;
    private double lat;
    private double lng;
    private int orderIndex;

    // ✅ NEW FIELD: Link to the City
    private Long cityId;

    // ... existing constructors ...
    public PoiDto(Long poiId, String name, String description, double lat, double lng, int orderIndex) {
        this.poiId = poiId;
        this.name = name;
        this.description = description;
        this.lat = lat;
        this.lng = lng;
        this.orderIndex = orderIndex;
    }

    // ... existing getters ...

    // ✅ ADD THESE FOR CITY ID
    public Long getCityId() { return cityId; }
    public void setCityId(Long cityId) { this.cityId = cityId; }

    // ... existing getId, getName, etc. ...
    public Long getId() { return poiId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getLat() { return lat; }
    public double getLng() { return lng; }

    @Override
    public String toString() { return name; }
}