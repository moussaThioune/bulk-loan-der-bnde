package com.galsendevs.bulkservice.service.parser;

import com.galsendevs.bulkservice.dto.ParsedImportFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

public interface ImportFileParser {
    boolean supports(String filename);
    ParsedImportFile parse(MultipartFile file, Map<String, String> columnMap, int startRow) throws IOException;
}
