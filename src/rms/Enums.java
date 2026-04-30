package rms;

enum AccountStatus {
    ACTIVE,
    INACTIVE
}

enum TableStatus {
    AVAILABLE,
    RESERVED,
    OCCUPIED
}

enum ReservationStatus {
    REQUESTED,
    CONFIRMED,
    CHECKED_IN,
    CANCELLED,
    COMPLETED
}

enum OrderStatus {
    OPEN,
    IN_PREPARATION,
    READY,
    SERVED,
    CLOSED
}

enum PaymentMethod {
    CASH,
    CREDIT_CARD,
    CHECK
}

enum PaymentStatus {
    PENDING,
    PAID,
    FAILED
}
