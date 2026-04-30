package rms;

import java.math.BigDecimal;

class RestaurantSeeder {
    private RestaurantSeeder() {
    }

    static RestaurantManagementSystem createDemoSystem() {
        Restaurant restaurant = new Restaurant("OOP Bistro");
        RestaurantManagementSystem system = new RestaurantManagementSystem(restaurant);

        Branch central = new Branch("BR1", "Central Branch", "Amir Temur Avenue 10");
        Branch garden = new Branch("BR2", "Garden Branch", "Navoi Street 25");
        restaurant.addBranch(central);
        restaurant.addBranch(garden);

        addMenu(central);
        addMenu(garden);
        addTables(central, "C");
        addTables(garden, "G");

        addEmployee(restaurant, central, new Receptionist("E1", "Dorin Kahi", "dorinkahi@example.com"));
        addEmployee(restaurant, central, new Waiter("E2", "Elbek Damirov", "elbekdamirov@example.com"));
        addEmployee(restaurant, central, new Manager("E3", "Ismoil Mirzo", "ismoilmirzouz@gmail.com"));
        addEmployee(restaurant, central, new Chef("E4", "Amirxon Asadov", "asadovamirxon0612@gmail.com"));
        addEmployee(restaurant, central, new Cashier("E5", "Shockz Cashier", "shockz89@example.com"));

        addEmployee(restaurant, garden, new Receptionist("E6", "Garden Reception", "garden.reception@example.com"));
        addEmployee(restaurant, garden, new Waiter("E7", "Garden Waiter", "garden.waiter@example.com"));

        return system;
    }

    private static void addMenu(Branch branch) {
        MenuSection starters = new MenuSection("Starters");
        starters.addItem(new MenuItem("M1", "Tomato Soup", "Warm tomato soup with basil", new BigDecimal("4.50")));
        starters.addItem(new MenuItem("M2", "Greek Salad", "Fresh salad with feta cheese", new BigDecimal("5.20")));

        MenuSection mains = new MenuSection("Main Courses");
        mains.addItem(new MenuItem("M3", "Grilled Chicken", "Chicken with rice and vegetables", new BigDecimal("10.90")));
        mains.addItem(new MenuItem("M4", "Pasta Alfredo", "Creamy pasta with parmesan", new BigDecimal("8.75")));

        MenuSection drinks = new MenuSection("Drinks");
        drinks.addItem(new MenuItem("M5", "Fresh Juice", "Seasonal fruit juice", new BigDecimal("3.10")));
        drinks.addItem(new MenuItem("M6", "Tea", "Black or green tea", new BigDecimal("1.50")));

        branch.getMenu().addSection(starters);
        branch.getMenu().addSection(mains);
        branch.getMenu().addSection(drinks);
    }

    private static void addTables(Branch branch, String prefix) {
        branch.addTable(new DiningTable(prefix + "T1", 2));
        branch.addTable(new DiningTable(prefix + "T2", 4));
        branch.addTable(new DiningTable(prefix + "T3", 4));
        branch.addTable(new DiningTable(prefix + "T4", 6));
    }

    private static void addEmployee(Restaurant restaurant, Branch branch, Account account) {
        restaurant.registerEmployee(account);
        branch.addEmployee(account);
    }
}
