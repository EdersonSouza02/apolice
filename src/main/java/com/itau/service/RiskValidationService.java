package com.itau.service;


import com.itau.domain.entity.Policy;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;


@Service
public class RiskValidationService {

    public boolean validate(Policy request) {
        var classification = request.getClientClassification();
        var category = request.getCategory();
        BigDecimal insuredAmount = request.getInsuredAmount();


        return switch (classification) {
            case REGULAR -> checkRegular(category, insuredAmount);
            case ALTO_RISCO -> checkHighRisk(category, insuredAmount);
            case PREFERENCIAL -> checkPreferential(category, insuredAmount);
            case SEM_INFORMACAO -> checkNoInfo(category, insuredAmount);
        };
    }

    private boolean checkRegular(com.itau.domain.enums.Category category, BigDecimal insuredAmount) {
        return switch (category) {
            case VIDA, RESIDENCIAL -> insuredAmount.compareTo(new BigDecimal("500000.00")) <= 0;
            case AUTO -> insuredAmount.compareTo(new BigDecimal("350000.00")) <= 0;
            default -> insuredAmount.compareTo(new BigDecimal("255000.00")) <= 0;
        };
    }

    private boolean checkHighRisk(com.itau.domain.enums.Category category, BigDecimal insuredAmount) {
        return switch (category) {
            case AUTO -> insuredAmount.compareTo(new BigDecimal("250000.00")) <= 0;
            case RESIDENCIAL -> insuredAmount.compareTo(new BigDecimal("150000.00")) <= 0;
            default -> insuredAmount.compareTo(new BigDecimal("125000.00")) <= 0;
        };
    }

    private boolean checkPreferential(com.itau.domain.enums.Category category, BigDecimal insuredAmount) {
        return switch (category) {
            case VIDA -> insuredAmount.compareTo(new BigDecimal("800000.00")) < 0;
            case AUTO, RESIDENCIAL -> insuredAmount.compareTo(new BigDecimal("450000.00")) < 0;
            default -> insuredAmount.compareTo(new BigDecimal("375000.00")) <= 0;
        };
    }

    private boolean checkNoInfo(com.itau.domain.enums.Category category, BigDecimal insuredAmount) {
        return switch (category) {
            case VIDA, RESIDENCIAL -> insuredAmount.compareTo(new BigDecimal("200000.00")) <= 0;
            case AUTO -> insuredAmount.compareTo(new BigDecimal("75000.00")) <= 0;
            default -> insuredAmount.compareTo(new BigDecimal("55000.00")) <= 0;
        };
    }
}
