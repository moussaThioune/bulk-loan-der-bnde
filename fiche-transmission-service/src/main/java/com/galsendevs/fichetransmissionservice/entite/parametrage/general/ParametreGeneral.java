package com.galsendevs.fichetransmissionservice.entite.parametrage.general;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "parametre_general")
public class ParametreGeneral {
    @Id
    private String code;

    private String description;

    private String valeur;

    private String type;

    private String context;
}
