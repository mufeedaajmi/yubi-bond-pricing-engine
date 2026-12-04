# Yubi Engineering Campus Challenge — Bond Pricing Engine

**Selected statement:** Problem 1 — High-Precision Bond Pricing Engine  
**Implementation status:** Starter implementation for learning and extension.

## What it does
A Spring Boot REST API that generates future coupon cash flows and calculates dirty price, accrued interest and clean price for a fixed-rate bond. It supports coupon frequencies that divide 12 and three named day-count options.

## Important modelling scope
This is a deliberately scoped educational implementation, not a production trading or accounting system. It currently assumes:
- Fixed-rate bullet bonds; no amortization, calls, puts, floating coupons or holidays.
- Coupon dates are generated backwards from maturity by a fixed month interval.
- Non-negative nominal annual yields only.
- Prices are calculated in the currency units supplied in `faceValue`.
- `ACT_ACT` uses actual elapsed days divided by actual days in the coupon period; `ACT_365` uses actual elapsed days × coupon frequency / 365; `THIRTY_360` uses 30/360 elapsed days × coupon frequency / 360.
- Fractional-period discounting uses Java `StrictMath.pow` (double precision), while cash-flow arithmetic uses `BigDecimal`. Therefore this should not be described as arbitrary-precision end-to-end.
- Pricing requests are stored in MySQL in a `pricing_history` table through Spring Data JPA. `GET /api/v1/bonds/history` returns stored pricing records.

These limitations must be stated in the live defense. Extend conventions against authoritative market specifications before claiming full market-standard support.

## Requirements
- JDK 17
- Maven 3.9+
- Docker Desktop (optional, for container run)

## Run locally
Start MySQL:
```bash
docker compose up -d mysql
```
Run the application:
```bash
mvn spring-boot:run
```
Health check:
```bash
curl http://localhost:8080/api/v1/bonds/health
```

## One-command container execution
```bash
docker compose up --build
```
This starts MySQL and the API. API listens on `http://localhost:8080`.

## Example request
```bash
curl -X POST http://localhost:8080/api/v1/bonds/price \
  -H "Content-Type: application/json" \
  -d '{
    "faceValue": 1000,
    "annualCouponRatePercent": 8,
    "annualYieldPercent": 8,
    "issueDate": "2025-01-01",
    "settlementDate": "2025-01-01",
    "maturityDate": "2030-01-01",
    "paymentsPerYear": 2,
    "dayCountConvention": "ACT_ACT"
  }'
```
Expected clean price for this on-coupon-date par example: approximately 1000.00.

## Test
```bash
mvn test
```

## Repository layout
- `src/main/java/.../api`: request/response DTOs and REST controller
- `src/main/java/.../engine`: bond cash-flow and pricing calculation
- `src/main/java/.../model`: supported convention enum
- `src/test`: invariant and edge-case tests

## Before submission
1. Run `mvn clean test`.
2. Run `docker compose up --build` and test the endpoint.
3. Add persistence, yield-to-maturity solver, market-data input, benchmark harness and broader convention tests if time permits.
4. Replace all placeholders in `SUBMISSION.md` with measured facts.
5. Commit the final state and record `git rev-parse HEAD`. Do not push after the deadline.
