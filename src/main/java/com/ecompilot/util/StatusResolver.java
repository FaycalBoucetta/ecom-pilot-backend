package com.ecompilot.util;

import java.util.Map;

/**
 * Resolves the parent order type from a given sub-status.
 * Core business logic: agents select sub-status ONLY, system resolves parent type automatically.
 */
public class StatusResolver {

    private static final Map<String, String> SUB_STATUS_TO_TYPE = Map.ofEntries(
        Map.entry("new", "NEW"),
        Map.entry("to_check", "NEW"),
        Map.entry("attempt_1", "PENDING"),
        Map.entry("attempt_2", "PENDING"),
        Map.entry("attempt_3", "PENDING"),
        Map.entry("confirmed", "CONFIRMED"),
        Map.entry("cancelled", "CANCELLED"),
        Map.entry("fake_number", "CANCELLED"),
        Map.entry("fake_order", "CANCELLED"),
        Map.entry("no_stock", "CANCELLED"),
        Map.entry("duplicated", "CANCELLED"),
        Map.entry("out_for_delivery", "FOLLOW"),
        Map.entry("alert", "FOLLOW"),
        Map.entry("in_return", "FOLLOW"),
        Map.entry("delivered", "COMPLETED"),
        Map.entry("returned", "COMPLETED")
    );

    public static String resolveOrderType(String subStatus) {
        return SUB_STATUS_TO_TYPE.getOrDefault(subStatus, "NEW");
    }

    public static boolean requiresStockDeduction(String subStatus) {
        return "confirmed".equals(subStatus);
    }

    public static boolean requiresStockRestock(String subStatus) {
        return "returned".equals(subStatus);
    }
}
