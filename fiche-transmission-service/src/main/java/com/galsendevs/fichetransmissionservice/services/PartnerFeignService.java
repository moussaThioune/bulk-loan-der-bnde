package com.galsendevs.fichetransmissionservice.services;
import com.galsendevs.fichetransmissionservice.client.PartnerClient;
import com.galsendevs.fichetransmissionservice.client.SibClient;
import com.galsendevs.fichetransmissionservice.dto.*;
import com.galsendevs.fichetransmissionservice.dto.partner.*;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PartnerFeignService {

    private final PartnerClient partnerFeignClient;
    private final SibClient sibClient;

    public void createAmortization(AmortizationScheduleDto amortizationDto) {
        ResponseEntity<Void> response = partnerFeignClient.createAmortization(amortizationDto);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Échec de la création de l'amortissement: " + response.getStatusCode());
        }
    }

    public void createRemboursement(RemboussementDTO remboursementDTO) {
        ResponseEntity<Void> response = partnerFeignClient.createRemboursement(remboursementDTO);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Échec de la création du remboursement: " + response.getStatusCode());
        }
    }

    public void createRapportMAD(RapportMADDTO rapportMADDTO) {
        ResponseEntity<Void> response = partnerFeignClient.createRapportMAD(rapportMADDTO);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Échec de la création du rapport MAD: " + response.getStatusCode());
        }
    }


    public void createDisbursement(DisbursementPartenerDto disbursementDto) {
        ResponseEntity<Void> response = partnerFeignClient.createDisbursement(disbursementDto);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Échec de la création du décaissement: " + response.getStatusCode());
        }
    }


    public void createTransmissionFile(TransmissionFeignClientFileDto transmissionFileDto) {
        ResponseEntity<Void> response = partnerFeignClient.createTransmissionFile(transmissionFileDto);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Échec de la création du fichier de transmission: " + response.getStatusCode());
        }
    }


    public Object getLoanDetail(GetAmortizableLoanDetailRequestDTO dto) {
        return sibClient.getAmortizableLoanDetail(dto).getBody();
    }


    public CreateFinalValidationStepResultDTO createFinalValidationStep(
            CreateFinalValidationStepRequestDTO dto) {
        try {
            log.info("Appel sib-service validation finale : branchCode={}, fileNumber={}",
                    dto.getBranchCode(), dto.getFileNumber());

            ResponseEntity<CreateFinalValidationStepResultDTO> response =
                    sibClient.createFinalValidationStep(dto);

            return extractBody(response, dto.getBranchCode());

        } catch (FeignException.BadGateway | FeignException.ServiceUnavailable e) {
            log.error("Erreur Feign (infra) validation finale branchCode={}: {}",
                    dto.getBranchCode(), e.getMessage());
            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    e.getMessage(),
                    "502"
            );

        } catch (FeignException e) {
            log.error("Erreur Feign (runtime) validation finale branchCode={}: status={}, body={}",
                    dto.getBranchCode(), e.status(), e.contentUTF8());
            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    e.contentUTF8(),
                    "502"
            );

        } catch (Exception e) {
            log.error("Erreur critique validation finale branchCode={}: {}",
                    dto.getBranchCode(), e.getMessage());
            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    e.getMessage(),
                    "503"
            );
        }
    }

    private <T> T extractBody(ResponseEntity<T> response, String ref) {
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            log.info("✅ Succès pour ref={}", ref);
            return response.getBody();
        }
        throw new ApiException(
                HttpStatus.BAD_GATEWAY,
                "Réponse inattendue : status=" + response.getStatusCode(),
                "502"
        );
    }



    public CreateIntermediateValidationStepResultDTO createIntermediateValidationStep(
            CreateIntermediateValidationStepRequestDTO dto) {
        try {
            log.info("Appel sib-service validation intermédiaire : branchCode={}, fileNumber={}, validationType={}",
                    dto.getBranchCode(), dto.getFileNumber(), dto.getValidationType());

            ResponseEntity<CreateIntermediateValidationStepResultDTO> response =
                    sibClient.createIntermediateValidationStep(dto);

            return extractBody(response, dto.getBranchCode());

        } catch (FeignException.BadGateway | FeignException.ServiceUnavailable e) {
            log.error("Erreur Feign (infra) validation intermédiaire branchCode={}: {}",
                    dto.getBranchCode(), e.getMessage());
            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "sib-service unavailable",
                    "502"
            );

        } catch (FeignException e) {
            log.error("Erreur Feign (runtime) validation intermédiaire branchCode={}: status={}, body={}",
                    dto.getBranchCode(), e.status(), e.contentUTF8());
            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    e.contentUTF8(),
                    "502"
            );

        } catch (Exception e) {
            log.error("Erreur critique validation intermédiaire branchCode={}: {}",
                    dto.getBranchCode(), e.getMessage());
            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    e.getMessage(),
                    "503"
            );
        }
    }

    public List<AgenceDTO> getAgenciesList(){
        ResponseEntity<List<AgenceDTO>> response = sibClient.getAgenciesList();
        return response.getBody();
    }

}
