package org.gcm.common.dto;

import java.io.Serializable;

public class PeriodicalReportDto implements Serializable {
    private String cityName;       // "All Cities" or specific name
    private int totalMaps;
    private int oneTimePurchases;  // Tours/Maps bought permanently
    private int newSubscribers;    // Subscriptions started in this period
    private int renewedSubs;       // Subscriptions extended (if tracked)
    private int mapViews;          // Times maps were opened
    private int mapDownloads;      // Times maps were downloaded

    public PeriodicalReportDto(String cityName, int totalMaps, int oneTimePurchases,
                               int newSubscribers, int renewedSubs, int mapViews, int mapDownloads) {
        this.cityName = cityName;
        this.totalMaps = totalMaps;
        this.oneTimePurchases = oneTimePurchases;
        this.newSubscribers = newSubscribers;
        this.renewedSubs = renewedSubs;
        this.mapViews = mapViews;
        this.mapDownloads = mapDownloads;
    }

    // Getters
    public String getCityName() { return cityName; }
    public int getTotalMaps() { return totalMaps; }
    public int getOneTimePurchases() { return oneTimePurchases; }
    public int getNewSubscribers() { return newSubscribers; }
    public int getRenewedSubs() { return renewedSubs; }
    public int getMapViews() { return mapViews; }
    public int getMapDownloads() { return mapDownloads; }
}