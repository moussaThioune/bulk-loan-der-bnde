package sn.sentrust.adminserver.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.util.Date;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class AuthToken {
    @Id
    @UuidGenerator
    private String id;
    private String customerCode;
    private String token;
    private Date expirationDate;
}

