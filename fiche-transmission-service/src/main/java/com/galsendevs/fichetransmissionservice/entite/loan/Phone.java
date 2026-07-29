package com.galsendevs.fichetransmissionservice.entite.loan;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Phone {
    @Id
    @UuidGenerator
    private String id;

    private String phone1;
    private String phone2;
    private String phone3;
}
