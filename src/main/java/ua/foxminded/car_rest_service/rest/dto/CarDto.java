package ua.foxminded.car_rest_service.rest.dto;

public record CarDto(
        Long id,
        String serial,
        String year,
        String color,
        Integer mileage,
        Long modelId,
        String category
) {

    public static CarDto.Builder builder() {
        return new CarDto.Builder();
    }

    public static class Builder {
        private Long id;
        private String serial;
        private String year;
        private String color;
        private Integer mileage;
        private Long modelId;
        private String category;

        public CarDto.Builder id(Long id) {
            this.id = id;
            return this;
        }

        public CarDto.Builder serial(String serial) {
            this.serial = serial;
            return this;
        }

        public CarDto.Builder year(String year) {
            this.year = year;
            return this;
        }

        public CarDto.Builder color(String color) {
            this.color = color;
            return this;
        }

        public CarDto.Builder mileage(Integer mileage) {
            this.mileage = mileage;
            return this;
        }

        public CarDto.Builder modelId(Long modelId) {
            this.modelId = modelId;
            return this;
        }

        public CarDto.Builder category(String category) {
            this.category = category;
            return this;
        }

        public CarDto build() {
            return new CarDto(id, serial, year, color, mileage, modelId, category);
        }
    }
}
