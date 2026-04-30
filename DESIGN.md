# Design Overview

The application follows the class structure from `Restaurant.pdf` and implements it as a Java GUI project.

## Main Actors

- `Receptionist` searches available tables, creates reservations, and cancels reservations.
- `Waiter` creates table orders and adds meals for seats.
- `Manager` is represented as an employee account type for menu and staff ownership.
- `Chef` is represented as an employee account type for order workflow ownership.
- `Cashier` generates bills and processes payments.
- The system creates notifications for confirmations, cancellations, and upcoming reservations.

## Main Domain Classes

- `Restaurant` owns branches and registered employees.
- `Branch` owns a menu, tables, and branch employees.
- `Menu`, `MenuSection`, and `MenuItem` model branch-specific menus.
- `DiningTable` and `TableSeat` model seating arrangements.
- `Reservation` models booking state and customer check-in/cancellation.
- `Order`, `Meal`, and `MealItem` model table orders with per-seat meals.
- `Bill` and `BillItem` calculate subtotal, tax, total, and payment status.
- `Notification` stores messages sent to customers.

## Architecture

`RestaurantManagementSystem` is the service/coordinator class. It keeps collections of customers, reservations, orders, bills, and notifications, and provides the main use-case methods:

- `searchAvailableTables`
- `createReservation`
- `cancelReservation`
- `checkInReservation`
- `createOrder`
- `addMeal`
- `addMealItem`
- `generateBill`
- `processPayment`
- `createUpcomingReservationNotifications`

`GuiApp` provides a tabbed desktop interface for branch/menu review, reservations, orders, billing, notifications, reports, and employees. `App` remains as a console fallback for quick terminal demonstrations. `SmokeTest` provides repeatable automated verification without external libraries.
