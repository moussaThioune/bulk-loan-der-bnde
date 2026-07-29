package sn.sentrust.adminserver.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sn.sentrust.adminserver.entities.Privillege;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Getter
@Setter
public class PrivillegeDTO {
    private String id;
    private String code;
    private String name;
    private Integer ordre;
    private Integer niveau;
    private String uri;
    private String icon;
    private Boolean menu;
    private List<PrivillegeDTO> children;

    public PrivillegeDTO() {
    }

    public PrivillegeDTO(String id, String code, String name) {
        this.id = id;
        this.code = code;
        this.name = name;
    }

    public static PrivillegeDTO fromEntity(Privillege entity) {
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
            List<PrivillegeDTO> childDTOs = entity.getChildren()
                    .stream()
                    .map(PrivillegeDTO::fromEntity)
                    .collect(Collectors.toList());
            dto.setChildren(childDTOs);
        }

        return dto;
    }

}



