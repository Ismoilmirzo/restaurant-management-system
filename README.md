# Restaurant Management System

This is a Java GUI implementation of the restaurant management system described in `Restaurant.pdf`. It uses object-oriented design for restaurants, branches, menus, tables, reservations, orders, bills, payments, notifications, and employees.

## Requirements Covered

- A restaurant can have multiple branches.
- Each branch owns its own menu.
- Menus contain sections and menu items.
- Waiters can create orders for tables and add meal items for seats.
- Receptionists can search tables and create or cancel reservations.
- Customers receive reservation confirmation, cancellation, and reminder notifications.
- Cashiers can generate bills and process payments by cash, credit card, or check.
- Managers, chefs, waiters, receptionists, and cashiers are modeled as account types.
- A text report can be exported using Java I/O.

## How to Compile

```powershell
javac -d out src/rms/*.java
```

## How to Run

```powershell
java -cp out rms.GuiApp
```

The older console runner is still available for quick terminal demonstrations:

```powershell
java -cp out rms.App
```

## How to Test

```powershell
java -cp out rms.SmokeTest
```

## Suggested Demo Flow

1. Open the `Branches & Menu` tab to inspect branch menus and seating.
2. Open the `Reservations` tab to search tables, create reservations, cancel reservations, or check in customers. Use date format `yyyy-MM-dd HH:mm`.
3. Open the `Orders & Billing` tab to create a table order, add per-seat meal items, generate a bill, and process payment.
4. Open the `Notifications & Report` tab to send reservation reminders and export `restaurant-report.txt`.
5. Open the `Employees` tab to show the actor roles from the PDF.

## Design Notes

The code intentionally avoids external frameworks. It uses standard Java classes, GUI components, encapsulation, inheritance, polymorphism, exceptions, collections, and text I/O, matching the Computer Programming 2 syllabus.
