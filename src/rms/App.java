package rms;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class App {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final RestaurantManagementSystem system;
    private final Scanner scanner = new Scanner(System.in);

    private App(RestaurantManagementSystem system) {
        this.system = system;
    }

    public static void main(String[] args) {
        RestaurantManagementSystem system = RestaurantSeeder.createDemoSystem();
        new App(system).run();
    }

    private void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> showBranchesMenusAndTables();
                    case "2" -> reserveTable();
                    case "3" -> cancelReservation();
                    case "4" -> placeDemoOrder();
                    case "5" -> generateReminderNotifications();
                    case "6" -> exportReport();
                    case "0" -> running = false;
                    default -> System.out.println("Unknown option.");
                }
            } catch (RestaurantException e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
        System.out.println("Goodbye.");
    }

    private void printMenu() {
        System.out.println("Restaurant Management System");
        System.out.println("1. Show branches, menus, and tables");
        System.out.println("2. Create reservation");
        System.out.println("3. Cancel reservation");
        System.out.println("4. Place sample order and payment");
        System.out.println("5. Send upcoming reservation reminders");
        System.out.println("6. Export text report");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }

    private void showBranchesMenusAndTables() {
        for (Branch branch : system.getRestaurant().getBranches()) {
            System.out.println(branch);
            System.out.println("Menu:");
            for (MenuSection section : branch.getMenu().getSections()) {
                System.out.println("  " + section.getName());
                for (MenuItem item : section.getItems()) {
                    System.out.println("    " + item);
                }
            }
            System.out.println("Tables:");
            for (DiningTable table : branch.getTables()) {
                System.out.println("  " + table);
            }
        }
    }

    private void reserveTable() {
        Receptionist receptionist = firstEmployee(Receptionist.class);
        System.out.print("Branch id (BR1/BR2): ");
        String branchId = scanner.nextLine().trim();
        System.out.print("Customer name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Date and time (yyyy-MM-dd HH:mm): ");
        LocalDateTime dateTime = LocalDateTime.parse(scanner.nextLine().trim(), FORMATTER);
        System.out.print("Party size: ");
        int partySize = Integer.parseInt(scanner.nextLine().trim());

        List<DiningTable> available = system.searchAvailableTables(branchId, dateTime, partySize);
        System.out.println("Available tables: " + available);
        Customer customer = system.createCustomer(name, phone, email);
        Reservation reservation = system.createReservation(receptionist, branchId, customer, dateTime, partySize);
        System.out.println("Created reservation: " + reservation);
    }

    private void cancelReservation() {
        printReservations();
        System.out.print("Reservation id: ");
        system.cancelReservation(scanner.nextLine().trim());
        System.out.println("Reservation cancelled.");
    }

    private void placeDemoOrder() {
        Waiter waiter = firstEmployee(Waiter.class);
        Cashier cashier = firstEmployee(Cashier.class);
        Order order = system.createOrder(waiter, "BR1", "CT2");
        Meal seatOne = system.addMeal(order, 1);
        system.addMealItem(order, seatOne, "M3", 1);
        system.addMealItem(order, seatOne, "M5", 2);
        Meal seatTwo = system.addMeal(order, 2);
        system.addMealItem(order, seatTwo, "M4", 1);
        system.addMealItem(order, seatTwo, "M6", 1);
        order.setStatus(OrderStatus.SERVED);

        Bill bill = system.generateBill(cashier, order);
        System.out.println("Generated bill:");
        for (BillItem item : bill.getItems()) {
            System.out.println("  " + item);
        }
        System.out.println("Subtotal: $" + bill.subtotal());
        System.out.println("Tax: $" + bill.tax());
        System.out.println("Total: $" + bill.total());
        system.processPayment(cashier, bill, PaymentMethod.CREDIT_CARD);
        System.out.println("Payment complete: " + bill);
    }

    private void generateReminderNotifications() {
        System.out.print("Current date and time (yyyy-MM-dd HH:mm): ");
        LocalDateTime currentTime = LocalDateTime.parse(scanner.nextLine().trim(), FORMATTER);
        List<Notification> created = system.createUpcomingReservationNotifications(currentTime);
        if (created.isEmpty()) {
            System.out.println("No reminders were needed.");
        } else {
            for (Notification notification : created) {
                System.out.println(notification);
            }
        }
    }

    private void exportReport() {
        Path output = Path.of("restaurant-report.txt");
        new ReportExporter().exportSummary(system, output);
        System.out.println("Report exported to " + output.toAbsolutePath());
    }

    private void printReservations() {
        if (system.getReservations().isEmpty()) {
            System.out.println("No reservations exist yet.");
            return;
        }
        for (Reservation reservation : system.getReservations()) {
            System.out.println(reservation);
        }
    }

    private <T extends Account> T firstEmployee(Class<T> type) {
        for (Account account : system.getRestaurant().getEmployees()) {
            if (type.isInstance(account)) {
                return type.cast(account);
            }
        }
        throw new RestaurantException("No employee found for role " + type.getSimpleName());
    }
}
