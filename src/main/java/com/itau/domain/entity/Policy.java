package com.itau.domain.entity;

import com.itau.domain.enums.*;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Entity
public class Policy {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(name = "sales_channel", nullable = false)
    private SalesChannel salesChannel;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Column(name = "total_monthly_premium_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalMonthlyPremiumAmount;

    @Column(name = "insured_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal insuredAmount;


    @ElementCollection
    @CollectionTable(name = "policy_coverages", joinColumns = @JoinColumn(name = "policy_request_id"))
    @MapKeyColumn(name = "coverage_name")
    @Column(name = "coverage_amount", precision = 19, scale = 2)
    private Map<String, BigDecimal> coverages = new HashMap<>();


    @ElementCollection
    @CollectionTable(name = "policy_assistances", joinColumns = @JoinColumn(name = "policy_request_id"))
    @Column(name = "assistance_name")
    private List<String> assistances = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "client_classification")
    private ClientClassification clientClassification;


    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "policy_request_id")
    @OrderBy("timestamp ASC")
    private List<StatusHistory> history = new ArrayList<>();

    @Column(name = "payment_confirmed")
    private boolean paymentConfirmed;

    @Column(name = "subscription_authorized")
    private boolean subscriptionAuthorized;

    protected Policy() {}

    public Policy(UUID id, UUID customerId, UUID productId, Category category,
                         SalesChannel salesChannel, PaymentMethod paymentMethod,
                         BigDecimal totalMonthlyPremiumAmount, BigDecimal insuredAmount) {
        this.id = id;
        this.customerId = customerId;
        this.productId = productId;
        this.category = category;
        this.salesChannel = salesChannel;
        this.paymentMethod = paymentMethod;
        this.status = RequestStatus.RECEIVED;
        this.createdAt = Instant.now();
        this.totalMonthlyPremiumAmount = totalMonthlyPremiumAmount;
        this.insuredAmount = insuredAmount;
        addHistoryEntry(RequestStatus.RECEIVED);
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public void setCustomerId(UUID customerId) {
        this.customerId = customerId;
    }

    public UUID getProductId() {
        return productId;
    }

    public void setProductId(UUID productId) {
        this.productId = productId;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public SalesChannel getSalesChannel() {
        return salesChannel;
    }

    public void setSalesChannel(SalesChannel salesChannel) {
        this.salesChannel = salesChannel;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(Instant finishedAt) {
        this.finishedAt = finishedAt;
    }

    public BigDecimal getInsuredAmount() {
        return insuredAmount;
    }

    public void setInsuredAmount(BigDecimal insuredAmount) {
        this.insuredAmount = insuredAmount;
    }

    public BigDecimal getTotalMonthlyPremiumAmount() {
        return totalMonthlyPremiumAmount;
    }

    public void setTotalMonthlyPremiumAmount(BigDecimal totalMonthlyPremiumAmount) {
        this.totalMonthlyPremiumAmount = totalMonthlyPremiumAmount;
    }

    public Map<String, BigDecimal> getCoverages() {
        return coverages;
    }

    public void setCoverages(Map<String, BigDecimal> coverages) {
        this.coverages = coverages;
    }

    public List<String> getAssistances() {
        return assistances;
    }

    public void setAssistances(List<String> assistances) {
        this.assistances = assistances;
    }

    public ClientClassification getClientClassification() {
        return clientClassification;
    }

    public void setClientClassification(ClientClassification clientClassification) {
        this.clientClassification = clientClassification;
    }

    public List<StatusHistory> getHistory() {
        return history;
    }

    public void setHistory(List<StatusHistory> history) {
        this.history = history;
    }

    public void setPaymentConfirmed(boolean paymentConfirmed) {
        this.paymentConfirmed = paymentConfirmed;
    }

    public void setSubscriptionAuthorized(boolean subscriptionAuthorized) {
        this.subscriptionAuthorized = subscriptionAuthorized;
    }

    public boolean isPaymentConfirmed() {
        return paymentConfirmed;
    }

    public boolean isSubscriptionAuthorized() {
        return subscriptionAuthorized;
    }

    public boolean canTransitionTo(RequestStatus newStatus) {
        return switch (this.status) {
            case RECEIVED -> newStatus == RequestStatus.VALIDATED
                    || newStatus == RequestStatus.CANCELED
                    || newStatus == RequestStatus.REJECT;
            case VALIDATED -> newStatus == RequestStatus.PENDING
                    || newStatus == RequestStatus.REJECT
                    || newStatus == RequestStatus.CANCELED;
            case PENDING -> newStatus == RequestStatus.APPROVED
                    || newStatus == RequestStatus.REJECT
                    || newStatus == RequestStatus.CANCELED
                    || newStatus == RequestStatus.PENDING;
            default -> false;
        };
    }

    public boolean changeStatus(RequestStatus newStatus) {
        if (!canTransitionTo(newStatus)) {
            return false;
        }
        this.status = newStatus;
        addHistoryEntry(newStatus);

        if (newStatus == RequestStatus.APPROVED
                || newStatus == RequestStatus.REJECT
                || newStatus == RequestStatus.CANCELED) {
            this.finishedAt = Instant.now();
        }
        return true;
    }

    private void addHistoryEntry(RequestStatus status) {
        this.history.add(new StatusHistory(status, Instant.now()));
    }
}