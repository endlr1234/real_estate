package com.example.realestate.entity;

public enum MaxAmountRatio {
    RATIO_120(120), RATIO_130(130), RATIO_140(140), RATIO_150(150);

    private final int value;

    MaxAmountRatio(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
