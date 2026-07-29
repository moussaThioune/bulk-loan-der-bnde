package sn.sentrust.adminserver;
import org.springframework.boot.CommandLineRunner;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import sn.sentrust.adminserver.repository.AutorisationRepository;
import sn.sentrust.adminserver.repository.PrivillegeRepository;
import sn.sentrust.adminserver.service.Adminservice;

@SpringBootApplication
@EnableFeignClients
@EnableDiscoveryClient
public class AdminServiceApplication {
    //private final PrivillegeRepository privillegeRepository;
    //private final AutorisationRepository autorisationRepository;
    private final Adminservice adminservice;

   /* public AdminServiceApplication(PrivillegeRepository privillegeRepository,
                                   AutorisationRepository autorisationRepository,
                                   Adminservice adminservice) {
        this.privillegeRepository = privillegeRepository;
        this.autorisationRepository = autorisationRepository;
        this.adminservice = adminservice;
    }*/

    public AdminServiceApplication(Adminservice adminservice) {
        this.adminservice = adminservice;
    }

    public static void main(String[] args) {
        SpringApplication.run(AdminServiceApplication.class, args);
    }


    @Bean
    CommandLineRunner commandLineRunner(
            PrivillegeRepository privillegeRepository,
            AutorisationRepository autorisationRepository) {
        return args -> {
            /*try {
                ClassPathResource resource = new ClassPathResource("data/privillege.json");
                if (!resource.exists()) {
                    System.err.println("Fichier privillege.json introuvable dans data/");
                    return;
                }

                String json = IOUtils.toString(resource.getInputStream(), StandardCharsets.UTF_8);
                JsonArray jsonArray = JsonParser.parseString(json).getAsJsonArray();
                adminservice.importPrivilegesFromJson(jsonArray, null);
                System.out.println("Privilèges importés avec succès");
            } catch (Exception e) {
                System.err.println("Erreur lors de l'import des privilèges: " + e.getMessage());
                e.printStackTrace();
            }

            try {
                ClassPathResource resource2 = new ClassPathResource("data/autorisation.json");
                if (!resource2.exists()) {
                    System.err.println("Fichier autorisation.json introuvable dans data/");
                    return;
                }

                String json2 = IOUtils.toString(resource2.getInputStream(), StandardCharsets.UTF_8);
                JsonArray jsonArray2 = JsonParser.parseString(json2).getAsJsonArray();

                for (JsonElement element : jsonArray2) {
                    try {
                        JsonObject jsonObject = element.getAsJsonObject();

                        if (jsonObject.has("role") && jsonObject.has("privillege")) {
                            String roleCode = jsonObject.get("role").getAsString();
                            JsonElement privillegeElement = jsonObject.get("privillege");

                            if (privillegeElement.isJsonArray()) {
                                JsonArray privileges = privillegeElement.getAsJsonArray();

                                for (JsonElement priv : privileges) {
                                    String code = priv.getAsString();
                                    Optional<Privillege> optionalPrivillege = privillegeRepository.findByCode(code);

                                    if (optionalPrivillege.isPresent()) {
                                        Privillege privillege = optionalPrivillege.get();

                                        Autorisation autorisation = autorisationRepository.findByRoleCodeAndPrivillege(roleCode, privillege);
                                        if (autorisation == null) {
                                            autorisation = new Autorisation();
                                            autorisation.setRoleCode(roleCode);
                                            autorisation.setPrivillege(privillege);
                                            autorisationRepository.save(autorisation);
                                            System.out.println("Autorisation créée: " + roleCode + " -> " + code);
                                        }
                                    } else {
                                        System.out.println("Aucun privilège trouvé avec le code: " + code);
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Erreur lors du traitement d'une autorisation: " + e.getMessage());
                    }
                }
                System.out.println("Autorisations importées avec succès");
            } catch (Exception e) {
                System.err.println("Erreur lors de l'import des autorisations: " + e.getMessage());
                e.printStackTrace();
            }*/
        };
    }

}

