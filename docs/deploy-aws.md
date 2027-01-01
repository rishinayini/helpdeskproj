# Deploying to AWS

One jar (React + Spring Boot) runs on Elastic Beanstalk and stores its data in Aurora DSQL, both in `us-east-2`.

## Build

```bash
./scripts/build-release.sh
```

Needs Java 21, Node.js 20+ and the local database, because the tests use it.
Upload `backend/target/helpdesk-backend-0.0.1-SNAPSHOT.jar`.

## Elastic Beanstalk settings

- Platform: Java (Corretto 21), single instance, `t4g.micro`
- The instance's IAM role needs `dsql:DbConnectAdmin` on the DSQL cluster. There is no database password.

| Environment property | Value |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `dsql` |
| `SERVER_PORT` | `5000` (where Beanstalk sends traffic) |
| `DSQL_ENDPOINT` | `<cluster-id>.dsql.us-east-2.on.aws` |
| `APP_PASSWORD` | the shared site password, stored in Secrets Manager |
| `TZ` | `America/Chicago`, or ticket times are saved in UTC and shown hours off |

Sign in to the site as `helpdesk` with that password. Put CloudFront in front for HTTPS before sharing the
link: over plain HTTP the password can be read by others on the network.

## What the `dsql` profile changes

- `schema-dsql.sql` creates the tables. **If you change an `@Entity`, change that file too**; existing tables
  also need an `ALTER TABLE`, because the script only creates missing ones.
- `DsqlRetryAspect` retries a save, up to 5 tries, when people change the same row at once. If all fail, the API returns 409.
- The app won't start without `APP_PASSWORD`.
