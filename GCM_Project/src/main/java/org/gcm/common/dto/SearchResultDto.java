package org.gcm.common.dto;

import java.io.Serializable;

public class SearchResultDto implements Serializable {
    private boolean city;      // true = city match, false = tour match
    private Long cityId;
    private Long tourId;       // null when city == true

    private String title;      // what you show in results list (cityName or tourName)
    private String matchText;  // short explanation

    private String cityName;   // ALWAYS filled (for both city/tour results)
    private String cityDesc;   // ALWAYS filled (for both city/tour results)

    public SearchResultDto() {}

    public SearchResultDto(boolean city, Long cityId, Long tourId,
                           String title, String matchText,
                           String cityName, String cityDesc) {
        this.city = city;
        this.cityId = cityId;
        this.tourId = tourId;
        this.title = title;
        this.matchText = matchText;
        this.cityName = cityName;
        this.cityDesc = cityDesc;
    }

    public boolean isCity() { return city; }
    public Long getCityId() { return cityId; }
    public Long getTourId() { return tourId; }
    public String getTitle() { return title; }
    public String getMatchText() { return matchText; }

    public String getCityName() { return cityName; }
    public String getCityDesc() { return cityDesc; }

    // Helpers (סטטי) כדי לבנות בקלות
    public static SearchResultDto forCity(Long cityId, String cityName, String cityDesc) {
        return new SearchResultDto(
                true,
                cityId,
                null,
                cityName,
                cityDesc,      // אפשר גם "Matched city" אם בא לך
                cityName,
                cityDesc
        );
    }

    public static SearchResultDto forTour(Long cityId, Long tourId,
                                          String tourName, String tourDesc,
                                          String cityName, String cityDesc) {
        return new SearchResultDto(
                false,
                cityId,
                tourId,
                tourName,
                tourDesc,      // אפשר גם "Matched tour: ..." אם בא לך
                cityName,
                cityDesc
        );
    }
}
