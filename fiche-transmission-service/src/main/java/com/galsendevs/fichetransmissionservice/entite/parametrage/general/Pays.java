package com.galsendevs.fichetransmissionservice.entite.parametrage.general;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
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
public class Pays {

    @Id
    @UuidGenerator
    private String id;
    @Column(unique = true, nullable = false)
    private String code; //code alpha 2
    private String codeNumerique;
    @NotBlank(message = "Libelle is required")
    private String libelle;
}
