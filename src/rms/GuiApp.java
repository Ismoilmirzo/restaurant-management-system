package rms;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class GuiApp extends JFrame {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final RestaurantManagementSystem system = RestaurantSeeder.createDemoSystem();
    private final JComboBox<String> overviewBranchBox = new JComboBox<>();
    private final JComboBox<String> reservationBranchBox = new JComboBox<>();
    private final JComboBox<String> orderBranchBox = new JComboBox<>();
    private final JComboBox<String> orderTableBox = new JComboBox<>();
    private final JComboBox<String> menuItemBox = new JComboBox<>();
    private final JTextArea overviewArea = new JTextArea();
    private final JTextArea availableTablesArea = new JTextArea();
    private final JTextArea orderArea = new JTextArea();
    private final JTextArea notificationArea = new JTextArea();
    private final DefaultTableModel reservationModel = new DefaultTableModel(
            new String[]{"ID", "Customer", "Branch", "Table", "Time", "Party", "Status"}, 0);
    private final JTable reservationTable = new JTable(reservationModel);

    private Order currentOrder;
    private Bill currentBill;

    public GuiApp() {
        super("Restaurant Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 700);
        setLocationRelativeTo(null);

        populateBranchBoxes();
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Branches & Menu", createOverviewPanel());
        tabs.addTab("Reservations", createReservationPanel());
        tabs.addTab("Orders & Billing", createOrderPanel());
        tabs.addTab("Notifications & Report", createNotificationPanel());
        tabs.addTab("Employees", createEmployeePanel());
        add(tabs, BorderLayout.CENTER);

        refreshOverview();
        refreshReservations();
        refreshOrderSelectors();
        refreshNotifications();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuiApp().setVisible(true));
    }

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Branch:"));
        controls.add(overviewBranchBox);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(event -> refreshOverview());
        overviewBranchBox.addActionListener(event -> refreshOverview());
        controls.add(refresh);

        overviewArea.setEditable(false);
        overviewArea.setLineWrap(false);
        panel.add(controls, BorderLayout.NORTH);
        panel.add(new JScrollPane(overviewArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createReservationPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField(14);
        JTextField phoneField = new JTextField(12);
        JTextField emailField = new JTextField(16);
        JTextField timeField = new JTextField(LocalDateTime.now().plusHours(2).format(FORMATTER), 14);
        JSpinner partySpinner = new JSpinner(new SpinnerNumberModel(2, 1, 20, 1));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = grid();
        addRow(form, gbc, 0, "Branch", reservationBranchBox);
        addRow(form, gbc, 1, "Customer", nameField);
        addRow(form, gbc, 2, "Phone", phoneField);
        addRow(form, gbc, 3, "Email", emailField);
        addRow(form, gbc, 4, "Date/time", timeField);
        addRow(form, gbc, 5, "Party size", partySpinner);

        JButton searchButton = new JButton("Search Tables");
        JButton reserveButton = new JButton("Create Reservation");
        JButton cancelButton = new JButton("Cancel Selected");
        JButton checkInButton = new JButton("Check In Selected");

        searchButton.addActionListener(event -> runSafely(() -> {
            LocalDateTime dateTime = parseTime(timeField.getText());
            List<DiningTable> tables = system.searchAvailableTables(selected(reservationBranchBox), dateTime,
                    (Integer) partySpinner.getValue());
            availableTablesArea.setText(formatTables(tables));
        }));

        reserveButton.addActionListener(event -> runSafely(() -> {
            Customer customer = system.createCustomer(value(nameField, "Customer"), value(phoneField, "Phone"),
                    value(emailField, "Email"));
            Reservation reservation = system.createReservation(firstEmployee(Receptionist.class),
                    selected(reservationBranchBox), customer, parseTime(timeField.getText()),
                    (Integer) partySpinner.getValue());
            availableTablesArea.setText("Created reservation:\n" + reservation);
            refreshReservations();
            refreshNotifications();
            refreshOverview();
        }));

        cancelButton.addActionListener(event -> runSafely(() -> {
            String id = selectedReservationId();
            system.cancelReservation(id);
            refreshReservations();
            refreshNotifications();
            refreshOverview();
        }));

        checkInButton.addActionListener(event -> runSafely(() -> {
            String id = selectedReservationId();
            system.checkInReservation(id);
            refreshReservations();
            refreshOverview();
        }));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(searchButton);
        buttons.add(reserveButton);
        buttons.add(cancelButton);
        buttons.add(checkInButton);

        availableTablesArea.setEditable(false);
        availableTablesArea.setRows(4);

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        JPanel searchResult = new JPanel(new BorderLayout());
        searchResult.setBorder(BorderFactory.createTitledBorder("Available Tables / Result"));
        searchResult.add(new JScrollPane(availableTablesArea), BorderLayout.CENTER);

        JPanel north = new JPanel(new BorderLayout(8, 8));
        north.add(top, BorderLayout.NORTH);
        north.add(searchResult, BorderLayout.CENTER);

        panel.add(north, BorderLayout.NORTH);
        panel.add(new JScrollPane(reservationTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JSpinner seatSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        JButton createOrderButton = new JButton("Create Order");
        JButton addItemButton = new JButton("Add Meal Item");
        JButton serveButton = new JButton("Mark Served");
        JButton billButton = new JButton("Generate Bill");
        JButton payCashButton = new JButton("Pay Cash");
        JButton payCardButton = new JButton("Pay Card");
        JButton payCheckButton = new JButton("Pay Check");

        orderBranchBox.addActionListener(event -> refreshOrderSelectors());
        createOrderButton.addActionListener(event -> runSafely(() -> {
            currentOrder = system.createOrder(firstEmployee(Waiter.class), selected(orderBranchBox), selected(orderTableBox));
            currentBill = null;
            refreshOrderArea();
            refreshOverview();
        }));

        addItemButton.addActionListener(event -> runSafely(() -> {
            requireCurrentOrder();
            Meal meal = system.addMeal(currentOrder, (Integer) seatSpinner.getValue());
            String itemId = selected(menuItemBox).split(" ")[0];
            system.addMealItem(currentOrder, meal, itemId, (Integer) quantitySpinner.getValue());
            refreshOrderArea();
        }));

        serveButton.addActionListener(event -> runSafely(() -> {
            requireCurrentOrder();
            currentOrder.setStatus(OrderStatus.SERVED);
            refreshOrderArea();
        }));

        billButton.addActionListener(event -> runSafely(() -> {
            requireCurrentOrder();
            currentBill = system.generateBill(firstEmployee(Cashier.class), currentOrder);
            refreshOrderArea();
        }));

        payCashButton.addActionListener(event -> payBill(PaymentMethod.CASH));
        payCardButton.addActionListener(event -> payBill(PaymentMethod.CREDIT_CARD));
        payCheckButton.addActionListener(event -> payBill(PaymentMethod.CHECK));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Branch:"));
        form.add(orderBranchBox);
        form.add(new JLabel("Table:"));
        form.add(orderTableBox);
        form.add(createOrderButton);
        form.add(new JLabel("Seat:"));
        form.add(seatSpinner);
        form.add(new JLabel("Item:"));
        form.add(menuItemBox);
        form.add(new JLabel("Qty:"));
        form.add(quantitySpinner);
        form.add(addItemButton);
        form.add(serveButton);
        form.add(billButton);
        form.add(payCashButton);
        form.add(payCardButton);
        form.add(payCheckButton);

        orderArea.setEditable(false);
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(orderArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createNotificationPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField currentTimeField = new JTextField(LocalDateTime.now().format(FORMATTER), 14);
        JButton reminderButton = new JButton("Send Reservation Reminders");
        JButton reportButton = new JButton("Export Report");
        JButton refreshButton = new JButton("Refresh");

        reminderButton.addActionListener(event -> runSafely(() -> {
            system.createUpcomingReservationNotifications(parseTime(currentTimeField.getText()));
            refreshNotifications();
        }));

        reportButton.addActionListener(event -> runSafely(() -> {
            Path output = Path.of("restaurant-report.txt");
            new ReportExporter().exportSummary(system, output);
            JOptionPane.showMessageDialog(this, "Report exported to " + output.toAbsolutePath());
        }));

        refreshButton.addActionListener(event -> refreshNotifications());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Current time:"));
        controls.add(currentTimeField);
        controls.add(reminderButton);
        controls.add(reportButton);
        controls.add(refreshButton);

        notificationArea.setEditable(false);
        panel.add(controls, BorderLayout.NORTH);
        panel.add(new JScrollPane(notificationArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createEmployeePanel() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        StringBuilder builder = new StringBuilder();
        builder.append("Registered employees\n\n");
        for (Account account : system.getRestaurant().getEmployees()) {
            builder.append(account).append('\n');
        }
        area.setText(builder.toString());

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }

    private void populateBranchBoxes() {
        for (Branch branch : system.getRestaurant().getBranches()) {
            overviewBranchBox.addItem(branch.getId());
            reservationBranchBox.addItem(branch.getId());
            orderBranchBox.addItem(branch.getId());
        }
    }

    private void refreshOverview() {
        Branch branch = system.findBranch(selected(overviewBranchBox));
        StringBuilder builder = new StringBuilder();
        builder.append(branch).append("\n\nMenu\n");
        for (MenuSection section : branch.getMenu().getSections()) {
            builder.append(section.getName()).append('\n');
            for (MenuItem item : section.getItems()) {
                builder.append("  ").append(item).append('\n');
            }
            builder.append('\n');
        }
        builder.append("Tables\n");
        for (DiningTable table : branch.getTables()) {
            builder.append("  ").append(table).append('\n');
        }
        overviewArea.setText(builder.toString());
    }

    private void refreshReservations() {
        reservationModel.setRowCount(0);
        for (Reservation reservation : system.getReservations()) {
            reservationModel.addRow(new Object[]{
                    reservation.getId(),
                    reservation.getCustomer().getName(),
                    reservation.getBranch().getName(),
                    reservation.getTable().getId(),
                    reservation.getStartTime().format(FORMATTER),
                    reservation.getPartySize(),
                    reservation.getStatus()
            });
        }
    }

    private void refreshOrderSelectors() {
        Branch branch = system.findBranch(selected(orderBranchBox));
        orderTableBox.removeAllItems();
        for (DiningTable table : branch.getTables()) {
            orderTableBox.addItem(table.getId());
        }
        menuItemBox.removeAllItems();
        for (MenuSection section : branch.getMenu().getSections()) {
            for (MenuItem item : section.getItems()) {
                menuItemBox.addItem(item.getId() + " - " + item.getName());
            }
        }
    }

    private void refreshOrderArea() {
        if (currentOrder == null) {
            orderArea.setText("No active order. Create an order first.");
            return;
        }
        StringBuilder builder = new StringBuilder();
        builder.append("Current order\n");
        builder.append(currentOrder).append("\n\nMeals\n");
        for (Meal meal : currentOrder.getMeals()) {
            builder.append(meal.getSeat()).append('\n');
            for (MealItem item : meal.getItems()) {
                builder.append("  ")
                        .append(item.getMenuItem().getName())
                        .append(" x")
                        .append(item.getQuantity())
                        .append(" = $")
                        .append(item.total())
                        .append('\n');
            }
        }
        builder.append("\nOrder subtotal: $").append(currentOrder.subtotal()).append('\n');
        if (currentBill != null) {
            builder.append("\nBill\n");
            for (BillItem item : currentBill.getItems()) {
                builder.append("  ").append(item).append('\n');
            }
            builder.append("Subtotal: $").append(currentBill.subtotal()).append('\n');
            builder.append("Tax: $").append(currentBill.tax().setScale(2, RoundingMode.HALF_UP)).append('\n');
            builder.append("Total: $").append(currentBill.total().setScale(2, RoundingMode.HALF_UP)).append('\n');
            builder.append("Payment: ").append(currentBill.getPaymentStatus());
            if (currentBill.getPaymentMethod() != null) {
                builder.append(" by ").append(currentBill.getPaymentMethod());
            }
            builder.append('\n');
        }
        orderArea.setText(builder.toString());
    }

    private void refreshNotifications() {
        StringBuilder builder = new StringBuilder();
        for (Notification notification : system.getNotifications()) {
            builder.append(notification).append('\n');
        }
        notificationArea.setText(builder.toString());
    }

    private void payBill(PaymentMethod method) {
        runSafely(() -> {
            if (currentBill == null) {
                throw new RestaurantException("Generate a bill before payment.");
            }
            system.processPayment(firstEmployee(Cashier.class), currentBill, method);
            refreshOrderArea();
            refreshOverview();
        });
    }

    private String selectedReservationId() {
        int row = reservationTable.getSelectedRow();
        if (row < 0) {
            throw new RestaurantException("Select a reservation first.");
        }
        return reservationModel.getValueAt(row, 0).toString();
    }

    private void requireCurrentOrder() {
        if (currentOrder == null) {
            throw new RestaurantException("Create an order first.");
        }
        if (currentOrder.getStatus() == OrderStatus.CLOSED) {
            throw new RestaurantException("The current order is already closed.");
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

    private void runSafely(Action action) {
        try {
            action.run();
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Use date format yyyy-MM-dd HH:mm", "Invalid date",
                    JOptionPane.ERROR_MESSAGE);
        } catch (RestaurantException | NumberFormatException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String selected(JComboBox<String> box) {
        Object value = box.getSelectedItem();
        if (value == null) {
            throw new RestaurantException("No value selected.");
        }
        return value.toString();
    }

    private static String value(JTextField field, String label) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            throw new RestaurantException(label + " is required.");
        }
        return value;
    }

    private static LocalDateTime parseTime(String value) {
        return LocalDateTime.parse(value.trim(), FORMATTER);
    }

    private static String formatTables(List<DiningTable> tables) {
        if (tables.isEmpty()) {
            return "No available tables.";
        }
        StringBuilder builder = new StringBuilder();
        for (DiningTable table : tables) {
            builder.append(table).append('\n');
        }
        return builder.toString();
    }

    private static GridBagConstraints grid() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private static void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component component) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(component, gbc);
    }

    private interface Action {
        void run();
    }
}
