package com.yubi.bond.engine;

import com.yubi.bond.api.BondPriceRequest;
import com.yubi.bond.api.BondPriceResponse;
import com.yubi.bond.model.DayCountConvention;
import org.springframework.stereotype.Component;

import java.math.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Component
public class BondPricingEngine {
    private static final MathContext MC = new MathContext(20, RoundingMode.HALF_EVEN);
    private static final int OUTPUT_SCALE = 8;

    public BondPriceResponse price(BondPriceRequest r) {
        validateDates(r);
        int frequency = r.paymentsPerYear();
        if (12 % frequency != 0) throw new IllegalArgumentException("paymentsPerYear must divide 12 (1, 2, 3, 4, 6 or 12).");

        int months = 12 / frequency;
        List<LocalDate> schedule = couponDates(r.maturityDate(), months, r.settlementDate());
        if (schedule.isEmpty()) throw new IllegalArgumentException("No future coupon dates found.");

        LocalDate nextCoupon = schedule.get(0);
        LocalDate previousCoupon = nextCoupon.minusMonths(months);
        BigDecimal coupon = r.faceValue().multiply(r.annualCouponRatePercent(), MC)
                .divide(BigDecimal.valueOf(100L * frequency), MC);
        BigDecimal periodicYield = r.annualYieldPercent()
                .divide(BigDecimal.valueOf(100L * frequency), MC);

        if (periodicYield.compareTo(BigDecimal.ZERO) <= 0 && r.annualYieldPercent().signum() < 0)
            throw new IllegalArgumentException("Negative yields are not supported by this version.");

        BigDecimal firstPeriodFraction = discountFraction(previousCoupon, r.settlementDate(),
                nextCoupon, frequency, r.dayCountConvention());

        BigDecimal accruedFraction = accruedFraction(previousCoupon, r.settlementDate(),
                nextCoupon, frequency, r.dayCountConvention());
        BigDecimal accrued = coupon.multiply(accruedFraction, MC);

        List<BondPriceResponse.CashFlowView> views = new ArrayList<>();
        BigDecimal dirty = BigDecimal.ZERO;
        for (int i = 0; i < schedule.size(); i++) {
            LocalDate paymentDate = schedule.get(i);
            BigDecimal amount = coupon;
            if (paymentDate.equals(r.maturityDate())) amount = amount.add(r.faceValue(), MC);
            BigDecimal exponent = firstPeriodFraction.add(BigDecimal.valueOf(i), MC);
            double base = BigDecimal.ONE.add(periodicYield, MC).doubleValue();
            double dfDouble = StrictMath.pow(base, -exponent.doubleValue());
            BigDecimal df = BigDecimal.valueOf(dfDouble);
            BigDecimal pv = amount.multiply(df, MC);
            dirty = dirty.add(pv, MC);
            views.add(new BondPriceResponse.CashFlowView(paymentDate.toString(),
                    amount.setScale(OUTPUT_SCALE, RoundingMode.HALF_EVEN),
                    df.setScale(OUTPUT_SCALE, RoundingMode.HALF_EVEN),
                    pv.setScale(OUTPUT_SCALE, RoundingMode.HALF_EVEN),
                    exponent.setScale(OUTPUT_SCALE, RoundingMode.HALF_EVEN)));
        }
        BigDecimal clean = dirty.subtract(accrued, MC);
        return new BondPriceResponse(
                dirty.setScale(OUTPUT_SCALE, RoundingMode.HALF_EVEN),
                accrued.setScale(OUTPUT_SCALE, RoundingMode.HALF_EVEN),
                clean.setScale(OUTPUT_SCALE, RoundingMode.HALF_EVEN),
                List.copyOf(views),
                "Deterministic fixed-rate model. Prices are per bond in the same currency as faceValue; fractional discounting uses StrictMath.pow."
        );
    }

    private void validateDates(BondPriceRequest r) {
        if (r.issueDate().isAfter(r.settlementDate()))
            throw new IllegalArgumentException("issueDate must be on or before settlementDate.");
        if (!r.settlementDate().isBefore(r.maturityDate()))
            throw new IllegalArgumentException("settlementDate must be before maturityDate.");
        if (r.annualYieldPercent().signum() < 0)
            throw new IllegalArgumentException("annualYieldPercent cannot be negative in this version.");
    }

    private List<LocalDate> couponDates(LocalDate maturity, int months, LocalDate settlement) {
        List<LocalDate> reverse = new ArrayList<>();
        LocalDate d = maturity;
        while (d.isAfter(settlement)) {
            reverse.add(d);
            d = d.minusMonths(months);
        }
        Collections.reverse(reverse);
        return reverse;
    }

    private BigDecimal discountFraction(LocalDate previous, LocalDate settlement,
                                        LocalDate next, int frequency, DayCountConvention convention) {
        long actualDays = ChronoUnit.DAYS.between(previous, settlement);
        return switch (convention) {
            case ACT_ACT -> BigDecimal.valueOf(actualDays)
                    .divide(BigDecimal.valueOf(ChronoUnit.DAYS.between(previous, next)), MC);
            case ACT_365 -> BigDecimal.valueOf(actualDays * (long) frequency)
                    .divide(BigDecimal.valueOf(365), MC);
            case THIRTY_360 -> BigDecimal.valueOf(thirty360Days(previous, settlement) * (long) frequency)
                    .divide(BigDecimal.valueOf(360), MC);
        };
    }

    private BigDecimal accruedFraction(LocalDate previous, LocalDate settlement,
                                       LocalDate next, int frequency, DayCountConvention convention) {
        return discountFraction(previous, settlement, next, frequency, convention);
    }

    private long thirty360Days(LocalDate start, LocalDate end) {
        int d1 = Math.min(start.getDayOfMonth(), 30);
        int d2 = end.getDayOfMonth();
        if (d1 == 30) d2 = Math.min(d2, 30);
        return (long) (end.getYear() - start.getYear()) * 360
                + (long) (end.getMonthValue() - start.getMonthValue()) * 30 + d2 - d1;
    }
}
