package com.galsendevs.fichetransmissionservice.enums;

import lombok.Getter;

@Getter
public enum DeadlineMode {
    I("I", "En un plan d'amortissement"),
    M("M", "Mensuelle"),
    BI("BI", "Bimestriel"),
    Q("Q", "Quadrimestrielle"),
    S("S", "Semestrielle"),
    T("T", "Trimestrielle"),
    A("A", "Annuelle");

    private final String code;
    private final String libelle;

    DeadlineMode(String code, String libelle) {
        this.code = code;
        this.libelle = libelle;
    }

    public static DeadlineMode fromCode(String code) {
        for (DeadlineMode status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Code inconnu : " + code);
    }
}
