package com.PayNestApplication.risk;

/**
 * The first-pass risk label for an attempt, used to prioritise downstream reviews.
 * LOW and MEDIUM and HIGH are ordered from least to most risky.
 */
public enum RiskLevel {

    /** The amount is below the medium threshold, and the velocity check did not raise it. */
    LOW,

    /** The amount is at least the medium threshold, or velocity raised a LOW attempt. */
    MEDIUM,

    /** The amount is at least the high threshold, or velocity raised a MEDIUM attempt. */
    HIGH

}