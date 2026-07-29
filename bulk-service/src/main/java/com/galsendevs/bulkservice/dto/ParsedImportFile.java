package com.galsendevs.bulkservice.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
@Builder
public class ParsedImportFile {
    private String sheetName;
    private List<Map<String, Object>> rows;
}
