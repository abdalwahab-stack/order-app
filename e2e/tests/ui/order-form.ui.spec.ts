import { test, expect } from '@playwright/test';

// Student ID: 202310772
const STUDENT_ID = '202310772';

test.describe('Order form', () => {
  test('submits valid values and displays PAID confirmation', async ({ page }) => {
    await page.goto('/');
    await page.getByLabel('Customer ID').fill(`${STUDENT_ID}-UI-1`);
    await page.getByLabel('Quantity').fill('2');
    await page.getByLabel('Unit price').fill('30');
    await page.getByRole('button', { name: 'Place order' }).click();

    await expect(page.getByText(/PAID/)).toBeVisible();
  });

  test('shows an error when the quantity is invalid', async ({ page }) => {
    await page.goto('/');
    await page.getByLabel('Customer ID').fill(`${STUDENT_ID}-UI-INVALID`);
    await page.getByLabel('Quantity').fill('0');
    await page.getByLabel('Unit price').fill('10');
    await page.getByRole('button', { name: 'Place order' }).click();

    await expect(page.getByText(/Request rejected/)).toBeVisible();
  });
});
