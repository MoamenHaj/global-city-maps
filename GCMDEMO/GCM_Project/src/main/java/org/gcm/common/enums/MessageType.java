package org.gcm.common.enums;

public enum MessageType {
    // --- Client Requests (طلبات العميل) ---
    GET_CATALOG_REQUEST,       // طلب قائمة المدن
    UPDATE_PRICE_REQUEST,      // طلب تحديث سعر

    // --- Server Responses (ردود السيرفر) ---
    GET_CATALOG_RESPONSE,      // الرد بقائمة المدن
    UPDATE_PRICE_RESPONSE,     // الرد بنجاح/فشل التحديث
    ERROR_RESPONSE,

    // --- Authentication New Types ---
    LOGIN_REQUEST,          // العميل يرسل (username, password)
    LOGIN_RESPONSE,         // السيرفر يرد بـ (UserDto أو null)

    REGISTER_REQUEST,       // العميل يرسل بيانات تسجيل جديدة
    REGISTER_RESPONSE,      // السيرفر يرد بنجاح أو فشل

    // --- WORKER ACTIONS ---
    WORKER_UPDATE_REQUEST,       // Client -> Server: "I want to change the price/add POI"
    WORKER_UPDATE_RESPONSE,      // Server -> Client: "Request received and saved as PENDING"

    // --- MANAGER INBOX ACTIONS ---
    GET_PENDING_REQUESTS,        // Client -> Server: "Show me all items waiting for approval"
    GET_PENDING_REQUESTS_RESPONSE, // Server -> Client: Sends List<ModificationRequestDto>

    // --- MANAGER DECISIONS ---
    APPROVE_REQUEST,             // Client -> Server: "Approve this change (Apply it to DB)"
    APPROVE_REQUEST_RESPONSE,    // Server -> Client: "Success, change applied"

    REJECT_REQUEST,              // Client -> Server: "Reject this change"
    REJECT_REQUEST_RESPONSE,     // Server -> Client: "Success, request marked as rejected"

    // --- CITY MANAGEMENT (ADDED) ---
    ADD_CITY_REQUEST,
    ADD_CITY_RESPONSE,
    //add poi's
    ADD_POI_REQUEST,
    ADD_POI_RESPONSE,
    // 🔴 ADD THESE LINES FOR DELETE CITY 🔴
    DELETE_CITY_REQUEST,
    DELETE_CITY_RESPONSE,

    // --- TOUR MANAGEMENT (THE NEW STUFF) ---
    GET_CITY_TOURS,
    GET_CITY_TOURS_RESPONSE,

    // 🔴 ADD THESE FOR TOUR EDITING TO WORK 🔴
    ADD_TOUR_REQUEST,
    ADD_TOUR_RESPONSE,

    UPDATE_TOUR_REQUEST,
    UPDATE_TOUR_RESPONSE,

    DELETE_TOUR_REQUEST,
    DELETE_TOUR_RESPONSE,

    GET_CITY_POIS,
    GET_CITY_POIS_RESPONSE,
    
    // ✅ NEW: Purchase Tour
    PURCHASE_TOUR_REQUEST,
    PURCHASE_TOUR_RESPONSE,
    
    // ✅ NEW: Statistics
    GET_PURCHASE_REPORT,
    GET_PURCHASE_REPORT_RESPONSE,
    
    // ✅ NEW: Map Features
    GET_MAP_REQUEST,
    GET_MAP_RESPONSE
}