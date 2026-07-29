package sn.sentrust.adminserver.service;
import org.springframework.stereotype.Service;
import sn.sentrust.adminserver.dto.MenuDto;
import sn.sentrust.adminserver.entities.Privillege;
import sn.sentrust.adminserver.repository.PrivillegeRepository;

import java.util.*;

@Service
public class PrivillegeService {

    private final PrivillegeRepository privillegeRepository;

    public PrivillegeService(PrivillegeRepository privillegeRepository) {
        this.privillegeRepository = privillegeRepository;
    }



    public List<Privillege> getPrivilegesByParent(String parentId) {
        return privillegeRepository.findByParentPrivillegeId(parentId);
    }

    public List<Privillege> getMenuPrivileges() {
        return privillegeRepository.findByMenuTrue();
    }

    class UnauthorizedException extends RuntimeException {
        public UnauthorizedException(String message) {
            super(message);
        }
    }

    class AccessDeniedException extends RuntimeException {
        public AccessDeniedException(String message) {
            super(message);
        }
    }

    public List<MenuDto> buildMenuTree(List<Privillege> privileges) {

        // Trier
        privileges.sort(Comparator.comparingInt(Privillege::getOrdre));

        // Map ID -> DTO
        Map<String, MenuDto> dtoMap = new HashMap<>();

        for (Privillege privilege : privileges) {

            MenuDto dto = MenuDto.builder()
                    .id(privilege.getId())
                    .code(privilege.getCode())
                    .name(privilege.getName())
                    .ordre(privilege.getOrdre())
                    .niveau(privilege.getNiveau())
                    .uri(privilege.getUri())
                    .menu(privilege.getMenu())
                    .build();

            dtoMap.put(privilege.getId(), dto);
        }

        // Racines
        List<MenuDto> roots = new ArrayList<>();

        // Construction arbre
        for (Privillege privilege : privileges) {

            MenuDto currentDto = dtoMap.get(privilege.getId());

            if (privilege.getParentPrivillege() == null) {
                roots.add(currentDto);
            } else {

                String parentId = privilege.getParentPrivillege().getId();

                MenuDto parentDto = dtoMap.get(parentId);

                if (parentDto != null) {
                    parentDto.getChildren().add(currentDto);
                }
            }
        }

        return roots;
    }
}
