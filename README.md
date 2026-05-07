# Split & Settle

A Spring Boot REST API that solves the group expense problem — track shared expenses and calculate the **minimum number of transactions** needed for everyone to settle up.

## The Problem It Solves

5 friends go on a trip. Each person pays for different things. Naively, everyone pays everyone else back → up to 20 transactions. Split & Settle calculates a smarter set of payments: **at most 4 transactions** to clear all debts.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Database | PostgreSQL (H2 for testing) |
| ORM | Spring Data JPA / Hibernate |
| Testing | JUnit 5 + Mockito |
| Build | Maven |

---

## Project Structure

```
src/main/java/com/splitsettle/
├── model/              ← JPA entities (User, Group, Expense, ExpenseSplit, Settlement)
├── repository/         ← Spring Data JPA repositories (database access)
├── service/            ← Business logic
│   ├── DebtSimplificationService.java   ← THE CORE ALGORITHM
│   ├── ExpenseService.java
│   ├── GroupService.java
│   └── UserService.java
├── controller/         ← REST API endpoints
├── dto/                ← Request/Response objects
└── exception/          ← Error handling
```

---

## Setup & Run

### Prerequisites
- Java 17+
- PostgreSQL running locally
- Maven

### 1. Create the database
```sql
CREATE DATABASE splitsettle;
```

### 2. Update credentials
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 3. Run
```bash
./mvnw spring-boot:run
```

### 4. Run tests
```bash
./mvnw test
```

---

## API Endpoints

### Users
```
POST   /api/users              Create a user
GET    /api/users/{id}         Get user by ID
GET    /api/users              List all users
```

### Groups
```
POST   /api/groups                    Create a group
GET    /api/groups/{id}               Get group
GET    /api/groups?userId=1           Get groups for a user
POST   /api/groups/{id}/members/{uid} Add member to group
GET    /api/groups/{id}/settle        ← GET SETTLEMENT PLAN
```

### Expenses
```
POST   /api/expenses           Log an expense
GET    /api/expenses?groupId=1 List group expenses
```

---

## Example Usage

**Create users:**
```json
POST /api/users
{ "name": "Rahul", "email": "rahul@email.com" }
```

**Create a group:**
```json
POST /api/groups
{ "name": "Goa Trip", "memberIds": [1, 2, 3] }
```

**Log an expense (split equally by default):**
```json
POST /api/expenses
{
  "description": "Hotel",
  "amount": 1200.00,
  "groupId": 1,
  "paidByUserId": 1
}
```

**Get the settlement plan:**
```
GET /api/groups/1/settle

Response:
{
  "totalTransactionsNeeded": 2,
  "payments": [
    { "fromUserName": "Priya", "toUserName": "Rahul", "amount": 300.00 },
    { "fromUserName": "Arjun", "toUserName": "Rahul", "amount": 100.00 }
  ]
}
```

---

## The Algorithm (Interview Talking Point)

The `DebtSimplificationService` uses a **greedy net balance reduction** algorithm:

1. Calculate each person's **net balance** = total paid − total owed
2. Separate into creditors (net > 0) and debtors (net < 0)
3. Use priority queues to always match the **largest debtor with the largest creditor**
4. One payment clears at least one person's balance completely
5. Repeat until all balances are zero

**Complexity:** O(N log N) where N = number of group members

**Why it's optimal:** For N people, we need at most N−1 transactions (instead of N×(N−1)/2 in the naive case).

This is the same algorithm used by **Splitwise**.
