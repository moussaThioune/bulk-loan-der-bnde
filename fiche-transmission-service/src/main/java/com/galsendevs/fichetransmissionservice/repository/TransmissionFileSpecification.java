package com.galsendevs.fichetransmissionservice.repository;

import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import com.galsendevs.fichetransmissionservice.enums.FileStatus;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransmissionFileSpecification {

    // 🔍 Recherche globale
    public static Specification<TransmissionFile> globalSearch(String query) {
        return (root, cq, cb) -> {
            if (query == null || query.isEmpty()) return null;

            String like = "%" + query.toLowerCase() + "%";

            return cb.or(
                    cb.like(cb.lower(root.get("customerCode")), like),
                    cb.like(cb.lower(root.get("customerName")), like),
                    cb.like(cb.lower(root.get("projectTitle")), like),
                    cb.like(cb.lower(root.get("portfolioManagerName")), like),
                    cb.like(cb.lower(root.get("partenerReference")), like),
                    cb.like(cb.lower(root.get("fileNumber")), like)
            );
        };
    }

    public static Specification<TransmissionFile> hasCustomerCode(String customerCode) {
        return (root, cq, cb) ->
                customerCode == null ? null : cb.equal(root.get("customerCode"), customerCode);
    }

    public static Specification<TransmissionFile> hasCustomerName(String customerName) {
        return (root, cq, cb) ->
                customerName == null ? null :
                        cb.like(cb.lower(root.get("customerName")),
                                "%" + customerName.toLowerCase() + "%");
    }

    public static Specification<TransmissionFile> hasStatus(FileStatus status) {
        return (root, cq, cb) ->
                status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<TransmissionFile> amountBetween(BigDecimal min, BigDecimal max) {
        return (root, cq, cb) -> {
            if (min == null && max == null) return null;

            if (min != null && max != null)
                return cb.between(root.get("amountRequested"), min, max);

            if (min != null)
                return cb.greaterThanOrEqualTo(root.get("amountRequested"), min);

            return cb.lessThanOrEqualTo(root.get("amountRequested"), max);
        };
    }

    public static Specification<TransmissionFile> committeeDateBetween(LocalDate start, LocalDate end) {
        return (root, cq, cb) -> {
            if (start == null && end == null) return null;

            if (start != null && end != null)
                return cb.between(root.get("committeeDate"), start, end);

            if (start != null)
                return cb.greaterThanOrEqualTo(root.get("committeeDate"), start);

            return cb.lessThanOrEqualTo(root.get("committeeDate"), end);
        };
    }

    // 🔗 Jointure Partner
    public static Specification<TransmissionFile> hasPartnerCode(String partnerCode) {
        return (root, cq, cb) -> {
            if (partnerCode == null) return null;
            return cb.equal(root.join("partner").get("code"), partnerCode);
        };
    }

    // 🔗 Jointure LoanType
    public static Specification<TransmissionFile> hasLoanType(String loanTypeCode) {
        return (root, cq, cb) -> {
            if (loanTypeCode == null) return null;
            return cb.equal(root.join("loanType").get("code"), loanTypeCode);
        };
    }
}
