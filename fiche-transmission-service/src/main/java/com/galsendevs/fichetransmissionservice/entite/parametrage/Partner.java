package com.galsendevs.fichetransmissionservice.entite.parametrage;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "partner",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_partner_code", columnNames = "code")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Partner extends BaseEntity {

    @Id
    @UuidGenerator
    private String id;

    @Column(nullable = false, length = 120)
    private String libelle;

    @Column(nullable = false, length = 40)
    private String code;

    @Column(length = 200)
    @JsonIgnore
    private String baseUrl;

    @Column( length = 120)
    @JsonIgnore
    private String username;

    @Column(length = 1200)
    @JsonIgnore
    private String passwordEncrypted;

    @Column(length = 1200)
    @JsonIgnore
    private String authorizationToken;
}
