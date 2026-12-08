# Sprint 4 – Web Service API

## Issue to create (Work Item 7)

**Title:** Work Item 7. Sprint 4 – Build the REST api functionality into your project
**Assigned to:** DEV  **Process:** DEV assigns to BA for testing once complete.

Details: REST API with get all, get one, delete, add (post) and an appropriate HTTP response code
for invalid post data. Client application to call the service, GraphQL, 4 unit tests (2 for REST),
Swagger, OAuth/JWT secured service, Postman tests.

## Where everything is

| Requirement | Location |
|---|---|
| REST service | `rest/EventService.java` – `/api/EventService/v1/events` (path style from the class example) |
| Validation (400) | `bo/EventApiBO.java` – field annotations + `EventValidationBO` + parent rules |
| Client application | `client/EventApiClient.java` (console, run `main`) and browser page **Other → API Client** (`/apiclient`) |
| GraphQL | `graphql/EventGraphQLController.java`, `resources/graphql/events.graphqls`, UI at `/graphiql` |
| Unit tests | `test/.../rest/EventServiceTest.java` (4 REST tests) + existing `EventValidationBOTest` |
| Swagger | `config/OpenApiConfig.java`, UI at `/swagger-ui.html` (Authorize button for the JWT) |
| OAuth / JWT | `rest/EventSecureService.java` – `/apisecure/EventService/v1/events` (config in existing `SecurityConfig`) |
| Postman | `docs/DayPlanner-Sprint4.postman_collection.json` (import it; tests check the status codes) |

## Endpoints

| Method | Path | Result |
|---|---|---|
| GET | `/api/EventService/v1/events` | 200 list, 204 if none |
| GET | `/api/EventService/v1/events/{id}` | 200, 404 |
| POST | `/api/EventService/v1/events` | 201 created, **400** invalid data `{"status":400,"errors":[...]}` |
| PUT | `/api/EventService/v1/events/{id}` | 200, 400, 404 |
| DELETE | `/api/EventService/v1/events/{id}` | 200, 404, 409 (still has child events) |
| GET | `/apisecure/EventService/v1/events[/{id}]` | needs `Authorization: Bearer <Google ID token>`: 401 without/invalid, 200 with valid |
| POST | `/graphql` | queries `events`, `eventById`, `eventsByName`; mutations `createEvent`, `updateEvent`, `deleteEvent` |

## Getting a JWT for the video

The secured service validates Google ID tokens (same as the class example).
1. Open https://developers.google.com/oauthplayground
2. Enter the scopes `openid email profile`, authorize, then "Exchange authorization code for tokens".
3. Copy the **id_token** value and use it as the bearer token (Swagger *Authorize*, Postman `token` variable, or the client).
4. Tokens last about an hour. Demo the failure case with no token / a made-up token (401).

## Video demo checklist
1. Swagger: get all, get one, post valid, post invalid (400), delete.
2. Secured service in Swagger: fail with no token, succeed after Authorize with the JWT.
3. Postman: run the collection (all tests green).
4. Client application: list, add, delete.
5. GraphiQL: view and add an event.
6. Run the unit tests.

## GraphQL examples
```graphql
{ events { eventId eventName eventStartDate eventStartTime } }

mutation {
  createEvent(input: {eventName: "Dentist", eventType: "Appointment",
    eventStartDate: "2026-12-12", eventEndDate: "2026-12-12",
    eventStartTime: 1400, eventEndTime: 1500}) { eventId eventName }
}
```
