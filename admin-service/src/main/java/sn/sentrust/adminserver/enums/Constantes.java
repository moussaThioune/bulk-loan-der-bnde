package sn.sentrust.adminserver.enums;

public interface Constantes {

    //DECLARATION ROLE_ADMIN
    String ROLE_ADMIN = "ROLE_ADMIN";

    //Conexte paramètres généraux
    String CONTEXTE_GENERAL = "GENERAL";

    //Type de donnée
    String TYPE_STRING = "STRING";
    String TYPE_INTEGER = "INTEGER";
    String TYPE_DOUBLE = "DOUBLE";
    String TYPE_BOOLEAN = "BOOLEAN";

    //Les statuts
    String STATUT_SAISI = "SAISI";
    String STATUT_ACTIVE = "ACTIVE";
    String STATUT_DESACTIVE = "DESACTIVE";

    String STATUT_ENVOYE = "ENVOYE";
    String STATUT_EN_COURS = "EN_COURS";
    String STATUT_INITIE = "INITIE";
    String STATUT_ECHEC = "ECHEC";
    String STATUT_ACCEPTE = "ACCEPTE";
    String STATUT_REJETE = "REJETE";

    String STATUT_SUCCESS = "SUCCESS";
    String STATUT_FAILED = "FAILED";




    //Acceptant revendication alias
    String ACCEPTANT_CLIENT = "CLIENT";
    String ACCEPTANT_PARTICIPANT = "PARTICIPANT";

    //Type Reponse pour local notification
    String REPONSE_TYPE_CREATION_ALIAS = "CREATION_ALIAS";
    String REPONSE_TYPE_RECHERCHE_ALIAS = "RECHERCHE_ALIAS";
    String REPONSE_TYPE_VERIFICATIONS_IDENTITES = "VERIFICATION_IDENTITES";
    String REPONSE_TYPE_TRANSFERT_REPONSE = "TRANSFERT_REPONSE";
    String REPONSE_TYPE_DEMANDE_PAIEMENT_REPONSE = "TRANSFERT_REPONSE";


    //Type partage üaiement
    String TYPE_PARTAGE_PAIEMENT_PART = "PARTE";
    String TYPE_PARTAGE_PAIEMENT_MONTANT = "MONTANT";
    String TYPE_PARTAGE_PAIEMENT_POURCENTAGE = "POURCENTAGE";


}
