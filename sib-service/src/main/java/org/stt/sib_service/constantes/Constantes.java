package org.stt.sib_service.constantes;

public final class Constantes {

    private Constantes() {}

    public static final String ERR_400_MESSAGE = "Requête invalide";
    public static final String ERR_401_MESSAGE = "Non autorisé";
    public static final String ERR_404_MESSAGE = "Non trouvé";
    public static final String ERR_405_MESSAGE = "Méthode non autorisée";
    public static final String ERR_406_MESSAGE = "Non acceptable";
    public static final String ERR_415_MESSAGE = "Type de média non supporté";
    public static final String ERR_500_MESSAGE = "Erreur interne du serveur";
    public static final String ERR_501_MESSAGE = "Not Implemented";
    public static final String ERR_503_MESSAGE = "Service indisponible";

    public static final String TRANSFER_SUCCESS_TXSTS = "<TxSts>ACSP</TxSts>";

    public static final String ERR_400_DESCRIPTION =
            "Le serveur n'a pas pu comprendre la requête en raison d'une syntaxe invalide. "
                    + "Veuillez vérifier votre requête et réessayer.";

    public static final String ERR_401_DESCRIPTION =
            "Token invalide ou expiré. "
                    + "Veuillez vous authentifier et réessayer.";

    public static final String ERR_404_DESCRIPTION =
            "La ressource demandée est introuvable sur ce serveur. "
                    + "Veuillez vérifier l'URL et réessayer.";

    public static final String ERR_405_DESCRIPTION =
            "La méthode HTTP utilisée n'est pas autorisée pour cette ressource. "
                    + "Veuillez vérifier les méthodes autorisées et réessayer.";

    public static final String ERR_406_DESCRIPTION =
            "La ressource demandée n'est pas disponible dans un format acceptable pour le client. "
                    + "Veuillez modifier votre requête et réessayer.";

    public static final String ERR_415_DESCRIPTION =
            "Le serveur ne peut pas traiter la requête car le format de média n'est pas supporté. "
                    + "Veuillez vérifier le type de média et réessayer.";

    public static final String ERR_500_DESCRIPTION =
            "Une erreur inattendue s'est produite sur le serveur, empêchant la requête d'être traitée. "
                    + "Veuillez réessayer plus tard ou contacter l'administrateur si le problème persiste.";

    public static final String ERR_501_DESCRIPTION =
            "La fonctionnalité demandée n'est pas prise en charge par le serveur. "
                    + "Veuillez vérifier la requête ou contacter l'administrateur pour plus d'informations.";

    public static final String ERR_503_DESCRIPTION =
            "Le serveur est temporairement incapable de traiter la requête. "
                    + "Veuillez réessayer plus tard ou contacter l'administrateur.";


    public static final String ERR_BODY_NULL =
            "Le corps de la requête est invalide ou incomplet. "
                    + "Veuillez vérifier votre requête et réessayer.";

    public static final String ERR_FILE_CONTENT_REQUIRED =
            "Le contenu du fichier (fileContent) est obligatoire.";

    public static final String ERR_CUSTOMER_NUMBER_REQUIRED =
            "Le numéro client (customerNumber) est obligatoire.";

    public static final String ERR_NO_RESPONSE =
            "Aucune réponse reçue du serveur.";

    public static final String ERR_NO_DOCUMENT =
            "Aucun document trouvé pour ce client.";

    public static final String ERR_NO_DCO =
            "Aucune donnée DCO disponible.";

    public static final String ERR_NO_AGENCE =
            "Aucune agence disponible.";


    public static final String LOG_TOKEN          = "getCustomerDetail token : {}";
    public static final String LOG_TOKEN_DCO      = "getDco token : {}";
    public static final String LOG_TOKEN_AGENCE   = "getListeAgence token : {}";
    public static final String LOG_TOKEN_GED      = "createDocument token : {}";
    public static final String LOG_TOKEN_GED_SEARCH = "searchDocuments token : {}";

    public static final String LOG_FEIGN_ERROR    = "Erreur Feign [status={}] : {}";
    public static final String LOG_UNEXPECTED     = "Erreur inattendue : {}";
}
