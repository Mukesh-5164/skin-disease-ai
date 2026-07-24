package com.skinai.entity.enums;

public enum VisitStatus {

    /** Visit has been created; image not yet uploaded or processed. */
    PENDING,

    /** Image has been received; AI pipeline is running. */
    PROCESSING,

    /** Prediction and recommendation have been successfully generated. */
    COMPLETED,

    /** AI pipeline encountered a terminal error; visit cannot be recovered. */
    FAILED
}
