package com.itau.controller;

import com.itau.dto.CreatePolicyRequest;
import com.itau.dto.PolicyResponse;
import com.itau.factory.PolicyFactory;
import com.itau.service.PolicyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/policy")
public class PolicyController {

    private final PolicyService service;
    private final PolicyFactory policyFactory;

    public PolicyController(PolicyService service, PolicyFactory policyFactory) {
        this.service = service;
        this.policyFactory = policyFactory;
    }

    @PostMapping
    public ResponseEntity<PolicyResponse> create(@Validated @RequestBody CreatePolicyRequest request) {

        log.info("Solicitação de criação de Apólice recebida: {}", request);
        var response = service.createPolicy(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PolicyResponse> findById(@PathVariable UUID id) {

        log.info("Buscando Apólice por ID: {}" , id );

        return service.findById(id)
                .map(policyFactory::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<PolicyResponse>> findByCustomerId(@PathVariable UUID customerId) {

        log.info("Buscando Apólice por id do cliente: {}" , customerId );

        var response =  service.findByCustomerId(customerId);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable UUID id) {

        log.info("Cancelando Apólice com id: {}" , id );

         service.cancelPolicy(id);
         return ResponseEntity.noContent().build();
    }

}