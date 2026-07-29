package com.galsendevs.fichetransmissionservice.entite.parametrage.general;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

public class ActiviteDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotBlank(message = "Le code est obligatoire")
        private String code;

        @NotBlank(message = "Le libellé est obligatoire")
        private String libelle;

        @NotBlank(message = "Le code secteur est obligatoire")
        private String secteurCode;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private String id;
        private String code;
        private String libelle;
        private String secteurId;
        private String secteurCode;
        private String secteurLibelle;
    }
}
