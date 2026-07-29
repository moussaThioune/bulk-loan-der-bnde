package com.galsendevs.fichetransmissionservice.entite.loan;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.galsendevs.fichetransmissionservice.entite.parametrage.CreditType;
import com.galsendevs.fichetransmissionservice.entite.parametrage.Partner;
import com.galsendevs.fichetransmissionservice.entite.parametrage.workflow.WorkflowInstanceEntity;
import com.galsendevs.fichetransmissionservice.enums.DeadlineMode;
import com.galsendevs.fichetransmissionservice.enums.FileStatus;
import com.galsendevs.fichetransmissionservice.enums.TermPriority;
import com.galsendevs.fichetransmissionservice.enums.TermType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "transmission_file")
public class TransmissionFile{

        @Id
        @UuidGenerator
        private String id;

        // Info partenaire
        @ManyToOne
        @JoinColumn(name = "partner_id")
        @NotNull(message = "Partner is required")
        private Partner partner;

        @Column(unique = true, nullable = false)
        private String partenerReference; //à générer

        private String idempotencyKey; //clé d'idempotence ou Reference lot de financement à renseigné
        private boolean sentToPartner = false; // si la fiche de transmission est envoyée au partenaire ou pas
        private LocalDateTime sentDate;
        private boolean sentAuto = false;  // si true envoyer automatiquement au partener par le job
        //Info du client
        @NotBlank(message = "Customer code is required")
        private String customerCode;
        @NotBlank(message = "Customer name is required")
        private String customerName;
        @NotBlank(message = "Account number is required")
        private String accountNumber;
        @NotBlank(message = "Account branch is required")
        private String accountBranch;
        @NotBlank(message = "Account currency is required")
        private String accountCurrency;

        //Si personne morale
        private String leaderCode; // C'est le code représentant
        private String leaderName; // C'est le nom représentant
        private String leaderPosition; // C'est le poste occupé représentant

        private String countryCode;
        private String countryName;

        private String regionCode;
        private String regionName;

        private String departmentCode;
        private String departmentName;

        private String townCode;
        private String townName;

        // Loan info
        @ManyToOne
        @JoinColumn(name = "loan_type_id")
        @NotNull(message = "Loan type is required")
        private CreditType loanType; //code type crédit
        private BigDecimal rateInsurancePremium;
        private String projectTitle;
        private String activityCode;
        private String activityName;
        private String subActivityCode;
        private String subActivityName;
        private String financialProduct;
        private String projectDesignation;
        private String portfolioManagerNumber; //Numéro gestion portefeuille
        private String portfolioManagerName;

        //Loan Term
        private Boolean graceTotal;
        private BigDecimal interestRateYear;
        private Integer deferredInMonths;
        private Integer durationInMonths;
        @Enumerated(EnumType.STRING)
        private DeadlineMode deadlineMode;
        private String sourceOfFunding;
        private String guarantee;
        private String lessorAcronym;
        private String lessorName;
        private Integer quotePart;
        @Enumerated(EnumType.STRING)
        private TermPriority termPriority;
        @Enumerated(EnumType.STRING)
        private TermType termType;

        // Committee information
        private LocalDate committeeDate;
        private String committeeReference;
        private BigDecimal amountAwarded;
        private BigDecimal amountContributed = BigDecimal.ZERO;
        private BigDecimal amountRequested = BigDecimal.ZERO;
        private String conditionsPecedent;

        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        private LocalDateTime dateCreation;
        private String createdByUser;

        @Enumerated(EnumType.STRING)
        private FileStatus status = FileStatus.CREATE;

        @OneToMany(mappedBy = "transmissionFile", cascade = CascadeType.ALL, orphanRemoval = true)
        @JsonManagedReference
        private List<Disbursement> disbursements = new ArrayList<>();

        private LocalDateTime dateValidation;
        private String validatedByUser;

        private LocalDateTime dateValidationCommittee;
        private String commetteValidatedByUser;

        private LocalDateTime dateCancelation;
        private String canceledByUser;

        private LocalDateTime dateReject;
        private String rejectedByUser;

        private String reason; //Motif de rejet, d'annulation ou d'exception lors du traitement


        //Aprés la création du crédit
        private String fileNumber;
        private String orderNumber;
        private String branchCode;
        private String amendmentNumber;

        //Statut Financement
        private Boolean indProvision = null; //apres verification le client a de la provision pour les deposit et reservation de fonds pour les deposits
        private Boolean indCreatedLoan = false; // le dossier de credit est crée
        private Boolean indGetLoanDetail = null; //Récupération des informations du dossier de crédit
        private Boolean indDeposit = null; //Costitution deposit 1 (creation compte et virement)
        private Boolean indWarranty = null; //Costitution deposit 2 (Garantie, creation compte et virement)
        private Boolean indInsurance = null; //Virement assurance
        private Boolean indBankValidation = false; //Validation banque
        private Boolean indClientValidation = false; //Validation client
        private Boolean indFinalValidation = false; //Validation finale
        private Boolean indFundRelease = false; //déblocage des fond
        private Boolean indCancelFundReservation = null; //lever de fonds

        //Reservation de fonds
        private String operationCode;
        private String event;
        private String nature;

        //Deposit info
        private BigDecimal depositAmount = BigDecimal.ZERO;
        private String depositAccount;

        //Deposit info
        private BigDecimal warrantyAmount = BigDecimal.ZERO;
        private String warrantyAccount;

        @ManyToOne
        @JoinColumn(name = "workflow_instance_id")
        private WorkflowInstanceEntity workflowInstance;

        @JoinColumn(name = "error_message")
        @Column(columnDefinition = "TEXT")
        String errorMessage;

    }

