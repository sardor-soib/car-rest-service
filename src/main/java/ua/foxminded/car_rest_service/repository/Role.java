package ua.foxminded.car_rest_service.repository;

public enum Role {
    USER("ROLE_USER"),
    ADMIN("ROLE_sADMIN");

    private final String roleName;

    Role(String roleName) {
        this.roleName = roleName;
    }

    public String getName() {
        return roleName;
    }

}
