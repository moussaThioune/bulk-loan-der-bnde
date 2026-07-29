package com.galsendevs.fichetransmissionservice.dto.partner;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class FileAttachmentDto {

    @JsonProperty("type_file")
    private String typeFile;          // ex: "CNI", "RCCM", etc.

    @JsonProperty("url")
    private String url; //necessite de se connecter à openKm par l'utlisateur

    @JsonProperty("show_id")
    private String showId; //à utiliser en appelant le end-point api/documents/show/{id} avec id = showId
}
