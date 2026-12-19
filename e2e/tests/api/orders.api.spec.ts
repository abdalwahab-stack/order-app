import { test, expect } from '@playwright/test';

// Student ID: 202310772
const STUDENT_ID = '202310772';

test.describe('Orders API', () => {
  test('creates a valid order and returns the discounted total', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: `${STUDENT_ID}-API-1`, quantity: 2, unitPrice: 60 }
    });

    expect(response.status()).toBe(201);
    const order = await response.json();
    expect(order.id).toBeTruthy();
    expect(order.status).toBe('PAID');
    expect(order.total).toBeCloseTo(108, 2);
  });

  test('rejects an empty customer id', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: '', quantity: 1, unitPrice: 10 }
    });

    expect(response.status()).toBe(400);
  });

  test('rejects a quantity of zero', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: `${STUDENT_ID}-API-0`, quantity: 0, unitPrice: 10 }
    });

    expect(response.status()).toBe(400);
  });

  test('returns 404 for an unknown order id', async ({ request }) => {
    const response = await request.get('/api/orders/does-not-exist');
    expect(response.status()).toBe(404);
  });

  test('a created order can be read back', async ({ request }) => {
    const createResponse = await request.post('/api/orders', {
      data: { customerId: `${STUDENT_ID}-API-READ`, quantity: 1, unitPrice: 35 }
    });
    expect(createResponse.status()).toBe(201);
    const created = await createResponse.json();

    const readResponse = await request.get(`/api/orders/${created.id}`);
    expect(readResponse.status()).toBe(200);
    const readOrder = await readResponse.json();
    expect(readOrder.id).toBe(created.id);
    expect(readOrder.customerId).toBe(`${STUDENT_ID}-API-READ`);
    expect(readOrder.status).toBe('PAID');
    expect(readOrder.total).toBe(35);
  });
});
