package com.yubi.bond.persistence;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "pricing_history")
public class PricingRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private BigDecimal faceValue;
    private BigDecimal couponRatePercent;
    private BigDecimal yieldPercent;
    private BigDecimal cleanPrice;
    private BigDecimal dirtyPrice;
    private Instant createdAt;

    protected PricingRecord() {}

    public PricingRecord(BigDecimal faceValue, BigDecimal couponRatePercent, BigDecimal yieldPercent,
                         BigDecimal cleanPrice, BigDecimal dirtyPrice) {
        this.faceValue = faceValue;
        this.couponRatePercent = couponRatePercent;
        this.yieldPercent = yieldPercent;
        this.cleanPrice = cleanPrice;
        this.dirtyPrice = dirtyPrice;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public BigDecimal getFaceValue() { return faceValue; }
    public BigDecimal getCouponRatePercent() { return couponRatePercent; }
    public BigDecimal getYieldPercent() { return yieldPercent; }
    public BigDecimal getCleanPrice() { return cleanPrice; }
    public BigDecimal getDirtyPrice() { return dirtyPrice; }
    public Instant getCreatedAt() { return createdAt; }
}
