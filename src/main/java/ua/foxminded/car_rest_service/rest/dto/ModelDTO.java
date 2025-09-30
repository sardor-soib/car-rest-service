package ua.foxminded.car_rest_service.rest.dto;

public record ModelDTO(
        Long id,
        String name,
        Integer year,
        Long manufacturerId
) {

    public static ModelDTO.Builder builder() {
        return new ModelDTO.Builder();
    }

    public static class Builder {
        private Long id;
        private String name;
        private Integer year;
        private Long manufacturerId;

        public ModelDTO.Builder id(Long id) {
            this.id = id;
            return this;
        }

        public ModelDTO.Builder name(String name) {
            this.name = name;
            return this;
        }

        public ModelDTO.Builder year(Integer year) {
            this.year = year;
            return this;
        }

        public ModelDTO.Builder manufacturerId(Long manufacturerId) {
            this.manufacturerId = manufacturerId;
            return this;
        }

        public ModelDTO build() {
            return new ModelDTO(id, name, year, manufacturerId);
        }
    }
}
