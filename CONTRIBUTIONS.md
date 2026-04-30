# Five-Person Work Split

The project can be divided into five almost equal parts. The architecture and integration role is assigned to Ismoil because it connects the other modules.

## 1. Ismoil Mirzo

Full summary: Designed the overall Java package structure, connected the domain model to the service layer, built the `RestaurantManagementSystem` coordinator, added validation rules, connected reservations, orders, billing, payments, and notifications into one flow, and verified the full compile/run path. Also prepared project documentation and made sure the code stayed within the Java OOP topics from the semester.

Short summary: Architecture, integration, service layer, validation, and final verification.

## 2. Dorin Kahi

Full summary: Implemented the receptionist-facing reservation workflow, including customer creation, table availability search, reservation creation, reservation cancellation, and reservation status changes. Added the reservation-related console menu paths and ensured that reservation actions create customer notifications.

Short summary: Reservation search, booking, cancellation, and receptionist workflow.

## 3. Elbek Damirov

Full summary: Implemented waiter-facing order logic, including order creation for a table, meals for individual seats, meal items linked to menu items, quantity validation, order statuses, and table occupancy changes during active orders.

Short summary: Orders, table-seat meals, meal items, and waiter workflow.

## 4. Amirxon Asadov

Full summary: Implemented the restaurant domain classes for branches, menus, menu sections, menu items, dining tables, and table seats. Added sample branch data, menu data, and seating layouts in the seeder so the application has realistic demo data.

Short summary: Branch, menu, table, and seed data implementation.

## 5. Shockz89

Full summary: Implemented cashier and billing functionality, including bill generation from meals, line-item totals, subtotal calculation, tax calculation, total calculation, payment method support, payment status updates, table release after payment, and report export using Java text I/O.

Short summary: Billing, payment processing, cashier flow, and report export.
