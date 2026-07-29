package sn.sentrust.adminserver.controller;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import sn.sentrust.adminserver.dto.*;
import sn.sentrust.adminserver.entities.Privillege;
import sn.sentrust.adminserver.entities.RoleAgent;
import sn.sentrust.adminserver.repository.PrivillegeRepository;
import sn.sentrust.adminserver.repository.RoleAgentRepository;
import sn.sentrust.adminserver.service.Adminservice;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AdminController {
    private final RoleAgentRepository roleAgentRepository;
    private final PrivillegeRepository privillegeRepository;
    private final Adminservice adminservice ;


    @Deprecated
    @GetMapping("/privileges-by-role/{roleCode}")
    public ResponseEntity<List<Privillege>> getPrivillegeByRoleCode(@PathVariable String roleCode) {
        List<Privillege> privileges = adminservice.getPrivilegesByRoleCode(roleCode);
        return ResponseEntity.ok(privileges);
    }


    @PutMapping("/update-privillege/{id}")
    public ResponseEntity<Map<String, Object>> updatePrivillege(@PathVariable String id, @RequestBody Privillege privillege) {
        Privillege updated = adminservice.updatePrivillege(id, privillege);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Privilège mis à jour avec succès");
        response.put("privillege", updated);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/get-all-privilleges")
    public ResponseEntity<Map<String, Object>> getAllPrivilleges() {
        Map<String, Object> response = new HashMap<>();
        RestTemplate restTemplate = new RestTemplate();

        try {

            List<Privillege> privilleges = adminservice.getAllPrivilleges();

            response.put("message", "Liste des privilèges récupérée avec succès");
            response.put("privilleges", privilleges.size());
            response.put("data", privilleges);

            try {
                AuditLogRequestDTO auditRequest = new AuditLogRequestDTO(
                        "GET_ALL_PRIVILLEGES",
                        "Privillege",
                        privilleges.get(privilleges.size() - 1).getId(),
                        null,
                        privilleges,
                        "Récupération de tous les privilèges"
                );


                HttpHeaders auditHeaders = new HttpHeaders();
                auditHeaders.setContentType(MediaType.APPLICATION_JSON);

                HttpEntity<AuditLogRequestDTO> auditEntity = new HttpEntity<>(auditRequest, auditHeaders);
                restTemplate.postForEntity("http://gateway-service:8383/api/audit/create", auditEntity, String.class);

            } catch (Exception auditEx) {
                auditEx.printStackTrace();
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("message", "Erreur lors de la récupération des privilèges : " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }


    @GetMapping("/get-privillege-by-parent/{parentId}")
    public ResponseEntity<List<Privillege>> getPrivillegesByParentId(@PathVariable String parentId) {
        List<Privillege> children = adminservice.findByParentPrivillegeId(parentId);
        return ResponseEntity.ok(children);
    }


    @DeleteMapping("/delete-privillege/{id}")
    public ResponseEntity<Map<String, String>> deletePrivilege(@PathVariable String id) {
        adminservice.deletePrivilege(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Privilège supprimé avec succès");
        response.put("id", id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/get-privileges-by-role")
    public ResponseEntity<Map<String, Object>> getPrivilegesByRoleCode(@RequestParam String roleCode) {
        List<Privillege> privileges = adminservice.getPrivilegesByRoleCode(roleCode);
        List<PrivillegeDTO> dtos = privileges.stream()
                .map(PrivillegeDTO::fromEntity)
                .collect(Collectors.toList());

        Map<String, Object> fullResponse = new HashMap<>();
        fullResponse.put("message", "liste des privileges obtenue avec sucess");
        fullResponse.put("privileges", dtos);

        return ResponseEntity.ok(fullResponse);
    }


    @PostMapping("/create-or-update-autorisation")
    public ResponseEntity<Map<String, String>> createOrUpdateAutorisation(@RequestBody AutorisationRequestDTO request) {
        adminservice.createOrReplaceAutorisations(request.getRoleCode(), request.getPrivilleges());

        Map<String, String> response = new HashMap<>();
        response.put("message", "Autorisations mises à jour avec succès");
        response.put("status", "OK");

        return ResponseEntity.ok(response);
    }


    @PostMapping(value = "/create-agent-role", produces = "application/json", consumes = "application/json")
    public ResponseEntity<Map<String, Object>> createRole(@RequestBody RoleAgent roleAgent) {
        RoleAgent savedRole = roleAgentRepository.save(roleAgent);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Rôle créé avec succès");
        response.put("role", savedRole);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Transactional
    @PostMapping(value = "/create-privillege", produces = "application/json", consumes = "application/json")
    public ResponseEntity<Map<String, Object>> createPrivillege(@RequestBody Privillege privillege) {

        if (privillege.getParentPrivillege() != null && privillege.getParentPrivillege().getId() != null) {
            Optional<Privillege> parentOpt = privillegeRepository.findById(privillege.getParentPrivillege().getId());
            if (parentOpt.isPresent()) {
                privillege.setParentPrivillege(parentOpt.get());
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                        "message", "Parent privilège non trouvé avec l'ID fourni"
                ));
            }
        }

        Privillege savedPrivillege = privillegeRepository.save(privillege);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Privilège créé avec succès");
        response.put("privillege", savedPrivillege);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @PostMapping("/create-privilleges")
    public ResponseEntity<Map<String, Object>> createPrivilleges(@RequestBody Privillege privillege) {
        Privillege saved = privillegeRepository.save(privillege);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Privilège créé avec succès");
        response.put("privillege", saved);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping("/get-agent-role/{id}")
    public ResponseEntity<Map<String, Object>> getRole(@PathVariable String id) {
        return adminservice.getRole(id)
                .map(role -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("message", "Rôle trouvé avec succès");
                    response.put("role", role);
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> error = new HashMap<>();
                    error.put("error", "Rôle non trouvé pour l'id : " + id);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
                });
    }



    @DeleteMapping("/role/{id}")
    public ResponseEntity<Map<String, Object>> deleteRole(@PathVariable String id) {
        roleAgentRepository.deleteById(id);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Rôle supprimé avec succès");
        response.put("roleId", id);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/get-all-agents-roles")
    public ResponseEntity<Map<String, Object>> getAllRolesAgents() {
        List<RoleAgent> roles = adminservice.getAllRolesAgents();

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Liste des rôles récupérée avec succès");
        response.put("total", roles.size());
        response.put("roles", roles);

        return ResponseEntity.ok(response);
    }

    
    @PutMapping("/agentRoleId/{id}")
    public ResponseEntity<Map<String, Object>> updateRole(@PathVariable("id") String roleId,
                                                          @RequestBody RoleAgent roleAgent) {
        RoleAgent updated = adminservice.updateRole(roleId, roleAgent);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Rôle mis à jour avec succès");
        response.put("role", updated);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/get-parents-childs")
    public ResponseEntity<List<PrivillegeDTO>> getAllWithChildren(@RequestParam(required = false) String roleCode) {
        return ResponseEntity.ok(adminservice.getAllWithChildren(roleCode));
    }


}
