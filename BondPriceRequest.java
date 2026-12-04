package com.yubi.bond.api;

import com.yubi.bond.model.DayCountConvention;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record BondPriceRequest(
    @NotNull @DecimalMin("0.01") BigDecimal faceValue,
    @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal annualCouponRatePercent,
    @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal annualYieldPercent,
    @NotNull LocalDate issueDate,
    @NotNull LocalDate settlementDate,
    @NotNull LocalDate maturityDate,
    @NotNull @Min(1) @Max(12) Integer paymentsPerYear,
    @NotNull DayCountConvention dayCountConvention
) {}
