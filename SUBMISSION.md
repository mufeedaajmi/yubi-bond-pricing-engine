# Problem 1 — High-Precision Bond Pricing Engine

**Candidate Name:** SHAIK MUFEEDA AJMI  
**Institution & Roll Identifier:** VIT-AP University | [ADD COLLEGE ROLL NUMBER]  
**GitHub Repository Link:** [ADD PUBLIC REPOSITORY URL]  
**Target Commit Hash:** [ADD EXACT COMMIT SHA BEFORE DEADLINE]

## 1. Problem Definition
The objective is to calculate the present value of a fixed-rate bond's future coupon and principal cash flows using a supplied nominal annual yield, coupon frequency and day-count convention. The API returns dirty price, accrued interest and clean price.

## 2. Solution Approach with Use Case
A user submits bond terms as JSON to `POST /api/v1/bonds/price`. The service validates dates and frequency, generates coupon dates backwards from maturity, calculates coupon cash flows, discounts each flow and returns a price breakdown. The first version focuses on transparent fixed-rate bullet bonds rather than claiming support for every market instrument.

## 3. User Interface Design
The current deliverable exposes a REST API and can be exercised using curl or Postman. Pricing summaries are persisted to MySQL and can be viewed through `GET /api/v1/bonds/history`. A browser UI is a future extension and is not claimed as implemented.

## 4. System Architecture & Technical Approach
The application uses Java 17 and Spring Boot. The controller handles HTTP input, DTO validation constrains request fields, `BondPricingEngine` owns schedule generation and valuation, and Spring Data JPA persists pricing summaries to MySQL. Cash-flow values use `BigDecimal` with a 20-digit `MathContext`; fractional discount factors use `StrictMath.pow` and are therefore double precision. The periodic yield is annual yield divided by coupon frequency. Present value is the sum of each future cash flow discounted by its fractional coupon-period exponent. Clean price equals dirty price less accrued interest.

## 5. Invariants, Concurrency & Edge Conditions
Tests cover the inverse relationship between yield and price, par pricing when coupon equals yield on a coupon date, final cash flow at maturity, and rejection of settlement on/after maturity. Request validation rejects invalid numeric ranges and unsupported frequencies. The calculation is stateless per request. Additional tests are required for leap years, end-of-month schedules, negative yields, holidays, unusual stubs and market-specific 30/360 variants before production use.

## 6. Empirical Benchmarks & Performance Metrics
**Not yet measured.** Run tests and benchmark on the actual submission machine; record CPU, memory, JDK version, OS, warm-up count, iteration count and latency percentiles here. Do not insert estimated or fabricated performance values.

## 7. Trade-Off Analysis & Scalability Limits
The initial implementation favors a small, explainable calculation path over a generalized instrument framework. It is suitable as a learning prototype, not a high-throughput production engine. At 10× traffic, benchmark first; then consider request batching, bounded worker pools, caching immutable bond terms, database connection pooling and horizontal API replicas. Persisted market-data snapshots and deterministic versioning would be required for auditability.

## 8. AI Assistance Audit Log
AI assistance was used to help scaffold project structure, draft implementation and documentation. The candidate must record the exact AI tool/model and dates used. Review every generated change manually. Record at least one real issue found during review, the failing test or reproduction, diagnosis and correction before submission; do not invent an AI bug story.
