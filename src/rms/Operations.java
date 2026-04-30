package rms;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Reservation {
    private final String id;
    private final Customer customer;
    private final Branch branch;
    private final DiningTable table;
    private final LocalDateTime startTime;
    private final int partySize;
    private ReservationStatus status = ReservationStatus.CONFIRMED;

    Reservation(String id, Customer customer, Branch branch, DiningTable table, LocalDateTime startTime, int partySize) {
        this.id = id;
        this.customer = customer;
        this.branch = branch;
        this.table = table;
        this.startTime = startTime;
        this.partySize = partySize;
    }

    String getId() {
        return id;
    }

    Customer getCustomer() {
        return customer;
    }

    Branch getBranch() {
        return branch;
    }

    DiningTable getTable() {
        return table;
    }

    LocalDateTime getStartTime() {
        return startTime;
    }

    int getPartySize() {
        return partySize;
    }

    ReservationStatus getStatus() {
        return status;
    }

    void cancel() {
        if (status == ReservationStatus.CANCELLED) {
            throw new RestaurantException("Reservation is already cancelled.");
        }
        status = ReservationStatus.CANCELLED;
    }

    void checkIn() {
        if (status != ReservationStatus.CONFIRMED) {
            throw new RestaurantException("Only confirmed reservations can be checked in.");
        }
        status = ReservationStatus.CHECKED_IN;
        table.setStatus(TableStatus.OCCUPIED);
    }

    boolean isActiveAt(LocalDateTime dateTime) {
        return status == ReservationStatus.CONFIRMED
                && !dateTime.isBefore(startTime.minusHours(2))
                && !dateTime.isAfter(startTime.plusHours(2));
    }

    @Override
    public String toString() {
        return id + " | " + customer.getName() + " | " + branch.getName() + " | table "
                + table.getId() + " | " + startTime + " | party " + partySize + " | " + status;
    }
}

class Order {
    private final String id;
    private final Branch branch;
    private final DiningTable table;
    private final Waiter waiter;
    private final LocalDateTime createdAt;
    private final List<Meal> meals = new ArrayList<>();
    private OrderStatus status = OrderStatus.OPEN;

    Order(String id, Branch branch, DiningTable table, Waiter waiter) {
        this.id = id;
        this.branch = branch;
        this.table = table;
        this.waiter = waiter;
        this.createdAt = LocalDateTime.now();
        this.table.setStatus(TableStatus.OCCUPIED);
    }

    String getId() {
        return id;
    }

    Branch getBranch() {
        return branch;
    }

    DiningTable getTable() {
        return table;
    }

    Waiter getWaiter() {
        return waiter;
    }

    LocalDateTime getCreatedAt() {
        return createdAt;
    }

    OrderStatus getStatus() {
        return status;
    }

    void setStatus(OrderStatus status) {
        this.status = status;
    }

    List<Meal> getMeals() {
        return Collections.unmodifiableList(meals);
    }

    Meal addMeal(TableSeat seat) {
        Meal meal = new Meal(seat);
        meals.add(meal);
        return meal;
    }

    BigDecimal subtotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Meal meal : meals) {
            total = total.add(meal.total());
        }
        return total;
    }

    @Override
    public String toString() {
        return id + " | table " + table.getId() + " | " + status + " | subtotal $" + subtotal();
    }
}

class Meal {
    private final TableSeat seat;
    private final List<MealItem> items = new ArrayList<>();

    Meal(TableSeat seat) {
        this.seat = seat;
    }

    TableSeat getSeat() {
        return seat;
    }

    void addItem(MenuItem item, int quantity) {
        if (!item.isAvailable()) {
            throw new RestaurantException(item.getName() + " is not available.");
        }
        if (quantity <= 0) {
            throw new RestaurantException("Quantity must be positive.");
        }
        items.add(new MealItem(item, quantity));
    }

    List<MealItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    BigDecimal total() {
        BigDecimal total = BigDecimal.ZERO;
        for (MealItem item : items) {
            total = total.add(item.total());
        }
        return total;
    }
}

class MealItem {
    private final MenuItem menuItem;
    private final int quantity;

    MealItem(MenuItem menuItem, int quantity) {
        this.menuItem = menuItem;
        this.quantity = quantity;
    }

    MenuItem getMenuItem() {
        return menuItem;
    }

    int getQuantity() {
        return quantity;
    }

    BigDecimal total() {
        return menuItem.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}

class Bill {
    private static final BigDecimal TAX_RATE = new BigDecimal("0.12");

    private final String id;
    private final Order order;
    private final List<BillItem> items = new ArrayList<>();
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;
    private PaymentMethod paymentMethod;

    Bill(String id, Order order) {
        this.id = id;
        this.order = order;
        for (Meal meal : order.getMeals()) {
            for (MealItem mealItem : meal.getItems()) {
                items.add(new BillItem(meal.getSeat(), mealItem));
            }
        }
    }

    String getId() {
        return id;
    }

    Order getOrder() {
        return order;
    }

    List<BillItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    BigDecimal subtotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (BillItem item : items) {
            total = total.add(item.total());
        }
        return total;
    }

    BigDecimal tax() {
        return subtotal().multiply(TAX_RATE);
    }

    BigDecimal total() {
        return subtotal().add(tax());
    }

    PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    void pay(PaymentMethod method) {
        paymentMethod = method;
        paymentStatus = PaymentStatus.PAID;
        order.setStatus(OrderStatus.CLOSED);
        order.getTable().setStatus(TableStatus.AVAILABLE);
    }

    @Override
    public String toString() {
        return id + " | order " + order.getId() + " | total $" + total() + " | " + paymentStatus;
    }
}

class BillItem {
    private final TableSeat seat;
    private final MealItem mealItem;

    BillItem(TableSeat seat, MealItem mealItem) {
        this.seat = seat;
        this.mealItem = mealItem;
    }

    TableSeat getSeat() {
        return seat;
    }

    MealItem getMealItem() {
        return mealItem;
    }

    BigDecimal total() {
        return mealItem.total();
    }

    @Override
    public String toString() {
        return seat + " | " + mealItem.getMenuItem().getName() + " x" + mealItem.getQuantity() + " | $" + total();
    }
}

class Notification {
    private final String id;
    private final Customer customer;
    private final String message;
    private final LocalDateTime createdAt;

    Notification(String id, Customer customer, String message) {
        this.id = id;
        this.customer = customer;
        this.message = message;
        this.createdAt = LocalDateTime.now();
    }

    String getId() {
        return id;
    }

    Customer getCustomer() {
        return customer;
    }

    String getMessage() {
        return message;
    }

    LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return id + " | to " + customer.getName() + " | " + message + " | " + createdAt;
    }
}
