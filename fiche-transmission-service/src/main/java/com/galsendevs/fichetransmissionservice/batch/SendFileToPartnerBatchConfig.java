package com.galsendevs.fichetransmissionservice.batch;
import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import com.galsendevs.fichetransmissionservice.enums.Constantes;
import com.galsendevs.fichetransmissionservice.repository.DisbursementRepository;
import com.galsendevs.fichetransmissionservice.repository.TransmissionFileRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.CreditTypeRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.PartnerRepository;
import com.galsendevs.fichetransmissionservice.services.TransmissionFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.*;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcPagingItemReader;
import org.springframework.batch.item.database.Order;
import org.springframework.batch.item.database.support.PostgresPagingQueryProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.*;


@Slf4j
@Configuration
@EnableBatchProcessing
public class SendFileToPartnerBatchConfig {

    @Autowired
    private PartnerRepository partnerRepository;

    @Autowired
    private CreditTypeRepository creditTypeRepository;

    @Autowired
    private DisbursementRepository disbursementRepository;

    @Autowired
    private TransmissionFileRepository transmissionFileRepository;

    @Bean
    public JdbcPagingItemReader<TransmissionFile> itemReader(DataSource dataSource) {

        JdbcPagingItemReader<TransmissionFile> reader = new JdbcPagingItemReader<>();
        reader.setDataSource(dataSource);
        reader.setFetchSize(100);
        reader.setPageSize(100);
        reader.setRowMapper(new TransmissionFileRowMapper(partnerRepository, creditTypeRepository, disbursementRepository));

        PostgresPagingQueryProvider queryProvider = new PostgresPagingQueryProvider();
        queryProvider.setSelectClause("SELECT *");
        queryProvider.setFromClause("FROM transmission_file");
        queryProvider.setWhereClause("WHERE status='COMMITTEE_VALIDATE' AND sent_to_partner is false AND sent_auto is true");

        Map<String, Order> sort = new HashMap<>();
        sort.put("date_creation", Order.ASCENDING);
        queryProvider.setSortKeys(sort);

        reader.setQueryProvider(queryProvider);

        return reader;
    }

    @Bean
    @StepScope
    public ItemProcessor<TransmissionFile, TransmissionFile> itemProcessor(TransmissionFileService transmissionFileService) {
        return transmissionFile -> transmissionFileService.sendTransmissionFile(transmissionFile, true);
    }

    @Bean
    public ItemWriter<TransmissionFile> itemWriter() {
        return chunk -> {
            for (TransmissionFile item : chunk.getItems()) {
                log.info("Processing send file to partner: {}", item.getPartenerReference());
            }
        };
    }

    @Bean
    public Step sendFileTransmissionStep(JobRepository jobRepository,
                                         PlatformTransactionManager transactionManager,
                                         JdbcPagingItemReader<TransmissionFile> itemReader,
                                         ItemProcessor<TransmissionFile, TransmissionFile> itemProcessor,
                                         ItemWriter<TransmissionFile> itemWriter) {
        return new StepBuilder(Constantes.SEND_FILE_TRANSMISSION_STEP, jobRepository)
                .<TransmissionFile, TransmissionFile>chunk(50, transactionManager)
                .reader(itemReader)
                .processor(itemProcessor)
                .writer(itemWriter)
                .faultTolerant()
                .retry(Exception.class)
                .retryLimit(3)
                .skip(Exception.class)
                .skipLimit(10)
                .build();
    }

    @Bean
    public Job sendTransmissionFileJob(JobRepository jobRepository, Step sendFileTransmissionStep) {
        return new JobBuilder(Constantes.SEND_FILE_TRANSMISSION_JOB, jobRepository)
                .start(sendFileTransmissionStep)
                .build();
    }
}