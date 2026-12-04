package com.yubi.bond.api;

import com.yubi.bond.engine.BondPricingEngine;
import com.yubi.bond.persistence.PricingRecord;
import com.yubi.bond.persistence.PricingRecordRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bonds")
public class BondPricingController {
    private final BondPricingEngine engine;
    private final PricingRecordRepository repository;

    public BondPricingController(BondPricingEngine engine, PricingRecordRepository repository) {
        this.engine = engine;
        this.repository = repository;
    }

    @PostMapping("/price")
    public BondPriceResponse price(@Valid @RequestBody BondPriceRequest request) {
        BondPriceResponse result = engine.price(request);
        repository.save(new PricingRecord(request.faceValue(), request.annualCouponRatePercent(),
                request.annualYieldPercent(), result.cleanPrice(), result.dirtyPrice()));
        return result;
    }

    @GetMapping("/history")
    public java.util.List<PricingRecord> history() {
        return repository.findAll();
    }

    @GetMapping("/health")
    public String health() { return "Bond Pricing Engine is running"; }
}
