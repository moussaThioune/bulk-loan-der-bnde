package com.galsendevs.fichetransmissionservice.repository;

import com.galsendevs.fichetransmissionservice.entite.loan.PaymentOrder;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PaymentOrderSpecification {

    public static Specification<PaymentOrder> globalSearch(String query) {
        return (root, cq, cb) -> {
            if (query == null || query.isEmpty()) return null;

            String like = "%" + query.toLowerCase() + "%";

            return cb.or(
                    cb.like(cb.lower(root.get("numero")), like),
                    cb.like(cb.lower(root.get("accountNumber")), like),
                    cb.like(cb.lower(root.get("partnerCode")), like),
                    cb.like(cb.lower(root.get("url")), like)
            );
        };
    }

    public static Specification<PaymentOrder> hasNumero(String numero) {
        return (root, cq, cb) ->
                numero == null ? null : cb.equal(root.get("numero"), numero);
    }

    public static Specification<PaymentOrder> hasAccountNumber(String accountNumber) {
        return (root, cq, cb) ->
                accountNumber == null ? null : cb.equal(root.get("accountNumber"), accountNumber);
    }

    public static Specification<PaymentOrder> hasPartnerCode(String partnerCode) {
        return (root, cq, cb) ->
                partnerCode == null ? null : cb.equal(root.get("partnerCode"), partnerCode);
    }

    public static Specification<PaymentOrder> amountBetween(BigDecimal min, BigDecimal max) {
        return (root, cq, cb) -> {
            if (min == null && max == null) return null;
            if (min != null && max != null)
                return cb.between(root.get("amount"), min, max);
            if (min != null)
                return cb.greaterThanOrEqualTo(root.get("amount"), min);
            return cb.lessThanOrEqualTo(root.get("amount"), max);
        };
    }

    public static Specification<PaymentOrder> dateBetween(LocalDate start, LocalDate end) {
        return (root, cq, cb) -> {
            if (start == null && end == null) return null;
            if (start != null && end != null)
                return cb.between(root.get("date"), start, end);
            if (start != null)
                return cb.greaterThanOrEqualTo(root.get("date"), start);
            return cb.lessThanOrEqualTo(root.get("date"), end);
        };
    }
}
