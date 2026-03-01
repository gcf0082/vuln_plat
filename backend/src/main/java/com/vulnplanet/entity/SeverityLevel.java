package com.vulnplanet.entity;

public enum SeverityLevel {
    CRITICAL(1, "严重"),
    HIGH(2, "高危"),
    MEDIUM(3, "中危"),
    LOW(4, "低危"),
    INFO(5, "信息");
    
    private final int order;
    private final String description;
    
    SeverityLevel(int order, String description) {
        this.order = order;
        this.description = description;
    }
    
    public int getOrder() {
        return order;
    }
    
    public String getDescription() {
        return description;
    }
}
