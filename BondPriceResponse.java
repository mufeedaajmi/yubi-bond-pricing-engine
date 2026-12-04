package com.yubi.bond.api;

import java.math.BigDecimal;
import java.util.List;

public record BondPriceResponse(
    BigDecimal dirtyPrice,
    BigDecimal accruedInterest,
    BigDecimal cleanPrice,
    List<CashFlowView> cashFlows,
    String pricingNote
) {
    public record CashFlowView(String paymentDate, BigDecimal amount, BigDecimal discountFactor,
                               BigDecimal presentValue, BigDecimal discountPeriod) {}
}
