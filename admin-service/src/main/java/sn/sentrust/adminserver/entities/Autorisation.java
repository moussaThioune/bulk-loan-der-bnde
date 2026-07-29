package sn.sentrust.adminserver.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Table(name = "autorisation")
public class Autorisation {
    @Id
    @UuidGenerator
    private String id;
    @Column(name = "role_code")
    private String roleCode;
    @ManyToOne
    @JoinColumn(name = "privillege_id")
    private Privillege privillege;

}
