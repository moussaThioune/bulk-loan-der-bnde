package com.galsendevs.fichetransmissionservice.controller;
import com.galsendevs.fichetransmissionservice.client.SibClient;
import com.galsendevs.fichetransmissionservice.dto.CreateFinalValidationStepRequestDTO;
import com.galsendevs.fichetransmissionservice.dto.CreateIntermediateValidationStepRequestDTO;
import com.galsendevs.fichetransmissionservice.dto.CustomerDetailDTO1;
import com.galsendevs.fichetransmissionservice.dto.GetAmortizableLoanDetailRequestDTO;
import com.galsendevs.fichetransmissionservice.dto.partner.*;
import com.galsendevs.fichetransmissionservice.services.PartnerFeignService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.Map;


@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/partner")
public class PartnerController {
    private final PartnerFeignService partnerService;
    private final SibClient sibClient;

    @PostMapping("/amortizations")
    public ResponseEntity<Void> createAmortization(@RequestBody @Valid AmortizationScheduleDto amortizationDto) {
        partnerService.createAmortization(amortizationDto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/remboursements")
    public ResponseEntity<Void> createRemboursement(@RequestBody @Valid RemboussementDTO remboursementDTO) {
        partnerService.createRemboursement(remboursementDTO);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/rapports-mad")
    public ResponseEntity<Void> createRapportMAD(@RequestBody @Valid RapportMADDTO rapportMADDTO) {
        partnerService.createRapportMAD(rapportMADDTO);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/disbursements")
    public ResponseEntity<Void> createDisbursement(@RequestBody @Valid DisbursementPartenerDto disbursementDto) {
        partnerService.createDisbursement(disbursementDto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/transmission-file")
    public ResponseEntity<Void> createTransmissionFile(@RequestBody @Valid TransmissionFeignClientFileDto transmissionFileDto) {
        partnerService.createTransmissionFile(transmissionFileDto);
        return ResponseEntity.ok().build();
    }


    @PostMapping("/loan-detail")
    public ResponseEntity<?> getLoanDetail(
            @RequestBody GetAmortizableLoanDetailRequestDTO dto) {

        return ResponseEntity.ok(partnerService.getLoanDetail(dto));
    }


    @PostMapping("/loan-final-validation")
    public ResponseEntity<?> createFinalValidationStep(
            @Valid @RequestBody CreateFinalValidationStepRequestDTO dto) {
        try {
            log.info("Validation finale prêt : branchCode={}, fileNumber={}",
                    dto.getBranchCode(), dto.getFileNumber());
            return ResponseEntity.ok(partnerService.createFinalValidationStep(dto));

        } catch (RuntimeException e) {
            log.error("Erreur métier validation finale : {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "error", e.getMessage(),
                            "timestamp", OffsetDateTime.now().toString()
                    ));
        } catch (Exception e) {
            log.error("Erreur technique validation finale", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur technique : " + e.getMessage()));
        }
    }


    @PostMapping("/loan-intermediate-validation")
    public ResponseEntity<?> createIntermediateValidationStep(
            @Valid @RequestBody CreateIntermediateValidationStepRequestDTO dto) {
        try {
            log.info("Validation intermédiaire prêt : branchCode={}, fileNumber={}, validationType={}",
                    dto.getBranchCode(), dto.getFileNumber(), dto.getValidationType());

            return ResponseEntity.ok(
                    sibClient.createIntermediateValidationStep(dto)
            );

        } catch (RuntimeException e) {
            log.error("Erreur métier validation intermédiaire : {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "error", e.getMessage(),
                            "timestamp", OffsetDateTime.now().toString()
                    ));

        } catch (Exception e) {
            log.error("Erreur technique validation intermédiaire", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur technique : " + e.getMessage()));
        }
    }





}
