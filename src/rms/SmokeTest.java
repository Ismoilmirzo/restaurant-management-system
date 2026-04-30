package rms;

import java.time.LocalDateTime;
import java.util.List;

public class SmokeTest {
    public static void main(String[] args) {
        RestaurantManagementSystem system = RestaurantSeeder.createDemoSystem();
        Receptionist receptionist = firstEmployee(system, Receptionist.class);
        Waiter waiter = firstEmployee(system, Waiter.class);
        Cashier cashier = firstEmployee(system, Cashier.class);

        Customer customer = system.createCustomer("Test Customer", "+998901112233", "test@example.com");
        LocalDateTime reservationTime = LocalDateTime.now().plusHours(2);
        List<DiningTable> available = system.searchAvailableTables("BR1", reservationTime, 3);
        require(!available.isEmpty(), "Expected available tables for party size 3.");

        Reservation reservation = system.createReservation(receptionist, "BR1", customer, reservationTime, 3);
        require(reservation.getStatus() == ReservationStatus.CONFIRMED, "Reservation should be confirmed.");

        List<Notification> reminders = system.createUpcomingReservationNotifications(reservationTime.minusMinutes(30));
        require(!reminders.isEmpty(), "Expected upcoming reservation reminder.");

        system.cancelReservation(reservation.getId());
        require(reservation.getStatus() == ReservationStatus.CANCELLED, "Reservation should be cancelled.");

        Order order = system.createOrder(waiter, "BR1", "CT2");
        Meal meal = system.addMeal(order, 1);
        system.addMealItem(order, meal, "M3", 1);
        Bill bill = system.generateBill(cashier, order);
        system.processPayment(cashier, bill, PaymentMethod.CASH);

        require(bill.getPaymentStatus() == PaymentStatus.PAID, "Bill should be paid.");
        require(order.getStatus() == OrderStatus.CLOSED, "Paid order should be closed.");
        require(order.getTable().getStatus() == TableStatus.AVAILABLE, "Table should be released after payment.");

        System.out.println("Smoke test passed.");
    }

    private static <T extends Account> T firstEmployee(RestaurantManagementSystem system, Class<T> type) {
        for (Account account : system.getRestaurant().getEmployees()) {
            if (type.isInstance(account)) {
                return type.cast(account);
            }
        }
        throw new RestaurantException("Missing employee type " + type.getSimpleName());
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new RestaurantException(message);
        }
    }
}
