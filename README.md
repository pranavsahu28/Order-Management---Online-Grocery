# Online Grocery Order Management API

A Spring Boot REST API that manages customers, grocery items, and orders. A customer can place many orders, while each order can contain many grocery items and each item can appear in many orders.

## Technology

- Java 17
- Spring Boot 3.3
- Spring Web, Spring Data JPA, Bean Validation
- H2 (default) and optional MySQL
- Maven and JUnit/MockMvc

## Run locally

Prerequisites: Java 17+ and Maven 3.9+.

```bash
mvn spring-boot:run
```

The service starts at `http://localhost:8080`. Data is stored in a local H2 file under `data/`. The H2 console is at `http://localhost:8080/h2-console`; use JDBC URL `jdbc:h2:file:./data/grocerydb`, username `sa`, and a blank password.

To run with MySQL, create/start MySQL and use:

```bash
DB_USERNAME=root DB_PASSWORD=your-password mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

Override `DB_URL` if necessary. Its default is `jdbc:mysql://localhost:3306/grocery_orders?createDatabaseIfNotExist=true`.

## REST endpoints

| Method | Endpoint | Result |
|---|---|---|
| POST | `/api/customers` | Create customer (201) |
| GET | `/api/customers` | List customers (200) |
| GET | `/api/customers/{id}` | Get customer (200) |
| PUT | `/api/customers/{id}` | Replace customer details (200) |
| DELETE | `/api/customers/{id}` | Delete customer (204) |
| POST | `/api/grocery-items` | Create item (201) |
| GET | `/api/grocery-items` | List items (200) |
| GET | `/api/grocery-items/{id}` | Get item (200) |
| PUT | `/api/grocery-items/{id}` | Replace item details (200) |
| DELETE | `/api/grocery-items/{id}` | Delete item (204) |
| POST | `/api/orders` | Create order (201) |
| GET | `/api/orders` | List orders (200) |
| GET | `/api/orders/{id}` | Get order (200) |
| PUT | `/api/orders/{id}` | Replace order details (200) |
| DELETE | `/api/orders/{id}` | Delete order (204) |

## Example requests

Create a customer:

```json
POST /api/customers
{
  "name": "Asha Sharma",
  "email": "asha@example.com",
  "address": "Pune, Maharashtra",
  "phone": "9876543210"
}
```

Create an item:

```json
POST /api/grocery-items
{
  "name": "Rice",
  "category": "Grains",
  "price": 80.50,
  "quantity": 20
}
```

Create an order after creating a customer and at least one item:

```json
POST /api/orders
{
  "customerId": 1,
  "groceryItemIds": [1, 2],
  "orderDate": "2026-07-17T14:30:00"
}
```

`orderDate` is optional and defaults to the current time. `totalPrice` is calculated as the sum of the selected grocery item prices.

## Error responses

- `400 Bad Request`: invalid or missing request fields
- `404 Not Found`: customer, item, or order does not exist
- `409 Conflict`: duplicate email or deletion of a customer/item referenced by an order

Errors use a consistent JSON body containing timestamp, status, error, message, request path, and any field validation errors.

## Tests

```bash
mvn test
```

The integration tests cover customer CRUD, order creation and total calculation, request validation, and missing relationships.
