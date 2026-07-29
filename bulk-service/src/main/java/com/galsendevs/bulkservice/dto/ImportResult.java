package com.galsendevs.bulkservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ImportResult {
    private Long uploadedFileId;
    private String storedPath;
    private int totalRows;
    private int successCount;
    private int errorCount;
    private Long batchExecutionId;
    private final List<ImportRowResult> rows = new ArrayList<>();

    public void addRow(ImportRowResult row) {
        rows.add(row);
        totalRows++;
        if (row.isSuccess()) {
            successCount++;
        } else {
            errorCount++;
        }
    }
}
