# Netvisor–Posti Integration

A Java integration that transfers order and product data between Netvisor, an
accounting service, and Posti, a Finnish postal service.

> This is a public version of the integration. API credentials are not included.

## What it does

- Sends sales and purchase order details from Netvisor to Posti.
- Transfers product information required to process orders.
- Returns order confirmations and delivery updates from Posti to Netvisor.
- Handles partial and over-deliveries, order statuses, units of measure,
  product weights, lot numbers, and best-before dates.

## Implementation highlights

- Integrates with both services through API requests.
- Generates Posti XML requests and parses XML order confirmations.
- Includes scheduled processing, connection checks, email notifications,
  and an indication of whether the integration is running.
- Includes a Dockerfile for deployment.

## Development history

- **August 2025:** Set up API clients and implemented initial product and
  order-transfer functionality.
- **September 2025:** Added order-confirmation parsing, delivery handling,
  and product/order data mapping.
- **October 2025:** Improved delivery statuses, product data handling,
  notifications, and API compatibility.
- **November 2025:** Added scheduling and Docker deployment refinements.
