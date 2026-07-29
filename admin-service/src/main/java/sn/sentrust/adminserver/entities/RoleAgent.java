package sn.sentrust.adminserver.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
public class RoleAgent {
    @Id
    @UuidGenerator
    String id;
    String roleCode;
    String roleLibele;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "role_agent_privillege",
            joinColumns = @JoinColumn(name = "role_agent_id"),
            inverseJoinColumns = @JoinColumn(name = "privillege_id"))
    @JsonIgnore
    private List<Privillege> privilleges;
}
