package ua.foxminded.car_rest_service.repository;

public enum CarType {
    SEDAN("Sedan"),
    SUV("SUV"),
    TRUCK("Truck"),
    COUPE("Coupe"),
    CONVERTIBLE("Convertible"),
    HATCHBACK("Hatchback"),
    VAN("Van"),
    WAGON("Wagon"),
    OTHER("Other");

    private final String carTypeName;

    CarType(String carTypeName) {
        this.carTypeName = carTypeName;
    }

    public String getName() {
        return carTypeName;
    }

}
