# Restaurant Management System

This is a Java console implementation of the restaurant management system described in `Restaurant.pdf`. It uses object-oriented design for restaurants, branches, menus, tables, reservations, orders, bills, payments, notifications, and employees.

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
java -cp out rms.App
```

## How to Test

```powershell
java -cp out rms.SmokeTest
```

## Suggested Demo Flow

1. Select option `1` to inspect branches, menus, and tables.
2. Select option `2` to create a reservation. Use date format `yyyy-MM-dd HH:mm`.
3. Select option `5` with a time within one hour before the reservation to create a reminder.
4. Select option `4` to create a sample table order, bill, and credit-card payment.
5. Select option `6` to export `restaurant-report.txt`.

## Design Notes

The code intentionally avoids external frameworks. It uses standard Java classes, encapsulation, inheritance, polymorphism, exceptions, collections, and text I/O, matching the Computer Programming 2 syllabus.
