package com.galsendevs.fichetransmissionservice.enums;

import lombok.ToString;

public enum TermPriority {
    MAIN("MAIN", "terme principale"),
    SECONDARY("SECONDARY", "termes secondaires");

    private final String code;
    private final String libelle;

    TermPriority(String code, String libelle) {
        this.code = code;
        this.libelle = libelle;
    }

    public String getCode() {
        return code;
    }

    public String getLibelle() {
        return libelle;
    }

    public static TermPriority fromCode(String code) {
        for (TermPriority status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Code inconnu : " + code);
    }
}
