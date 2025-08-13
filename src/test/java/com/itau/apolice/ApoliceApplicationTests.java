package com.itau.apolice;

import com.itau.domain.entity.Policy;
import com.itau.domain.enums.*;
import com.itau.repository.PolicyRepository;
import com.itau.service.PolicyService;
import com.itau.service.RiskValidationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class ApoliceApplicationTests {


    private final RiskValidationService service = new RiskValidationService();

    @Autowired
    private PolicyService policyService;

    @Autowired
    private PolicyRepository repository;

    private Policy policy(Category category, ClientClassification classification, String insured) {
        Policy p = new Policy(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                category,
                SalesChannel.MOBILE,
                PaymentMethod.CREDIT_CARD,
                new BigDecimal("100.00"),
                new BigDecimal(insured)
        );
        p.setClientClassification(classification);
        return p;
    }

    @Test
    void highRisk_auto_above250k_shouldBeInvalid() {
        var p = policy(Category.AUTO, ClientClassification.ALTO_RISCO, "275000.50");
        assertFalse(service.validate(p));
    }

    @Test
    void regular_auto_above350k_shouldBeInvalid() {
        var p = policy(Category.AUTO, ClientClassification.REGULAR, "350000.01");
        assertFalse(service.validate(p));
    }
    @Test
    void regular_life_500k_or_less_shouldBeValid() {
        var p = policy(Category.VIDA, ClientClassification.REGULAR, "500000.00");
        assertTrue(service.validate(p));
    }

    @Test
    void regular_life_above_500k_shouldBeInvalid() {
        var p = policy(Category.VIDA, ClientClassification.REGULAR, "500000.01");
        assertFalse(service.validate(p));
    }

    @Test
    void regular_other_255k_or_less_shouldBeValid() {
        var p = policy(Category.EMPRESARIAL, ClientClassification.REGULAR, "255000.00");
        assertTrue(service.validate(p));
    }

    @Test
    void regular_other_above_255k_shouldBeInvalid() {
        var p = policy(Category.EMPRESARIAL, ClientClassification.REGULAR, "255000.01");
        assertFalse(service.validate(p));
    }

    @Test
    void highRisk_auto_250k_or_less_shouldBeValid() {
        var p = policy(Category.AUTO, ClientClassification.ALTO_RISCO, "250000.00");
        assertTrue(service.validate(p));
    }

    @Test
    void highRisk_residencial_150k_or_less_shouldBeValid() {
        var p = policy(Category.RESIDENCIAL, ClientClassification.ALTO_RISCO, "150000.00");
        assertTrue(service.validate(p));
    }

    @Test
    void highRisk_residencial_above_150k_shouldBeInvalid() {
        var p = policy(Category.RESIDENCIAL, ClientClassification.ALTO_RISCO, "150000.01");
        assertFalse(service.validate(p));
    }

    @Test
    void highRisk_other_125k_or_less_shouldBeValid() {
        var p = policy(Category.EMPRESARIAL, ClientClassification.ALTO_RISCO, "125000.00");
        assertTrue(service.validate(p));
    }

    @Test
    void highRisk_other_above_125k_shouldBeInvalid() {
        var p = policy(Category.EMPRESARIAL, ClientClassification.ALTO_RISCO, "125000.01");
        assertFalse(service.validate(p));
    }

    @Test
    void preferential_life_strictly_below_800k_shouldBeValid() {
        var p = policy(Category.VIDA, ClientClassification.PREFERENCIAL, "799999.99");
        assertTrue(service.validate(p));
    }

    @Test
    void preferential_life_equal_800k_shouldBeInvalid() {
        var p = policy(Category.VIDA, ClientClassification.PREFERENCIAL, "800000.00");
        assertFalse(service.validate(p)); // regra é "< 800000"
    }

    @Test
    void preferential_auto_strictly_below_450k_shouldBeValid() {
        var p = policy(Category.AUTO, ClientClassification.PREFERENCIAL, "449999.99");
        assertTrue(service.validate(p));
    }

    @Test
    void preferential_auto_equal_450k_shouldBeInvalid() {
        var p = policy(Category.AUTO, ClientClassification.PREFERENCIAL, "450000.00");
        assertFalse(service.validate(p)); // regra é "< 450000"
    }

    @Test
    void preferential_residencial_strictly_below_450k_shouldBeValid() {
        var p = policy(Category.RESIDENCIAL, ClientClassification.PREFERENCIAL, "449999.99");
        assertTrue(service.validate(p));
    }

    @Test
    void preferential_residencial_equal_450k_shouldBeInvalid() {
        var p = policy(Category.RESIDENCIAL, ClientClassification.PREFERENCIAL, "450000.00");
        assertFalse(service.validate(p));
    }

    @Test
    void preferential_other_375k_or_less_shouldBeValid() {
        var p = policy(Category.EMPRESARIAL, ClientClassification.PREFERENCIAL, "375000.00");
        assertTrue(service.validate(p)); // regra é "<= 375000"
    }

    @Test
    void preferential_other_above_375k_shouldBeInvalid() {
        var p = policy(Category.EMPRESARIAL, ClientClassification.PREFERENCIAL, "375000.01");
        assertFalse(service.validate(p));
    }

    @Test
    void noInfo_life_200k_or_less_shouldBeValid() {
        var p = policy(Category.VIDA, ClientClassification.SEM_INFORMACAO, "200000.00");
        assertTrue(service.validate(p));
    }

    @Test
    void noInfo_life_above_200k_shouldBeInvalid() {
        var p = policy(Category.VIDA, ClientClassification.SEM_INFORMACAO, "200000.01");
        assertFalse(service.validate(p));
    }

    @Test
    void noInfo_auto_75k_or_less_shouldBeValid() {
        var p = policy(Category.AUTO, ClientClassification.SEM_INFORMACAO, "75000.00");
        assertTrue(service.validate(p));
    }

    @Test
    void noInfo_auto_above_75k_shouldBeInvalid() {
        var p = policy(Category.AUTO, ClientClassification.SEM_INFORMACAO, "75000.01");
        assertFalse(service.validate(p));
    }

    @Test
    void noInfo_other_55k_or_less_shouldBeValid() {
        var p = policy(Category.EMPRESARIAL, ClientClassification.SEM_INFORMACAO, "55000.00");
        assertTrue(service.validate(p));
    }

    @Test
    void noInfo_other_above_55k_shouldBeInvalid() {
        var p = policy(Category.EMPRESARIAL, ClientClassification.SEM_INFORMACAO, "55000.01");
        assertFalse(service.validate(p));
    }

    @Test
    void cancelPolicy_shouldPersistCanceledStatus() {
        Policy p = new Policy(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                Category.AUTO, SalesChannel.MOBILE, PaymentMethod.CREDIT_CARD,
                new BigDecimal("100.00"), new BigDecimal("50000.00")
        );
        p.changeStatus(RequestStatus.RECEIVED);

        Policy saved = repository.saveAndFlush(p);
        UUID id = saved.getId();


        policyService.cancelPolicy(id);


        Policy reloaded = repository.findById(id).orElseThrow();
        assertThat(reloaded.getStatus()).isEqualTo(RequestStatus.CANCELED);
    }
}

