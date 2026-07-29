package sn.sentrust.adminserver.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.util.ArrayList;
import java.util.List;


@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Table(name = "privillege")
public class Privillege {

    @Id
    @UuidGenerator
    private String id;

    private String code;
    private String name;
    private Integer ordre;
    private Integer niveau;
    private String uri;
    private String icon;
    private String description;
    private Boolean menu = false;

    @ManyToOne
    @JoinColumn(name = "parent_privillege_id")
    @JsonBackReference
    private Privillege parentPrivillege;
    @OneToMany(mappedBy = "parentPrivillege", fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<Privillege> children = new ArrayList<>();

    @OneToMany(mappedBy = "privillege", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @JsonIgnore
    private List<Autorisation> autorisations;


}
