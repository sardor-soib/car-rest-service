package ua.foxminded.car_rest_service.rest.dto;


public record ManufacturerDTO(
        Long id,
        String name,
        String country
) {

    public static ManufacturerDTO.Builder builder() {
        return new ManufacturerDTO.Builder();
    }

    public static class Builder {
        private Long id;
        private String name;
        private String country;

        public ManufacturerDTO.Builder id(Long id) {
            this.id = id;
            return this;
        }

        public ManufacturerDTO.Builder name(String name) {
            this.name = name;
            return this;
        }

        public ManufacturerDTO.Builder country(String country) {
            this.country = country;
            return this;
        }

        public ManufacturerDTO build() {
            return new ManufacturerDTO(id, name, country);
        }
    }
}
