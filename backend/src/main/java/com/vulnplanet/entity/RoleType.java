package com.vulnplanet.entity;

public enum RoleType {
    SUPER_ADMIN(1),
    ADMIN(2),
    USER(3);
    
    private final int priority;
    
    RoleType(int priority) {
        this.priority = priority;
    }
    
    public int getPriority() {
        return priority;
    }
}
