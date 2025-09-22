package ua.foxminded.car_rest_service.rest.dto;

public record UserDTO(
        Long id,
        String username,
        String password,
        String role
) {

    public static UserDTO.Builder builder() {
        return new UserDTO.Builder();
    }

    public static class Builder {
        private Long id;
        private String username;
        private String password;
        private String role;

        public UserDTO.Builder id(Long id) {
            this.id = id;
            return this;
        }

        public UserDTO.Builder username(String username) {
            this.username = username;
            return this;
        }

        public UserDTO.Builder password(String password) {
            this.password = password;
            return this;
        }

        public UserDTO.Builder role(String role) {
            this.role = role;
            return this;
        }

        public UserDTO build() {
            return new UserDTO(id, username, password, role);
        }
    }
}
