package com.galsendevs.fichetransmissionservice.job;

import com.galsendevs.fichetransmissionservice.enums.Constantes;
import com.galsendevs.fichetransmissionservice.enums.ParamGen;
import com.galsendevs.fichetransmissionservice.services.parametrage.ParametreGeneralService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class SendFileTransmissionJobScheduler {

    private final JobLauncher jobLauncher;
    private final Job sendTransmissionFileJob;
    private final JobExplorer jobExplorer;

    private final ParametreGeneralService parametreGeneralService;

    @Scheduled(cron = "0 0 */2 * * *")
    public void runJob() {

        try {
            //Vérifier si l'envoi des fiche de transmission est activé
            Boolean isActif = parametreGeneralService.getValue(ParamGen.ENVOI_DES_FICHES_TRANSMISSION.getCode(), true, Boolean.class);
            if(!isActif) {
                log.warn("L'envoi des fiche transmission au partenaire n'est pas activé");
                return;
            }

            // Vérifie si le job tourne déjà
            if (!jobExplorer.findRunningJobExecutions(Constantes.SEND_FILE_TRANSMISSION_JOB).isEmpty()) {
                log.warn("Concurence batch évité: le batch d'envoi de fichier de transmission au partenaire est déjà en cours d'exécution");
                return;
            }

            JobParameters params = new JobParametersBuilder()
                    .addLocalDateTime("executionTime", LocalDateTime.now())
                    .toJobParameters();

            JobExecution execution = jobLauncher.run(sendTransmissionFileJob, params);

            log.info("Batch d'envoi de fichier de transmission lancé : {}", execution.getStatus());

        } catch (Exception e) {
            log.error("Erreur lancement batch", e);
        }
    }
}