package org.gcm.common.dto;


import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class CityCreationBundleDto implements Serializable {
    private CityDto city;
    private List<TourDto> tours = new ArrayList<>();
    private List<PoiDto> pois = new ArrayList<>();

    public CityCreationBundleDto() {}

    public CityCreationBundleDto(CityDto city, List<TourDto> tours, List<PoiDto> pois) {
        this.city = city;
        if (tours != null) this.tours = tours;
        if (pois != null) this.pois = pois;
    }

    public CityDto getCity() { return city; }
    public void setCity(CityDto city) { this.city = city; }

    public List<TourDto> getTours() { return tours; }
    public void setTours(List<TourDto> tours) { this.tours = tours; }

    public List<PoiDto> getPois() { return pois; }
    public void setPois(List<PoiDto> pois) { this.pois = pois; }
}
