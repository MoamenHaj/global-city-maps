/*package org.gcm.server;

import org.gcm.server.db.GcmRepository;
import org.gcm.common.dto.CitySummaryDto;
import java.util.List;

public class TestDb {
    public static void main(String[] args) {
        System.out.println("--- Start Testing DB ---");

        // 1. محاولة الاتصال
        GcmRepository repo = GcmRepository.getInstance();

        // 2. جلب البيانات من View
        List<CitySummaryDto> cities = repo.getCityCatalog();

        System.out.println("\n--- City List From Database ---");
        for (CitySummaryDto city : cities) {
            System.out.println(city.toString());
        }

        System.out.println("\n--- End Testing ---");
    }
}*/