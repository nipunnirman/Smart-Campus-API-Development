# Smart Campus API (JAX-RS Jersey + Tomcat)

This project implements Day 1 and Day 2 of the coursework:
- Day 1: Maven + Jersey setup, JAX-RS application config, discovery endpoint
- Day 2: Room management endpoints with safe deletion business rule

## Tech Stack
- Java 17
- JAX-RS (Jersey)
- Apache Tomcat 10.1+
- In-memory data structures only (no database)

## API Base Path
`/api/v1`

## Implemented Endpoints

### Discovery
- `GET /api/v1`

### Rooms
- `GET /api/v1/rooms`
- `POST /api/v1/rooms`
- `GET /api/v1/rooms/{roomId}`
- `DELETE /api/v1/rooms/{roomId}`

## Build

```bash
mvn clean package
```

WAR output:
- `target/smart-campus-api.war`

## Deploy to Tomcat

1. Copy WAR to Tomcat webapps folder:
```bash
cp target/smart-campus-api.war "$CATALINA_HOME/webapps/"
```

2. Start Tomcat.

3. Access API (default app context is `smart-campus-api`):
- `http://localhost:8080/smart-campus-api/api/v1`

## Quick curl checks

```bash
# 1) Discovery
curl -i http://localhost:8080/smart-campus-api/api/v1

# 2) Create room
curl -i -X POST http://localhost:8080/smart-campus-api/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"LIB-301","name":"Library Quiet Study","capacity":120}'

# 3) List rooms
curl -i http://localhost:8080/smart-campus-api/api/v1/rooms

# 4) Get a room
curl -i http://localhost:8080/smart-campus-api/api/v1/rooms/LIB-301

# 5) Delete a room
curl -i -X DELETE http://localhost:8080/smart-campus-api/api/v1/rooms/LIB-301
```

## Business Rule Implemented
A room cannot be deleted if it has assigned sensors in `sensorIds`.
If attempted, API returns HTTP `409 Conflict` using `RoomNotEmptyExceptionMapper`.

## Notes
- The current implementation is intentionally in-memory to satisfy coursework constraints.
- Sensor resources (Day 3+) will link into the room `sensorIds` list.
