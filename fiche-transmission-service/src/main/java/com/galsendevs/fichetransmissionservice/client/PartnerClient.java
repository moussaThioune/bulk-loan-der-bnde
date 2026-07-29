package com.galsendevs.fichetransmissionservice.client;
import com.galsendevs.fichetransmissionservice.dto.partner.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.cloud.openfeign.FeignClient;


@FeignClient(name = "partner-client", url = "${partner.url}")
public interface PartnerClient {
    @PostMapping("/rapport-amortizations")
    ResponseEntity<Void> createAmortization(@RequestBody @Valid AmortizationScheduleDto amortizationDto);

    @PostMapping("/rapport-recovery")
    ResponseEntity<Void> createRemboursement(@RequestBody @Valid RemboussementDTO remboursementDTO);

    @PostMapping("/rapport-ordre-de-mise-a-disposition")
    ResponseEntity<Void> createRapportMAD(@RequestBody @Valid RapportMADDTO rapportMADDTO);

    @PostMapping("/receved-rapport-ordre-de-virement")
    ResponseEntity<Void> createDisbursement(@RequestBody @Valid DisbursementPartenerDto disbursementDto);

    @PostMapping("/transmission-file")
    ResponseEntity<Void> createTransmissionFile(@RequestBody @Valid TransmissionFeignClientFileDto transmissionFileDto);





}
