# Sprint 5 – Project Finalization

## Issue to create (Work Item 8)

**Title:** Work Item 8. Sprint 5 – Project is reviewed and tested
**Assigned to:** DEV  **Process:** DEV assigns to BA for testing once complete, then to the instructor
to show the project is ready for grading.

## Where everything is

| Requirement | Location |
|---|---|
| Search by a field other than the id | `repositories/EventRepository.java` – `findByEventNameContainingIgnoreCaseOrEventTypeContainingIgnoreCase`, used by `EventController.list` and the search box on **Events → View** (`/events?search=...`). The DataTables search box also filters the table in the browser. |
| Add/list formatting | `templates/events/list.html`, `templates/events/form.html`, Sprint 5 section of `static/css/styles.css` |
| Business validation (not Spring validation) | `bo/EventValidationBO.java` – end date not before start date, end time not before start time on the same day, minutes 00-59, real calendar dates.<br/>`bo/EventApiBO.validateParent` – a day planner (child) event must be within its parent event's dates; a parent's dates can't be changed to leave out its child events; the parent must exist and be a top-level event. Used by the web form, REST and GraphQL. |
| Unit tests for the calculation | `test/.../bo/EventCalculationBOTest.java` – event distance, sorting, count |
| Unit tests for the API | `test/.../rest/EventServiceTest.java` |
| Business rule tests | `test/.../bo/EventApiBOTest.java`, `test/.../bo/EventValidationBOTest.java` |
| Controllers to CIS standards | `EventController`, `CalendarController`, `EventReportController`, `rest/EventService` – Javadocs with `@param`, `@return`, `@author`, `@since` |

## Demo checklist (video or in class)
1. Home page: upcoming events with distance, events-per-month chart.
2. Calendar: change month, hover an event (distance), click it to open the day planner page.
3. Day planner: add a day planner event; try one outside the parent's dates to show the business rule.
4. Events list: search by name or type; add, edit and delete an event; show validation messages.
5. Report: run Events by Month, show the chart and the file saved in `c:\cis2232\`.
6. Sprint 4 items: Swagger, Postman, secured service with JWT, API client, GraphiQL.
7. Run the unit tests.
