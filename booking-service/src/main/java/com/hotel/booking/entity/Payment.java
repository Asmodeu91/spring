package com.hotel.booking.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Payment entity for tracking booking payments.
 *
 * This entity maintains payment records for bookings including payment status,
 * amount, and transaction details.
 *
 * Args:
 *     id: Unique identifier for the payment
 *     booking: Reference to the associated booking
 *     amount: Payment amount
 *     currency: Currency code (USD, EUR, etc.)
 *     status: Payment status (PENDING, COMPLETED, FAILED, REFUNDED)
 *     paymentMethod: Payment method (CREDIT_CARD, DEBIT_CARD, BANK_TRANSFER, etc.)
 *     transactionId: External transaction ID from payment gateway
 *     reference: Payment reference number
 *     createdAt: Payment creation timestamp
 *     completedAt: Payment completion timestamp
 *     refundedAt: Refund timestamp if applicable
 */
@Entity
@Table(name = "payments", indexes = {
        @Index(name = "idx_payment_booking_id", columnList = "booking_id"),
        @Index(name = "idx_payment_status", columnList = "status"),
        @Index(name = "idx_payment_transaction_id", columnList = "transaction_id", unique = true),
        @Index(name = "idx_payment_created_at", columnList = "created_at")
})
public class Payment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false, foreignKey = @ForeignKey(name = "fk_payment_booking"))
    private Booking booking;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "payment_method", nullable = false, length = 50)
    private String paymentMethod;

    @Column(name = "transaction_id", unique = true, length = 100)
    private String transactionId;

    @Column(name = "reference", unique = true, length = 100)
    private String reference;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;

    @Column(name = "refund_amount")
    private Double refundAmount;

    @Column(name = "refund_reason", length = 500)
    private String refundReason;

    public Payment() {}

    public Payment(Booking booking, Double amount, String currency, String paymentMethod) {
        this.booking = booking;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.status = "PENDING";
    }

    @PrePersist
    protected void onCreate() {
        super.setCreatedAt(LocalDateTime.now());
        super.setUpdatedAt(LocalDateTime.now());
        if (status == null) {
            status = "PENDING";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        super.setUpdatedAt(LocalDateTime.now());
    }

    /**
     * Checks if payment is completed.
     *
     * Returns:
     *     boolean: true if status is COMPLETED
     */
    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }

    /**
     * Checks if payment can be refunded.
     *
     * Returns:
     *     boolean: true if payment is completed and not already refunded
     */
    public boolean isRefundable() {
        return isCompleted() && refundedAt == null;
    }

    // Getters and Setters
    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public LocalDateTime getRefundedAt() {
        return refundedAt;
    }

    public void setRefundedAt(LocalDateTime refundedAt) {
        this.refundedAt = refundedAt;
    }

    public Double getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(Double refundAmount) {
        this.refundAmount = refundAmount;
    }

    public String getRefundReason() {
        return refundReason;
    }

    public void setRefundReason(String refundReason) {
        this.refundReason = refundReason;
    }
}