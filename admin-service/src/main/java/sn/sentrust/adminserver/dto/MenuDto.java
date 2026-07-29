package sn.sentrust.adminserver.dto;

import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
public class MenuDto {

    private String id;
    private String code;
    private String name;
    private Integer ordre;
    private Integer niveau;
    private String uri;
    private Boolean menu;

    @Builder.Default
    private List<MenuDto> children = new ArrayList<>();
}
