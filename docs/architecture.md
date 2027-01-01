# Architecture

Mini Helpdesk is a React frontend and a Spring Boot REST API with a PostgreSQL database. The frontend calls the API over HTTP.

## Request flow

```
React UI → Axios → Controller → Service → Repository → JPA/Hibernate → PostgreSQL
```

The response comes back through the same layers and is sent to the browser as JSON.

Example: `PATCH /api/tickets/1/status` with the body `{ "status": "IN_PROGRESS" }`

1. `TicketController` receives the request. Spring reads the id from the URL, turns the JSON into a `StatusRequest`, and `@Valid` checks that a status was sent.
2. `TicketService.changeStatus` loads the ticket and checks the business rules.
3. `TicketRepository` saves the ticket. Hibernate generates the SQL `UPDATE`, and PostgreSQL stores the change.
4. The service converts the `Ticket` entity to a `TicketResponse`, and Spring returns it as JSON with status 200.

If a check fails, an exception is thrown and `GlobalExceptionHandler` turns it into a JSON error: 404 if the ticket doesn't exist, or 400 if a rule is broken.

## Packages

All packages are inside `com.company.helpdesk`.

| Package | Purpose |
|---|---|
| `controller` | Defines the API endpoints. Contains no business rules. |
| `service` | Contains the business rules and transactions. |
| `repo` | Reads from and writes to the database using Spring Data JPA. |
| `entity` | Java classes that map to database tables. |
| `dto` | The shapes of request and response JSON, so entities are never exposed directly. |
| `enums` | The fixed values for role, status and priority. |
| `exception` | Custom exceptions and the global error handler. |

## Frontend

The React code is in `frontend/src`.

| Folder | Purpose |
|---|---|
| `pages` | One component for each screen: dashboard, tickets, ticket details, new ticket and users. |
| `components` | Smaller parts used by the pages, such as the ticket table and comments. |
| `context` | Shares the user list and the selected user with every component. |
| `api` | The Axios client that sends requests to the backend. |

During development, Vite forwards `/api` requests to Spring Boot on port 8080.

## Database

| Table | Stores | Links to |
|---|---|---|
| `users` | Employees, support agents and admins | None |
| `tickets` | Reported issues | `created_by` and `assigned_to` → `users` |
| `ticket_comments` | Comments on tickets | `ticket_id` → `tickets`, `user_id` → `users` |

One user can create many tickets, one agent can be assigned many tickets, and one ticket can have many comments. `assigned_to` is empty until an agent is assigned.

Hibernate creates and updates the tables from the entity classes (`ddl-auto=update`). This is convenient for learning, but a production system would use migrations.

## Business rules

- New tickets start as `OPEN`.
- Only a `SUPPORT_AGENT` can be assigned to a ticket.
- Status moves one step at a time: `OPEN` → `IN_PROGRESS` → `RESOLVED` → `CLOSED`.
- A ticket must be assigned before it can be `IN_PROGRESS`.
- `CLOSED` tickets can't be changed or commented on.
- Each user's email must be unique.

There are no user accounts. This is a learning prototype, so the API does not check who is making a request. The deployed site has one shared password (see [deploy-aws.md](deploy-aws.md)).
