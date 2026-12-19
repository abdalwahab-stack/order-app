# Automated Testing Pipeline Report

> Complete the bracketed fields after running the tests and CI on your own machine/repository. Do not guess the timings.

## 1. Defects found and fixes

- **Quantity validation:** the original service rejected negative quantities but accidentally accepted zero. The unit test `zeroQuantityIsRejectedWithoutCallingGateway` exposed this. The validation now rejects quantities less than or equal to zero.
- **Discount boundary:** the original service applied the 10% discount at a subtotal of exactly 100. The boundary tests exposed this. The condition now applies the discount only when the subtotal is greater than 100, as specified in README.md.

## 2. Fastest and slowest feedback

- Fastest level: [fill in after measuring]
- Fastest time: [your measured time]
- Slowest level: [fill in after measuring]
- Slowest time: [your measured time]

## 3. Why UI tests run last

Unit tests are normally the quickest and do not need a running server. API tests need the backend but do not need a browser. UI tests need the backend and a browser installation, so they generally take the most time. Running UI tests last avoids spending that time when a faster earlier stage has already failed. Reversing the order would usually increase feedback time and waste CI resources.

## 4. Changes needed for CI

[Describe the environment/configuration changes you actually needed, such as setting the backend base URL, installing Chromium, using a clean Node/Maven install, and waiting for the backend health response.]

## 5. Flaky or unexpected test

[Describe one real flaky/unexpected failure you encountered, its cause, and how you fixed it. If none occurred, state that honestly and explain which diagnostic you would inspect.]
