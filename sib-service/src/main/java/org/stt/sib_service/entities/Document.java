package org.stt.sib_service.entities;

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

public class Document {

    @Id
    @UuidGenerator
    private String id;

    private String reference;

    private String openkmUuid;

    private String fileName;

}
