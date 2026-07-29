package com.galsendevs.bulkservice.service.parser;

import com.galsendevs.bulkservice.dto.ParsedImportFile;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Component
public class ExcelImportFileParser implements ImportFileParser {
    @Override
    public boolean supports(String filename) {
        if (filename == null) return false;
        String f = filename.toLowerCase(Locale.ROOT);
        return f.endsWith(".xlsx") || f.endsWith(".xls");
    }

    @Override
    public ParsedImportFile parse(MultipartFile file, Map<String, String> columnMap, int startRow) throws IOException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
            if (sheet == null) {
                return ParsedImportFile.builder().sheetName(null).rows(List.of()).build();
            }
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            for (int rowIndex = startRow; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) continue;
                Map<String, Object> values = new LinkedHashMap<>();
                int colIdx = 0;
                for (Map.Entry<String, String> e : columnMap.entrySet()) {
                    Cell cell = row.getCell(colIdx);
                    values.put(e.getValue(), readCell(cell, evaluator));
                    colIdx++;
                }
                if (values.values().stream().allMatch(Objects::isNull)) {
                    continue;
                }
                rows.add(values);
            }
            return ParsedImportFile.builder().sheetName(sheet.getSheetName()).rows(rows).build();
        }
    }

    private Object readCell(Cell cell, FormulaEvaluator evaluator) {
        if (cell == null) return null;
        CellType cellType = cell.getCellType() == CellType.FORMULA ? evaluator.evaluateFormulaCell(cell) : cell.getCellType();
        return switch (cellType) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> DateUtil.isCellDateFormatted(cell) ? cell.getLocalDateTimeCellValue() : cell.getNumericCellValue();
            case BOOLEAN -> cell.getBooleanCellValue();
            case BLANK -> null;
            default -> cell.toString();
        };
    }
}
