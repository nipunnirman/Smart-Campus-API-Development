# 5-Day Execution Plan - Smart Campus JAX-RS Coursework

R.M.Nipun Nirman
UOW - w2151918
IIT - 20241764
Module - Client Server Architecture

This plan is designed for your exact coursework constraints:
- JAX-RS (Jersey) only
- Servlet container: Tomcat
- In-memory data structures only (`HashMap`, `ArrayList`), no database
- Testing with Postman
- Public GitHub repo with steady daily commits

## Suggested Daily Rhythm (Light and Consistent)
- 45-90 minutes coding
- 20-30 minutes testing in Postman
- 10-15 minutes commit + short notes in README progress section

Use one branch (or `main` directly if you prefer) but commit frequently with clear messages.

---

## Day 1 - Project Setup + API Discovery (Part 1)

### Goal
Complete **Part 1 (10 marks)** and have a running `/api/v1` discovery endpoint on Tomcat.

### Tasks
1. Convert project to Maven web app structure:
   - Add `pom.xml`
   - Add dependencies for Jersey + JSON support + Servlet API
   - Ensure packaging is `war`
2. Create JAX-RS configuration:
   - `ApplicationConfig` extends `Application`
   - Add `@ApplicationPath("/api/v1")`
3. Implement root discovery endpoint:
   - `GET /api/v1`
   - Return JSON with version, admin contact, and links to core collections (`/rooms`, `/sensors`)
4. Tomcat deployment check:
   - Build WAR
   - Deploy to Tomcat
   - Verify endpoint in browser or Postman
5. Start README skeleton:
   - Project overview
   - Build/run instructions (first draft)

### Postman checks
- `GET /api/v1` returns `200` and correct JSON metadata

### Commits (example)
- `chore: setup maven jersey project for tomcat deployment`
- `feat: add jax-rs application config with /api/v1 base path`
- `feat: implement api discovery endpoint`
- `docs: add initial readme with setup instructions`

### End-of-day output
- Running base API
- Part 1 practically done (coding side)

---

## Day 2 - Room Management (Part 2)

### Goal
Finish **Room resource CRUD subset** + business safety deletion rule.

### Tasks
1. Create POJO `Room`:
   - `id`, `name`, `capacity`, `sensorIds`
   - Constructors/getters/setters
2. Create in-memory store/service:
   - `Map<String, Room>`
3. Implement `RoomResource` (`/rooms`):
   - `GET /rooms` list all rooms
   - `POST /rooms` create room
   - `GET /rooms/{roomId}` get one room
   - `DELETE /rooms/{roomId}` with rule: cannot delete if `sensorIds` not empty
4. Define error model object (reusable JSON error payload)
5. Add basic response codes:
   - 200, 201, 404, 409 (409 mapper can be wired on Day 4/5, but keep logic ready)

### Postman checks
- Create 2-3 rooms
- Fetch all rooms
- Fetch single room
- Attempt delete on room with sensor IDs -> blocked

### Commits (example)
- `feat: add room model and in-memory room repository`
- `feat: implement room resource endpoints`
- `feat: enforce room deletion safety when sensors exist`
- `test: add postman collection for room endpoints`

### End-of-day output
- Part 2 coding mostly complete

---

## Day 3 - Sensor Operations + Filtering (Part 3)

### Goal
Complete **sensor registration, room linking validation, and query filtering**.

### Tasks
1. Create POJO `Sensor`:
   - `id`, `type`, `status`, `currentValue`, `roomId`
2. Add in-memory sensor store:
   - `Map<String, Sensor>`
3. Implement `SensorResource` (`/sensors`):
   - `POST /sensors` validates `roomId` exists
   - On success, add sensor and append sensor ID to room's `sensorIds`
   - `GET /sensors` all sensors
   - `GET /sensors?type=CO2` filtered by query param
4. Ensure content type behavior:
   - `@Consumes(MediaType.APPLICATION_JSON)` on POST
5. Add/update README with request body examples

### Postman checks
- Create valid sensor (room exists) -> 201
- Create invalid sensor (room missing) -> expect 422/400 once mapper is added
- Get all sensors
- Filter by `type`

### Commits (example)
- `feat: add sensor model and in-memory sensor store`
- `feat: implement sensor creation with room existence validation`
- `feat: implement sensor list filtering via query param type`
- `docs: add sensor endpoint examples to readme`

### End-of-day output
- Part 3 complete and testable

---

## Day 4 - Sub-Resources for Readings (Part 4)

### Goal
Implement nested reading history and parent sensor value sync.

### Tasks
1. Create POJO `SensorReading`:
   - `id`, `timestamp`, `value`
2. Create reading store:
   - `Map<String, List<SensorReading>>` keyed by sensor ID
3. In `SensorResource`, add sub-resource locator:
   - `@Path("{sensorId}/readings")`
   - returns `SensorReadingResource(sensorId, stores...)`
4. Implement `SensorReadingResource`:
   - `GET /` -> list readings for that sensor
   - `POST /` -> add reading
5. Side effect requirement:
   - On successful reading POST, update parent `Sensor.currentValue`
6. Add maintenance-state rule groundwork:
   - If sensor status is `MAINTENANCE`, block reading POST (mapped fully Day 5)

### Postman checks
- Add reading to active sensor
- Retrieve reading history
- Confirm sensor `currentValue` changes after reading POST

### Commits (example)
- `feat: add sensor reading model and in-memory history store`
- `feat: add sub-resource locator for sensor readings`
- `feat: implement reading history get/post and sensor current value sync`
- `test: extend postman tests for nested reading endpoints`

### End-of-day output
- Part 4 complete

---

## Day 5 - Exception Mappers + Logging + Final Submission Assets (Part 5)

### Goal
Finish **Part 5 (30 marks)** and final submission quality.

### Tasks
1. Custom exceptions:
   - `RoomNotEmptyException`
   - `LinkedResourceNotFoundException`
   - `SensorUnavailableException`
2. Exception mappers:
   - 409 mapper for room delete conflict
   - 422 (or 400) mapper for invalid linked room in sensor creation
   - 403 mapper for maintenance sensor reading rejection
   - catch-all `ExceptionMapper<Throwable>` for generic 500
3. Global request/response logging filter:
   - `ContainerRequestFilter` logs method + URI
   - `ContainerResponseFilter` logs final status code
4. Harden API responses:
   - Ensure no stack traces leak
   - Standardized JSON error body format
5. Finalize README for submission:
   - Clear build + run steps
   - At least 5 `curl` commands
   - Answers to coursework questions (report content in README)
6. Video prep checklist (max 10 mins):
   - Demo all major endpoints in Postman
   - Show error handling scenarios
   - Speak clearly, camera + mic check

### Postman checks
- 409 on deleting non-empty room
- 422/400 on creating sensor with bad room reference
- 403 on reading POST to maintenance sensor
- 500 fallback returns safe generic JSON
- Logs appear for every request/response

### Commits (example)
- `feat: add custom exceptions and exception mappers`
- `feat: add global request and response logging filter`
- `refactor: standardize api error responses`
- `docs: finalize readme with report answers and curl commands`
- `chore: final postman verification before submission`

### End-of-day output
- Part 5 complete
- README + GitHub ready
- Postman-tested API ready for video recording

---

## Minimal File/Package Structure (Recommended)

```text
src/main/java/
  com.smartcampus.api/
    config/
      ApplicationConfig.java
    model/
      Room.java
      Sensor.java
      SensorReading.java
      ApiError.java
    store/
      InMemoryStore.java
    resource/
      DiscoveryResource.java
      RoomResource.java
      SensorResource.java
      SensorReadingResource.java
    exception/
      RoomNotEmptyException.java
      LinkedResourceNotFoundException.java
      SensorUnavailableException.java
    mapper/
      RoomNotEmptyExceptionMapper.java
      LinkedResourceNotFoundExceptionMapper.java
      SensorUnavailableExceptionMapper.java
      GenericExceptionMapper.java
    filter/
      ApiLoggingFilter.java
```

---

## Daily Commit Rules (So GitHub Activity Looks Strong)

- Minimum 3 commits per day
- Keep commit scope small and meaningful
- After each successful endpoint or mapper, commit immediately
- Message style:
  - `feat:` new endpoint/feature
  - `fix:` bug fix
  - `docs:` README/report updates
  - `test:` Postman collection updates
  - `chore:` setup/build configs

---

## Final 24-Hour Checklist (Before Deadline)

1. Clean pull/build from scratch works.
2. Tomcat deployment instructions are accurate.
3. All required endpoints return expected status codes.
4. Error responses are JSON and safe.
5. README includes report answers + curl samples.
6. Public GitHub repo accessible.
7. Video recorded and uploaded correctly to Blackboard link.

---

## Important Constraints (Do Not Violate)

- Do not use Spring Boot.
- Do not use any SQL/NoSQL database.
- Do not submit ZIP instead of GitHub link.
- Keep everything JAX-RS + Jersey + Tomcat + in-memory collections.

This plan keeps the work steady, simple, and commit-friendly so you can finish confidently within 5 days.
