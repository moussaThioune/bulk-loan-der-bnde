package sn.sentrust.adminserver.entities;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class User {
    @Id
    @UuidGenerator
    private String id;
    @Column(name = "username")
    @NotBlank(message = "username est obligatoire")
    private String username;
    @Column(name = "password")
    @NotBlank(message = "password est obligatoire")
    private String password;
    @Column(name = "first_name")
    @NotBlank(message = "firstname est obligatoire")
    private String firstName;
    @Column(name = "last_name")
    @NotBlank(message = "lastname est obligatoire")
    private String lastName;
    @Column(name = "telephone")

    private String telephone;
    @Column(name = "email")
    @NotBlank(message = "l'email est obligatoire")
    private String email;
    @NotBlank(message = "le role est obligatoire")
    private String role;
    private boolean enabled = true;
    private LocalDateTime creationDate =  LocalDateTime.now();

}
