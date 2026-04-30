package rms;

abstract class Account {
    private final String id;
    private final String name;
    private final String email;
    private AccountStatus status = AccountStatus.ACTIVE;

    Account(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    String getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getEmail() {
        return email;
    }

    AccountStatus getStatus() {
        return status;
    }

    void deactivate() {
        status = AccountStatus.INACTIVE;
    }

    void requireActive() {
        if (status != AccountStatus.ACTIVE) {
            throw new RestaurantException(getName() + " is inactive.");
        }
    }

    abstract String getRole();

    @Override
    public String toString() {
        return getRole() + " " + id + " - " + name + " (" + status + ")";
    }
}

class Receptionist extends Account {
    Receptionist(String id, String name, String email) {
        super(id, name, email);
    }

    @Override
    String getRole() {
        return "Receptionist";
    }
}

class Waiter extends Account {
    Waiter(String id, String name, String email) {
        super(id, name, email);
    }

    @Override
    String getRole() {
        return "Waiter";
    }
}

class Manager extends Account {
    Manager(String id, String name, String email) {
        super(id, name, email);
    }

    @Override
    String getRole() {
        return "Manager";
    }
}

class Chef extends Account {
    Chef(String id, String name, String email) {
        super(id, name, email);
    }

    @Override
    String getRole() {
        return "Chef";
    }
}

class Cashier extends Account {
    Cashier(String id, String name, String email) {
        super(id, name, email);
    }

    @Override
    String getRole() {
        return "Cashier";
    }
}
