package com.galsendevs.fichetransmissionservice.enums;

import lombok.Getter;

@Getter
public enum FileStatus {
    CREATE, VALIDATE, COMMITTEE_VALIDATE, APPROVED, PROCESSED, FINANCED, CANNCELLED, REJECTED, CLOSED;
}

