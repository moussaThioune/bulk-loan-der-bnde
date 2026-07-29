package com.galsendevs.bulkservice.controller;

import com.galsendevs.bulkservice.dto.ImportResult;
import com.galsendevs.bulkservice.service.BulkImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;

@RestController
@RequestMapping("/api/imports")
public class BulkImportController {
    private final BulkImportService bulkImportService;

    public BulkImportController(BulkImportService bulkImportService) {
        this.bulkImportService = bulkImportService;
    }

    @PostMapping(path = "/loan-file", consumes = {"multipart/form-data"})
    @ResponseStatus(HttpStatus.CREATED)
    public ImportResult importLoanFile(@RequestPart("file") MultipartFile file,
                                       @RequestPart(value = "description", required = false) String description,
                                       @RequestPart(value = "modelCode", required = false) String modelCode,
                                       @RequestPart(value = "batchName", required = false) String batchName,
                                       Principal principal) throws IOException {
        String username = principal != null ? principal.getName() : "system";
        return bulkImportService.importFile(file, description, modelCode, batchName, username);
    }
}
