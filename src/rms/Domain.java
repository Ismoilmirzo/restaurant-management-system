package rms;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Restaurant {
    private final String name;
    private final List<Branch> branches = new ArrayList<>();
    private final List<Account> employees = new ArrayList<>();
    private boolean active = true;

    Restaurant(String name) {
        this.name = name;
    }

    String getName() {
        return name;
    }

    boolean isActive() {
        return active;
    }

    void deactivate() {
        active = false;
        for (Account employee : employees) {
            employee.deactivate();
        }
    }

    void addBranch(Branch branch) {
        branches.add(branch);
    }

    void registerEmployee(Account account) {
        employees.add(account);
    }

    List<Branch> getBranches() {
        return Collections.unmodifiableList(branches);
    }

    List<Account> getEmployees() {
        return Collections.unmodifiableList(employees);
    }
}

class Branch {
    private final String id;
    private final String name;
    private final String address;
    private final Menu menu;
    private final List<DiningTable> tables = new ArrayList<>();
    private final List<Account> employees = new ArrayList<>();

    Branch(String id, String name, String address) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.menu = new Menu(id + "-MENU");
    }

    String getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getAddress() {
        return address;
    }

    Menu getMenu() {
        return menu;
    }

    void addTable(DiningTable table) {
        tables.add(table);
    }

    void addEmployee(Account account) {
        employees.add(account);
    }

    List<DiningTable> getTables() {
        return Collections.unmodifiableList(tables);
    }

    List<Account> getEmployees() {
        return Collections.unmodifiableList(employees);
    }

    @Override
    public String toString() {
        return id + " - " + name + " (" + address + ")";
    }
}

class Menu {
    private final String id;
    private final List<MenuSection> sections = new ArrayList<>();

    Menu(String id) {
        this.id = id;
    }

    String getId() {
        return id;
    }

    void addSection(MenuSection section) {
        sections.add(section);
    }

    List<MenuSection> getSections() {
        return Collections.unmodifiableList(sections);
    }

    MenuItem findItem(String itemId) {
        for (MenuSection section : sections) {
            for (MenuItem item : section.getItems()) {
                if (item.getId().equalsIgnoreCase(itemId)) {
                    return item;
                }
            }
        }
        throw new RestaurantException("Menu item not found: " + itemId);
    }
}

class MenuSection {
    private final String name;
    private final List<MenuItem> items = new ArrayList<>();

    MenuSection(String name) {
        this.name = name;
    }

    String getName() {
        return name;
    }

    void addItem(MenuItem item) {
        items.add(item);
    }

    List<MenuItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}

class MenuItem {
    private final String id;
    private String name;
    private String description;
    private BigDecimal price;
    private boolean available;

    MenuItem(String id, String name, String description, BigDecimal price) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.available = true;
    }

    String getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getDescription() {
        return description;
    }

    BigDecimal getPrice() {
        return price;
    }

    boolean isAvailable() {
        return available;
    }

    void update(String name, String description, BigDecimal price, boolean available) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.available = available;
    }

    @Override
    public String toString() {
        return id + " | " + name + " | $" + price + (available ? "" : " | unavailable");
    }
}

class DiningTable {
    private final String id;
    private final int capacity;
    private final List<TableSeat> seats = new ArrayList<>();
    private TableStatus status = TableStatus.AVAILABLE;

    DiningTable(String id, int capacity) {
        this.id = id;
        this.capacity = capacity;
        for (int i = 1; i <= capacity; i++) {
            seats.add(new TableSeat(id + "-S" + i, i));
        }
    }

    String getId() {
        return id;
    }

    int getCapacity() {
        return capacity;
    }

    TableStatus getStatus() {
        return status;
    }

    void setStatus(TableStatus status) {
        this.status = status;
    }

    List<TableSeat> getSeats() {
        return Collections.unmodifiableList(seats);
    }

    @Override
    public String toString() {
        return id + " | capacity " + capacity + " | " + status;
    }
}

class TableSeat {
    private final String id;
    private final int seatNumber;

    TableSeat(String id, int seatNumber) {
        this.id = id;
        this.seatNumber = seatNumber;
    }

    String getId() {
        return id;
    }

    int getSeatNumber() {
        return seatNumber;
    }

    @Override
    public String toString() {
        return "Seat " + seatNumber + " (" + id + ")";
    }
}

class Customer {
    private final String id;
    private final String name;
    private final String phone;
    private final String email;

    Customer(String id, String name, String phone, String email) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    String getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getPhone() {
        return phone;
    }

    String getEmail() {
        return email;
    }
}
