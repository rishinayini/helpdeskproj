#!/usr/bin/env bash
# Builds one jar containing the React app and the Spring Boot API, ready to upload to Elastic Beanstalk.
# Needs Java 21, Node.js 20+ and the local PostgreSQL database (the tests use it).
set -euo pipefail
cd "$(dirname "$0")/.."

(cd frontend && npm ci && npm run build)
(cd backend && ./mvnw clean package -Prelease)

echo "Built: backend/target/helpdesk-backend-0.0.1-SNAPSHOT.jar"
