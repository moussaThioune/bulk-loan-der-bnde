package com.galsendevs.fichetransmissionservice.enums;

import lombok.Getter;


@Getter
public enum CategorieClient {


    P("Personne physique"),
    B("Personnes morales"),
    G("Gouvernement"),
    C("Personne physique commerçante");

    private final String description;

    CategorieClient(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
