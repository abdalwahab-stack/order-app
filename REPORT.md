# Automated Testing Pipeline Report

> Complete the bracketed fields after running the tests and CI on your own machine/repository. Do not guess the timings.

## 1. Defects found and fixes

- **Quantity validation:** the original service rejected negative quantities but accidentally accepted zero. The unit test `zeroQuantityIsRejectedWithoutCallingGateway` exposed this. The validation now rejects quantities less than or equal to zero.
- **Discount boundary:** the original service applied the 10% discount at a subtotal of exactly 100. The boundary tests exposed this. The condition now applies the discount only when the subtotal is greater than 100, as specified in README.md.

## 2. Fastest and slowest feedback

- Fastest level: Unit tests (baseline `1m 54s` on `82c5371`, post-fix `1m 35s` on `5e0e555`)
- Slowest level: UI tests (full pipeline baseline `1m 54s` on `82c5371`)
- Fastest time: `1m 4s` (Run #2 failure on `4638be9` — fast fail-fast feedback)
- Slowest time: `1m 54s` (Run #1 initial full green pipeline on `82c5371`)

## 3. Why UI tests run last

- UI tests run last because they require the full application stack and browser setup to be ready, making them slower than unit and API tests. Running faster checks earlier catches defects sooner (such as the `POST /api/orders` status mismatch in run #2 at `1m 4s`, compared to `1m 54s` on `82c5371` and `1m 35s` on `5e0e555`).

## 4. Changes needed for CI

- Backend build and test execution via Maven/JUnit for `OrderController.java` and API checks, alongside Playwright browser/environment setup for UI verification. No extra `ci.yml` modifications were required during the `82c5371` -> `4638be9` -> `5e0e555` cycle.

## 5. Flaky or unexpected test

- No flaky or unexpected test failures occurred during the cycle. The only failure was the intentional HTTP status mismatch on `POST /api/orders` in run #2 (`4638be9`, `1m 4s`), which was resolved in run #3 (`5e0e555`, `1m 35s`) after restoring `HttpStatus.CREATED` (compared to `1m 54s` on `82c5371`).
