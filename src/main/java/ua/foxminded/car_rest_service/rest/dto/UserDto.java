package ua.foxminded.car_rest_service.rest.dto;

public record UserDto(
        Long id,
        String username,
        String password,
        String role
) {

    public static UserDto.Builder builder() {
        return new UserDto.Builder();
    }

    public static class Builder {
        private Long id;
        private String username;
        private String password;
        private String role;

        public UserDto.Builder id(Long id) {
            this.id = id;
            return this;
        }

        public UserDto.Builder username(String username) {
            this.username = username;
            return this;
        }

        public UserDto.Builder password(String password) {
            this.password = password;
            return this;
        }

        public UserDto.Builder role(String role) {
            this.role = role;
            return this;
        }

        public UserDto build() {
            return new UserDto(id, username, password, role);
        }
    }
}
