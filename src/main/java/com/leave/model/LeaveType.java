package com.leave.model;

public enum LeaveType {
    PUBLIC_HOLIDAY("公假"),
    BEREAVEMENT("喪假"),
    SICK("病假"),
    PERSONAL("事假"),
    WORK_INJURY("工傷假");

    private final String displayName;

    LeaveType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
