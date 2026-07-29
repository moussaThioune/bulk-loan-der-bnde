package sn.sentrust.adminserver.service;
import com.nimbusds.jose.shaded.gson.JsonArray;
import com.nimbusds.jose.shaded.gson.JsonElement;
import com.nimbusds.jose.shaded.gson.JsonObject;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sn.sentrust.adminserver.dto.PrivillegeDTO;
import sn.sentrust.adminserver.entities.Autorisation;
import sn.sentrust.adminserver.entities.Privillege;
import sn.sentrust.adminserver.entities.RoleAgent;
import sn.sentrust.adminserver.repository.AutorisationRepository;
import sn.sentrust.adminserver.repository.PrivillegeRepository;
import sn.sentrust.adminserver.repository.RoleAgentRepository;
import java.util.*;
import java.util.stream.Collectors;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

@Slf4j
@Service
@RequiredArgsConstructor
public class Adminservice {

    private final PrivillegeRepository privillegeRepository;
    private final AutorisationRepository autorisationRepository;
    private final RoleAgentRepository roleAgentRepository;

    private static final int MAX_DEPTH = 5;

    public List<Privillege> getPrivilegesByRoleCode(String roleCode) {
        List<Autorisation> autorisations = autorisationRepository.findByRoleCode(roleCode);

        return autorisations.stream()
                .map(Autorisation::getPrivillege)
                .distinct()
                .collect(Collectors.toList());
    }


    public Privillege updatePrivillege(String id, Privillege updatedPrivillege) {
        Privillege existing = privillegeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Privilège introuvable avec l'id: " + id));

        existing.setCode(updatedPrivillege.getCode());
        existing.setName(updatedPrivillege.getName());
        existing.setOrdre(updatedPrivillege.getOrdre());
        existing.setNiveau(updatedPrivillege.getNiveau());
        existing.setUri(updatedPrivillege.getUri());
        existing.setIcon(updatedPrivillege.getIcon());
        existing.setMenu(updatedPrivillege.getMenu());

        if (updatedPrivillege.getParentPrivillege() != null &&
                updatedPrivillege.getParentPrivillege().getId() != null) {
            Privillege parent = privillegeRepository.findById(updatedPrivillege.getParentPrivillege().getId())
                    .orElseThrow(() -> new RuntimeException("Parent Privilège introuvable avec l'id: " + updatedPrivillege.getParentPrivillege().getId()));
            existing.setParentPrivillege(parent);
        } else {
            existing.setParentPrivillege(null);
        }

        return privillegeRepository.save(existing);
    }




    public void deletePrivilege(String id) {
        Privillege privilege = privillegeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Privilège introuvable avec l'id: " + id));

        List<Privillege> children = privillegeRepository.findByParentPrivillege(privilege);
        for (Privillege child : children) {
            child.setParentPrivillege(null);
        }
        privillegeRepository.saveAll(children);

        privillegeRepository.delete(privilege);
    }

    public List<Privillege> getAllPrivilleges() {
        return privillegeRepository.findAll();
    }

    public List<Privillege> findByParentPrivillegeId(String parentId) {
        return privillegeRepository.findPrivillegeByParentPrivillegeId(parentId);
    }
    @Transactional
    public void createOrReplaceAutorisations(String roleCode, List<String> privillegeIds) {

        RoleAgent roleAgent = roleAgentRepository.findByRoleCode(roleCode)
                .orElseThrow(() -> new RuntimeException("Role non trouvé dans RoleAgent : " + roleCode));
        log.info("RoleAgent : " + roleAgent);
        List<Autorisation> existingAutorisations = autorisationRepository.findByRoleCode(roleCode);

        if (existingAutorisations.isEmpty()) {
            List<Autorisation> newAutorisations = new ArrayList<>();

            for (String privId : privillegeIds) {
                Optional<Privillege> optionalPriv = privillegeRepository.findById(privId);
                if (optionalPriv.isPresent()) {
                    Autorisation auth = new Autorisation();
                    auth.setRoleCode(roleCode);
                    auth.setPrivillege(optionalPriv.get());
                    newAutorisations.add(auth);
                } else {
                    System.out.println("Privilège non trouvé : " + privId);
                }
            }

            autorisationRepository.saveAll(newAutorisations);
            return;
        }

        int sizeExisting = existingAutorisations.size();
        int sizeNew = privillegeIds.size();

        int i = 0;
        for (; i < Math.min(sizeExisting, sizeNew); i++) {
            String privId = privillegeIds.get(i);
            Optional<Privillege> optionalPriv = privillegeRepository.findById(privId);
            if (optionalPriv.isPresent()) {
                existingAutorisations.get(i).setPrivillege(optionalPriv.get());
            } else {
                System.out.println("Privilège non trouvé : " + privId);
            }
        }

        for (; i < sizeNew; i++) {
            String privId = privillegeIds.get(i);
            Optional<Privillege> optionalPriv = privillegeRepository.findById(privId);
            if (optionalPriv.isPresent()) {
                Autorisation newAuth = new Autorisation();
                newAuth.setRoleCode(roleCode);
                newAuth.setPrivillege(optionalPriv.get());
                existingAutorisations.add(newAuth);
            } else {
                System.out.println("Privilège non trouvé : " + privId);
            }
        }

        autorisationRepository.saveAll(existingAutorisations);
    }


    public Optional<RoleAgent> getRole(String roleId) {
        return roleAgentRepository.findById(roleId);
    }

    public List<RoleAgent> getAllRolesAgents() {
        return roleAgentRepository.getAllRolesAgents();
    }


    public RoleAgent updateRole(String roleId, RoleAgent updatedRole) {
        Optional<RoleAgent> existingRoleOpt = roleAgentRepository.findById(roleId);

        if (existingRoleOpt.isPresent()) {
            RoleAgent existingRole = existingRoleOpt.get();
            existingRole.setRoleCode(updatedRole.getRoleCode());
            existingRole.setRoleLibele(updatedRole.getRoleLibele());
            return roleAgentRepository.save(existingRole);
        } else {
            throw new RuntimeException("Role avec ID " + roleId + " non trouvé.");
        }
    }


    public List<PrivillegeDTO> getAllWithChildren(String roleCode) {
        List<Privillege> privileges;

        if (roleCode != null && !roleCode.isEmpty()) {
            privileges = autorisationRepository.findByRoleCode(roleCode)
                    .stream()
                    .map(Autorisation::getPrivillege)
                    .distinct()
                    .collect(Collectors.toList());
        } else {
            privileges = privillegeRepository.findAll();
        }

        return privileges.stream()
                .map(p -> mapToDTO(p, 1))
                .collect(Collectors.toList());
    }

    private PrivillegeDTO mapToDTO(Privillege entity, int level) {
        if (level > 8) return null;

        PrivillegeDTO dto = new PrivillegeDTO();
        dto.setId(entity.getId());
        dto.setCode(entity.getCode());
        dto.setName(entity.getName());
        dto.setOrdre(entity.getOrdre());
        dto.setNiveau(entity.getNiveau());
        dto.setUri(entity.getUri());
        dto.setIcon(entity.getIcon());
        dto.setMenu(entity.getMenu());

        if (entity.getChildren() != null && !entity.getChildren().isEmpty()) {
            for (Privillege child : entity.getChildren()) {
                PrivillegeDTO childDTO = mapToDTO(child, level + 1);
                if (childDTO != null) {
                    dto.getChildren().add(childDTO);
                }
            }
        }

        return dto;
    }



    private String getSafeString(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : null;
    }


    public void importPrivilegesFromJson(JsonArray privilegesJson, Privillege parent) {
        importPrivilegesFromJson(privilegesJson, parent, 0);
    }

    public void importPrivilegesFromJson(JsonArray privilegesJson, Privillege parent, int depth) {
        if (depth >= MAX_DEPTH) {
            return;
        }

        for (JsonElement element : privilegesJson) {
            try {
                JsonObject json = element.getAsJsonObject();

                String code = json.has("code") ? json.get("code").getAsString() : json.get("id").getAsString();

                Optional<Privillege> existing = privillegeRepository.findByCode(code);
                if (existing.isPresent()) {
                    continue;
                }
                Privillege privilege = new Privillege();
                privilege.setCode(code);
                privilege.setName(getSafeString(json, "title"));
                privilege.setUri(getSafeString(json, "link"));
                privilege.setIcon(getSafeString(json, "icon"));
                privilege.setOrdre(0);
                privilege.setNiveau(parent == null ? 0 : parent.getNiveau() + 1);
                privilege.setMenu(json.has("children"));
                privilege.setParentPrivillege(parent);

                Privillege saved = privillegeRepository.save(privilege);

                if (json.has("children") && json.get("children").isJsonArray()) {
                    JsonArray children = json.getAsJsonArray("children");
                    importPrivilegesFromJson(children, saved, depth + 1);
                }
            } catch (Exception e) {
                System.err.println("Error processing privilege: " + e.getMessage());
            }
        }
    }


    public void checkUserByCustomerCode(String customerCode, String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "");
            SignedJWT jwt = SignedJWT.parse(token);
            JWTClaimsSet claims = jwt.getJWTClaimsSet();

            String tokenCustomerCode = claims.getStringClaim("preferred_username");

            if (!customerCode.equals(tokenCustomerCode)) {
                throw new RuntimeException("Access non autorisé");
            }

        } catch (Exception e) {
            throw new RuntimeException("Token invalide : " + e.getMessage());
        }
    }

}
