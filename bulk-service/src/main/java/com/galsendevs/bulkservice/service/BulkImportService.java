package com.galsendevs.bulkservice.service;

import com.galsendevs.bulkservice.dto.ImportResult;
import com.galsendevs.bulkservice.dto.ImportRowResult;
import com.galsendevs.bulkservice.dto.ParsedImportFile;
import com.galsendevs.bulkservice.entities.params.UploadedFileEntity;
import com.galsendevs.bulkservice.enums.BatchIndicator;
import com.galsendevs.bulkservice.enums.UploadedFileStatus;
import com.galsendevs.bulkservice.repository.UploadedFileRepository;
import com.galsendevs.bulkservice.service.batch.BatchLaunchResult;
import com.galsendevs.bulkservice.service.batch.BatchLauncherFacade;
import com.galsendevs.bulkservice.service.parser.ImportFileParser;
import com.galsendevs.bulkservice.service.storage.FileStorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class BulkImportService {
    private final List<ImportFileParser> parsers;
    private final FileStorageService fileStorageService;
    private final UploadedFileRepository uploadedFileRepository;
    private final FichierParamProvider fichierParamProvider;
    private final ImportRowValidator importRowValidator;
    private final BatchLauncherFacade batchLauncherFacade;

    public BulkImportService(List<ImportFileParser> parsers, FileStorageService fileStorageService, UploadedFileRepository uploadedFileRepository, FichierParamProvider fichierParamProvider, ImportRowValidator importRowValidator, BatchLauncherFacade batchLauncherFacade) {
        this.parsers = parsers;
        this.fileStorageService = fileStorageService;
        this.uploadedFileRepository = uploadedFileRepository;
        this.fichierParamProvider = fichierParamProvider;
        this.importRowValidator = importRowValidator;
        this.batchLauncherFacade = batchLauncherFacade;
    }

    @Transactional
    public ImportResult importFile(MultipartFile file, String description, String modelCode, String batchName, String username) throws IOException {
        ImportFileParser parser = parsers.stream()
                .filter(p -> p.supports(file.getOriginalFilename()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Format de fichier non supporté"));

        String storedPath = fileStorageService.store(file);

        UploadedFileEntity uploadedFile = new UploadedFileEntity();
        uploadedFile.setName(file.getOriginalFilename());
        uploadedFile.setDescription(description);
        uploadedFile.setLink(storedPath);
        uploadedFile.setStatus(UploadedFileStatus.EN_COURS);
        uploadedFile.setIndBatch(BatchIndicator.NOT);
        uploadedFile.setUserCreate(username);
        uploadedFile.setDateCreated(Instant.now());
        uploadedFile = uploadedFileRepository.save(uploadedFile);

        Map<String, String> columnMap = fichierParamProvider.getColumnMap(modelCode);
        ParsedImportFile parsed = parser.parse(file, columnMap, fichierParamProvider.getStartRow(modelCode));

        ImportResult result = new ImportResult();
        result.setUploadedFileId(uploadedFile.getId());
        result.setStoredPath(storedPath);

        int rowNumber = fichierParamProvider.getStartRow(modelCode) + 1;
        for (Map<String, Object> row : parsed.getRows()) {
            var errors = importRowValidator.validate(row);
            if (errors.isEmpty()) {
                result.addRow(ImportRowResult.builder()
                        .rowNumber(rowNumber)
                        .success(true)
                        .message("Ligne valide")
                        .values(row)
                        .build());
            } else {
                result.addRow(ImportRowResult.builder()
                        .rowNumber(rowNumber)
                        .success(false)
                        .message(String.join("; ", errors))
                        .values(row)
                        .build());
            }
            rowNumber++;
        }

        uploadedFile.setStatus(result.getErrorCount() > 0 ? UploadedFileStatus.A_VERIFIER : UploadedFileStatus.VALIDE);
        uploadedFile.setUserValidate(username);
        uploadedFile.setDateValidated(Instant.now());

        if (batchName != null && !batchName.isBlank() && result.getErrorCount() == 0) {
            BatchLaunchResult launchResult = batchLauncherFacade.launch(batchName, Map.of(
                    "uploadedFileId", uploadedFile.getId(),
                    "username", username,
                    "filePath", storedPath
            ));
            result.setBatchExecutionId(launchResult.getJobExecutionId());
            uploadedFile.setIndBatch(launchResult.isSuccess() ? BatchIndicator.EXECUTING : BatchIndicator.FAILED);
            uploadedFile.setJobExecutionId(launchResult.getJobExecutionId() == null ? 0L : launchResult.getJobExecutionId());
        }

        uploadedFileRepository.save(uploadedFile);
        return result;
    }
}
