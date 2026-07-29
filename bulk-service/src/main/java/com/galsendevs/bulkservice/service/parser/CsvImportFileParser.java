package com.galsendevs.bulkservice.service.parser;

import com.galsendevs.bulkservice.dto.ParsedImportFile;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
public class CsvImportFileParser implements ImportFileParser {
    @Override
    public boolean supports(String filename) {
        return filename != null && filename.toLowerCase(Locale.ROOT).endsWith(".csv");
    }

    @Override
    public ParsedImportFile parse(MultipartFile file, Map<String, String> columnMap, int startRow) throws IOException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            List<String[]> all = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                all.add(line.split(",", -1));
            }
            for (int rowIndex = startRow; rowIndex < all.size(); rowIndex++) {
                String[] row = all.get(rowIndex);
                Map<String, Object> values = new LinkedHashMap<>();
                int colIdx = 0;
                for (Map.Entry<String, String> e : columnMap.entrySet()) {
                    Object value = colIdx < row.length ? row[colIdx] : null;
                    values.put(e.getValue(), value);
                    colIdx++;
                }
                if (values.values().stream().allMatch(v -> v == null || v.toString().isBlank())) {
                    continue;
                }
                rows.add(values);
            }
        }
        return ParsedImportFile.builder().sheetName("csv").rows(rows).build();
    }
}
