package rms;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class RestaurantManagementSystem {
    private final Restaurant restaurant;
    private final List<Customer> customers = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    private final List<Bill> bills = new ArrayList<>();
    private final List<Notification> notifications = new ArrayList<>();
    private int reservationCounter = 1;
    private int orderCounter = 1;
    private int billCounter = 1;
    private int customerCounter = 1;
    private int notificationCounter = 1;

    RestaurantManagementSystem(Restaurant restaurant) {
        this.restaurant = restaurant;
    }

    Restaurant getRestaurant() {
        return restaurant;
    }

    List<Customer> getCustomers() {
        return Collections.unmodifiableList(customers);
    }

    List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    List<Order> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    List<Bill> getBills() {
        return Collections.unmodifiableList(bills);
    }

    List<Notification> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    Customer createCustomer(String name, String phone, String email) {
        Customer customer = new Customer("C" + customerCounter++, name, phone, email);
        customers.add(customer);
        return customer;
    }

    Branch findBranch(String branchId) {
        for (Branch branch : restaurant.getBranches()) {
            if (branch.getId().equalsIgnoreCase(branchId)) {
                return branch;
            }
        }
        throw new RestaurantException("Branch not found: " + branchId);
    }

    DiningTable findTable(Branch branch, String tableId) {
        for (DiningTable table : branch.getTables()) {
            if (table.getId().equalsIgnoreCase(tableId)) {
                return table;
            }
        }
        throw new RestaurantException("Table not found: " + tableId);
    }

    List<DiningTable> searchAvailableTables(String branchId, LocalDateTime dateTime, int partySize) {
        Branch branch = findBranch(branchId);
        List<DiningTable> available = new ArrayList<>();
        for (DiningTable table : branch.getTables()) {
            if (table.getCapacity() >= partySize && table.getStatus() != TableStatus.OCCUPIED
                    && !hasActiveReservation(table, dateTime)) {
                available.add(table);
            }
        }
        return available;
    }

    Reservation createReservation(Receptionist receptionist, String branchId, Customer customer,
                                  LocalDateTime dateTime, int partySize) {
        receptionist.requireActive();
        List<DiningTable> available = searchAvailableTables(branchId, dateTime, partySize);
        if (available.isEmpty()) {
            throw new RestaurantException("No available table for party size " + partySize + " at " + dateTime);
        }
        Branch branch = findBranch(branchId);
        DiningTable table = available.get(0);
        Reservation reservation = new Reservation("R" + reservationCounter++, customer, branch, table, dateTime, partySize);
        reservations.add(reservation);
        table.setStatus(TableStatus.RESERVED);
        notifications.add(new Notification("N" + notificationCounter++, customer,
                "Reservation " + reservation.getId() + " confirmed for " + dateTime + " at " + branch.getName()));
        return reservation;
    }

    void cancelReservation(String reservationId) {
        Reservation reservation = findReservation(reservationId);
        reservation.cancel();
        reservation.getTable().setStatus(TableStatus.AVAILABLE);
        notifications.add(new Notification("N" + notificationCounter++, reservation.getCustomer(),
                "Reservation " + reservation.getId() + " was cancelled."));
    }

    void checkInReservation(String reservationId) {
        findReservation(reservationId).checkIn();
    }

    Order createOrder(Waiter waiter, String branchId, String tableId) {
        waiter.requireActive();
        Branch branch = findBranch(branchId);
        DiningTable table = findTable(branch, tableId);
        if (table.getStatus() == TableStatus.OCCUPIED) {
            throw new RestaurantException("Table is already occupied: " + tableId);
        }
        Order order = new Order("O" + orderCounter++, branch, table, waiter);
        orders.add(order);
        return order;
    }

    Meal addMeal(Order order, int seatNumber) {
        for (TableSeat seat : order.getTable().getSeats()) {
            if (seat.getSeatNumber() == seatNumber) {
                return order.addMeal(seat);
            }
        }
        throw new RestaurantException("Seat " + seatNumber + " does not exist at table " + order.getTable().getId());
    }

    void addMealItem(Order order, Meal meal, String menuItemId, int quantity) {
        MenuItem item = order.getBranch().getMenu().findItem(menuItemId);
        meal.addItem(item, quantity);
    }

    Bill generateBill(Cashier cashier, Order order) {
        cashier.requireActive();
        if (order.getMeals().isEmpty()) {
            throw new RestaurantException("Cannot bill an empty order.");
        }
        Bill bill = new Bill("B" + billCounter++, order);
        bills.add(bill);
        return bill;
    }

    void processPayment(Cashier cashier, Bill bill, PaymentMethod method) {
        cashier.requireActive();
        bill.pay(method);
    }

    List<Notification> createUpcomingReservationNotifications(LocalDateTime currentTime) {
        List<Notification> created = new ArrayList<>();
        for (Reservation reservation : reservations) {
            if (reservation.getStatus() == ReservationStatus.CONFIRMED
                    && !reservation.getStartTime().isBefore(currentTime)
                    && !reservation.getStartTime().isAfter(currentTime.plusHours(1))) {
                Notification notification = new Notification("N" + notificationCounter++, reservation.getCustomer(),
                        "Reminder: reservation " + reservation.getId() + " starts at " + reservation.getStartTime());
                notifications.add(notification);
                created.add(notification);
            }
        }
        return created;
    }

    private boolean hasActiveReservation(DiningTable table, LocalDateTime dateTime) {
        for (Reservation reservation : reservations) {
            if (reservation.getTable().equals(table) && reservation.isActiveAt(dateTime)) {
                return true;
            }
        }
        return false;
    }

    private Reservation findReservation(String reservationId) {
        for (Reservation reservation : reservations) {
            if (reservation.getId().equalsIgnoreCase(reservationId)) {
                return reservation;
            }
        }
        throw new RestaurantException("Reservation not found: " + reservationId);
    }
}
