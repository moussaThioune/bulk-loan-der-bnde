package com.galsendevs.fichetransmissionservice.entite.parametrage.general;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Secteur {

    @Id
    @UuidGenerator
    private String id;
    private String code;
    private String libelle;
}
