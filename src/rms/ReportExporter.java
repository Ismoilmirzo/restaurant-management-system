package rms;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;

class ReportExporter {
    void exportSummary(RestaurantManagementSystem system, Path outputPath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputPath.toFile()))) {
            writer.println("Restaurant Management System Report");
            writer.println("Restaurant: " + system.getRestaurant().getName());
            writer.println();
            writer.println("Branches:");
            for (Branch branch : system.getRestaurant().getBranches()) {
                writer.println("- " + branch);
                writer.println("  Tables:");
                for (DiningTable table : branch.getTables()) {
                    writer.println("  * " + table);
                }
            }
            writer.println();
            writer.println("Reservations:");
            for (Reservation reservation : system.getReservations()) {
                writer.println("- " + reservation);
            }
            writer.println();
            writer.println("Orders:");
            for (Order order : system.getOrders()) {
                writer.println("- " + order);
            }
            writer.println();
            writer.println("Bills:");
            for (Bill bill : system.getBills()) {
                writer.println("- " + bill);
            }
            writer.println();
            writer.println("Notifications:");
            for (Notification notification : system.getNotifications()) {
                writer.println("- " + notification);
            }
        } catch (IOException e) {
            throw new RestaurantException("Could not export report: " + e.getMessage());
        }
    }
}
