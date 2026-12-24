# API documentation

Live docs: http://localhost:8080/swagger-ui.html

| Method | Endpoint | Purpose | Success |
|---|---|---|---|
| POST | /api/users | Create user | 201 |
| GET | /api/users | List users | 200 |
| GET | /api/users/{id} | Get user | 200 |
| PUT | /api/users/{id} | Update user | 200 |
| POST | /api/tickets | Create ticket | 201 |
| GET | /api/tickets | List tickets (filters below) | 200 |
| GET | /api/tickets/{id} | Get ticket | 200 |
| PUT | /api/tickets/{id} | Update ticket | 200 |
| PATCH | /api/tickets/{id}/assign | Assign agent | 200 |
| PATCH | /api/tickets/{id}/status | Change status | 200 |
| POST | /api/tickets/{id}/comments | Add comment | 201 |
| GET | /api/tickets/{id}/comments | List comments | 200 |
| GET | /api/dashboard/summary | Ticket counts | 200 |

## Allowed values
- Role: `EMPLOYEE`, `SUPPORT_AGENT`, `ADMIN`
- Priority: `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`
- Status: `OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`

## Listing tickets
Optional parameters: `status`, `priority`, `assignedTo`, `createdBy`, `search` (title), `page` (starts at 0), `size`, `sort`.

`GET /api/tickets?status=OPEN&priority=HIGH&page=0&size=10&sort=createdAt,desc`

The response contains `content`, `page`, `size`, `totalElements` and `totalPages`.

## Example request bodies
- Create user: `{ "name": "Alice", "email": "alice@example.com", "role": "EMPLOYEE" }`
- Create ticket: `{ "title": "Unable to access email", "description": "Login fails", "priority": "HIGH", "createdBy": 1 }`
- Update ticket: `{ "title": "Unable to access email", "description": "Still failing", "priority": "CRITICAL" }`
- Assign: `{ "assignedTo": 3 }`
- Status: `{ "status": "IN_PROGRESS" }`
- Comment: `{ "userId": 3, "comment": "Looking into it" }`

## Business rules
- New tickets start as `OPEN`.
- Only a `SUPPORT_AGENT` can be assigned to a ticket.
- Status moves one step at a time: `OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`.
- A ticket must be assigned before it can be `IN_PROGRESS`.
- `CLOSED` tickets can't be changed or commented on.

## Errors
400 = invalid input or broken business rule, 404 = not found, 409 = email already in use.

```json
{
  "timestamp": "2026-12-22T13:24:47",
  "status": 404,
  "error": "Not Found",
  "message": "Ticket 999 not found",
  "path": "/api/tickets/999",
  "fieldErrors": null
}
```