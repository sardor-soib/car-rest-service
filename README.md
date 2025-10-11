# Car REST Service

A Spring Boot application for managing a car catalog: cars, manufacturers, and models.

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.6+
- PostgreSQL (or use embedded H2 for testing)

### Build

```sh
mvn clean compile
```

### Run

```sh
mvn spring-boot:run
```

The application will start at http://localhost:8080

### Test

```sh
mvn test
```


### Running with Docker Compose

You can run the application using Docker Compose. This will build the Docker image and start the app on port 8080.
```sh
docker compose up --build
```
The app will be available at http://localhost:8080

> **Note:** "docker compose up" runs app from the pre-built image. Use "--build" to rebuild the image.

## Test Data

On first startup, the application automatically loads test data for testing purposes:

- Sample manufacturer: `Manufacturer(null, "manufacturer", "country")`
- Sample model: `Model(null, "model", 1970, manufacturer)`
- Sample car: `Car(null, "serial", 1970, "color", 1000, CarType.OTHER, model)`

> **Note:** Test data is loaded only if the database is empty (see TestDataLoader).

## Features

- **Car Management:** Create, update, delete, and search cars by parameters (manufacturer, model, year, color, type,
  etc.)
- **Manufacturer Management:** CRUD for manufacturers
- **Model Management:** CRUD for car models
- **Validation:** Strict input validation via annotations and centralized error handling
- **Security:** JWT support, role-based access control (e.g., write:cars, write:manufacturers)
- **Proxy Support:** The app can be configured to use an HTTP proxy for outgoing requests. Proxy settings are read from
  environment variables (e.g., `HTTP_PROXY`, `HTTPS_PROXY`).

## How to get a JWT token for testing

To test protected endpoints, you can get a JWT token from Auth0 using the Client Credentials flow:

```sh
curl --request POST \
  --url https://dev-ruik4gzrk5x137ze.eu.auth0.com/oauth/token \
  --header 'Content-Type: application/json' \
  --data '{
    "client_id": "uWFLa4tMlUebE4EIYzMRVGDKjql1Pn8i",
    "client_secret": "mY-u0QOSNLZOsUR2bxoMzKrVHdHBh6NQlynOeSYnSUl9zrYHs9zsoE2U3IDIqP8Q",
    "audience": "https://localhost:8080/",
    "grant_type": "client_credentials"
  }'
```

The response will contain an `access_token` (your JWT). Use it in the `Authorization: Bearer <token>` header for all
protected API requests.

Once you have the JWT token, use it in the `Authorization: Bearer <token>` header for all protected API requests.

## API Usage Examples

### Using curl

**Create a car:**

```sh
curl -X POST "http://localhost:8080/api/v1/cars" \
  -H "Authorization: Bearer <your_jwt_token>" \
  -H "Content-Type: application/json" \
  -d '{
    "serial": "serial123",
    "year": 2022,
    "color": "Red",
    "mileage": 10000,
    "modelId": 1,
    "manufacturerId": 1,
    "type": "SEDAN"
  }'
```

**Get all cars:**

```sh
curl "http://localhost:8080/api/v1/cars/search?manufacturer=Toyota"
```

### Using Postman

- Import the OpenAPI/Swagger spec (if available) or use the endpoints above.
- Set the `Authorization` header to `Bearer <your_jwt_token>` for protected endpoints.
- Use the request body examples as shown above.

## Proxy Support

- The application supports HTTP/HTTPS proxy for outgoing requests (e.g., for Auth0/JWT validation).
- Proxy settings are configured only via command-line parameters, not in application.yaml or environment variables.
- You can set the following parameters as command-line arguments when starting the application:
    - `-Dproxy.http.host=your-proxy-host`
    - `-Dproxy.http.port=port`
    - `-Dproxy.https.host=your-proxy-host`
    - `-Dproxy.https.port=port`
    - `-Dproxy.username=your-proxy-username` (if authentication is required)
    - `-Dproxy.password=your-proxy-password` (if authentication is required)
- Example:

```sh
mvn spring-boot:run -Dproxy.http.host=your-proxy-host -Dproxy.http.port=port -Dproxy.username=your-proxy-username -Dproxy.password=your-proxy-password
```

- The proxy settings will be picked up automatically from the command-line parameters.

## Notes

- For testing, used embedded H2 database (default for test profile).
- All test data is loaded automatically on first run if the database is empty.
- For authorization, use JWT tokens with the required scopes (see tests for examples).
