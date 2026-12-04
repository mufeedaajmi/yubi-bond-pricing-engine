package com.yubi.bond.engine;

import com.yubi.bond.api.*;
import com.yubi.bond.model.DayCountConvention;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class BondPricingEngineTest {
    private final BondPricingEngine engine = new BondPricingEngine();

    private BondPriceRequest request(String ytm) {
        return new BondPriceRequest(new BigDecimal("1000"), new BigDecimal("8"),
                new BigDecimal(ytm), LocalDate.parse("2025-01-01"),
                LocalDate.parse("2025-01-01"), LocalDate.parse("2030-01-01"),
                2, DayCountConvention.ACT_ACT);
    }

    @Test void priceFallsWhenYieldRises() {
        var lowYield = engine.price(request("6"));
        var highYield = engine.price(request("10"));
        assertTrue(lowYield.cleanPrice().compareTo(highYield.cleanPrice()) > 0);
    }

    @Test void parWhenCouponEqualsYieldOnCouponDate() {
        var result = engine.price(request("8"));
        assertEquals(0, new BigDecimal("1000.00000000").compareTo(result.cleanPrice()));
    }

    @Test void cashFlowsEndAtMaturity() {
        var result = engine.price(request("8"));
        assertEquals("2030-01-01", result.cashFlows().get(result.cashFlows().size()-1).paymentDate());
        assertEquals(10, result.cashFlows().size());
    }

    @Test void rejectsSettlementOnMaturity() {
        var bad = new BondPriceRequest(new BigDecimal("1000"), new BigDecimal("8"),
                new BigDecimal("8"), LocalDate.parse("2025-01-01"),
                LocalDate.parse("2030-01-01"), LocalDate.parse("2030-01-01"),
                2, DayCountConvention.ACT_ACT);
        assertThrows(IllegalArgumentException.class, () -> engine.price(bad));
    }
}
