package com.example.split.expense.enums;

import java.util.Arrays;

public enum OperationStatus {

    SUCCESS,
    FAILURE;

    public static OperationStatus fromString(String value){
        return Arrays.stream(OperationStatus.values())
                .filter(status -> status.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(()-> new IllegalArgumentException("Invalid status. Allowed: SUCCESS, FAILURE"));
    }

}
