package com.galsendevs.fichetransmissionservice.enums;

import lombok.Getter;


@Getter
public enum ParamGen {

    //Fiche transmission
    ENVOI_DES_FICHES_TRANSMISSION("ENVOI_DES_FICHES_TRANSMISSION", "Activation et désactivation de l'envois des fiches de transmission par le batch", "false", Constantes.TYPE_BOOLEAN, Constantes.FICHE_TRANSMISSION),

    //Notification par mail
    MOTIFICATION_FICHE_TRANSMISSION_CREE("MOTIFICATION_FICHE_TRANSMISSION_CREE", "Liste des mails (séparés par des virgules) pour la notification fichier de transmission créés.", null, Constantes.TYPE_STRING, Constantes.NOTIFICATION_PAR_MAIL),
    MOTIFICATION_FICHE_TRANSMISSION_VALIDE("MOTIFICATION_FICHE_TRANSMISSION_VALIDE", "Liste des mails (séparés par des virgules) pour la notification fichier de transmission validés.", null, Constantes.TYPE_STRING, Constantes.NOTIFICATION_PAR_MAIL),
    MOTIFICATION_ORDRE_VIREMENT("MOTIFICATION_ORDRE_VIREMENT", "Liste des mails (séparés par des virgules) pour la notification des ordres de virement.", null, Constantes.TYPE_STRING, Constantes.NOTIFICATION_PAR_MAIL);

    private final String code;
    private final String description;
    private final String valeur;
    private final String type;
    private final String context;

    ParamGen(String code, String description, String valeur, String type, String context) {
        this.code = code;
        this.description = description;
        this.valeur = valeur;
        this.type = type;
        this.context = context;
    }
}
