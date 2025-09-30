package ua.foxminded.car_rest_service.rest.dto;

public record CarDTO(
        Long id,
        String serial,
        Integer year,
        String color,
        Integer mileage,
        Long modelId,
        Long manufacturerId,
        String type
) {

    public static CarDTO.Builder builder() {
        return new CarDTO.Builder();
    }

    public static class Builder {
        private Long id;
        private String serial;
        private Integer year;
        private String color;
        private Integer mileage;
        private Long modelId;
        private Long manufacturerId;
        private String type;

        public CarDTO.Builder id(Long id) {
            this.id = id;
            return this;
        }

        public CarDTO.Builder serial(String serial) {
            this.serial = serial;
            return this;
        }

        public CarDTO.Builder year(Integer year) {
            this.year = year;
            return this;
        }

        public CarDTO.Builder color(String color) {
            this.color = color;
            return this;
        }

        public CarDTO.Builder mileage(Integer mileage) {
            this.mileage = mileage;
            return this;
        }

        public CarDTO.Builder modelId(Long modelId) {
            this.modelId = modelId;
            return this;
        }

        public CarDTO.Builder manufacturerId(Long manufacturerId) {
            this.manufacturerId = manufacturerId;
            return this;
        }

        public CarDTO.Builder type(String type) {
            this.type = type;
            return this;
        }

        public CarDTO build() {
            return new CarDTO(id, serial, year, color, mileage, modelId, manufacturerId, type);
        }
    }
}
