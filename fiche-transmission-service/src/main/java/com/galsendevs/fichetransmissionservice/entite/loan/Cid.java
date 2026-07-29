package com.galsendevs.fichetransmissionservice.entite.loan;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cid {
    @Id
    @UuidGenerator
    private String id;

    private LocalDate issueDate;
    private LocalDate expireDate;
    private String type;
    private String number;
}
