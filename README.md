# Customer Rewards Program

Spring Boot REST API that calculates reward points earned by customers based on their purchase history.

## Reward Rules

- No points for purchases up to $50
- 1 point per dollar spent between $50 and $100
- 2 points per dollar spent above $100

A $120 purchase earns 90 points: 1×$50 (the $50–$100 range) + 2×$20 (the $20 above $100).

## Running the App

Requires JDK 21 and Maven.

```bash
mvn spring-boot:run
```

Starts on `http://localhost:8080`.

Swagger UI: `http://localhost:8080/swagger-ui.html`

H2 console: `http://localhost:8080/h2-console` — JDBC URL `jdbc:h2:mem:rewardsdb`, username `sa`, no password.

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/rewards` | All customers |
| GET | `/api/rewards?startDate=yyyy-MM-dd&endDate=yyyy-MM-dd` | All customers, filtered by date |
| GET | `/api/rewards/customer/{customerId}` | Single customer |
| GET | `/api/rewards/customer/{customerId}?startDate=yyyy-MM-dd&endDate=yyyy-MM-dd` | Single customer, filtered by date |

`startDate` and `endDate` must be supplied together or not at all.

## Sample Response

```json
{
  "customerId": 1,
  "customerName": "Peter Parker",
  "monthlyRewards": {
    "2026-01": 340,
    "2026-02": 144,
    "2026-03": 50
  },
  "totalRewards": 534
}
```

## Tests

```bash
mvn test
```
