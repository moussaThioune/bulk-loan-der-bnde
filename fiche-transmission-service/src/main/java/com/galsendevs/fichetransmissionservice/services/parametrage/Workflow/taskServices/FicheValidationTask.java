package com.galsendevs.fichetransmissionservice.services.parametrage.Workflow.taskServices;

import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.TransmissionFileRepository;
import com.galsendevs.fichetransmissionservice.services.TransversesService;
import com.galsendevs.fichetransmissionservice.services.parametrage.Workflow.ServiceTaskHandler;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Map;


@Component
public class FicheValidationTask implements ServiceTaskHandler {

    private final TransmissionFileRepository transmissionFileRepository;
    private final TransversesService transversesService;

    public FicheValidationTask(TransmissionFileRepository transmissionFileRepository, TransversesService transversesService) {
        this.transmissionFileRepository = transmissionFileRepository;
        this.transversesService = transversesService;
    }

    @Override
    public String serviceId() {
        return "validate_fiche";
    }

    @Override
    public void execute(String operation, Map<String, Object> vars, Map<String, Object> input) {
        //if (!"validate".equals(operation)) return;

        // exemple : valide si submissionId présent
        boolean isValid = vars.get("idFiche") != null && !vars.get("idFiche").toString().isBlank();

        // IMPORTANT: tes expressions utilisent ${isValid}
        vars.put("isValid", isValid);
        if (!isValid) {throw new ApiException(HttpStatus.BAD_REQUEST, "IdFiche is invalid or null");}

        transmissionFileRepository.findById(vars.get("idFiche").toString())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Transmission file with id "+vars.get("idFiche")+" not found"));

        transversesService.validateTransmissionFile(vars.get("idFiche").toString());

    }
}