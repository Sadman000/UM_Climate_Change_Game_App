package com.appengers.climatechangegameapp.data.enums;

public enum PreparednessCategory {
    MEDICAL("Medical"),
    FOOD_WATER("Food and Water"),
    POWER_BATTERIES("Power and Batteries"),
    CLOTHING_SHELTER("Clothing and Shelter"),
    HYGIENE_SANITATION("Hygiene and Sanitation"),
    COMMUNICATION("Communication"),
    TOOLS("Tools"),
    CASH("Cash"),
    DOCUMENTS("Documents"),

    OTHERS("Others");

    private final String category;

    PreparednessCategory(String category) {
        this.category = category;
    }

    public String getCategory() {
        return category;
    }
}
