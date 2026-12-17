# Day Planner App #

CIS2232 project - a calendar and day planner web application (Spring Boot, MySQL).

## Development Team ##

Business Client:  Chandler	<br/>
Lead Developer:  Julian	<br/>
Project Manager / Quality Control:  Alex F	<br/>

## Description ##

This web application is a calendar and day planner. Each event has an eventType, an optional eventSubtype and an eventName. An event with no eventParentId is a parent (calendar) event and appears on the calendar web page. An event with its eventParentId set is a child (day planner) event, usually with an eventSubtype, and appears on the day planner page of its parent event.

On the calendar page the user can select a month and every calendar event for that month is displayed. Clicking a parent event opens its day planner page, which shows all events whose eventParentId is set to that calendar event. Day planner events are shown in a list with their name and their hour and minute timestamp.

## Color ##

Main Color:  Light Blue (#87CEEB)	<br/>
Navigation / footer:  Black (#000000)	<br/>
Titles and menu links:  Light Green (#90EE90)	<br/>

## Required Fields ##

Table: events

eventId	int	ID for the event on the calendar (primary key, auto increment)	<br/>
eventParentId	int	ID of the parent event; empty for a calendar (parent) event	<br/>
eventType	String (50)	Type of event (required)	<br/>
eventSubtype	String (50)	Subtype of event (optional)	<br/>
eventStartDate	String (10)	Start date of the event, yyyy-MM-dd	<br/>
eventEndDate	String (10)	End date of the event, yyyy-MM-dd	<br/>
eventStartTime	int (SMALLINT)	Time the event starts as HHMM, e.g. 930 = 09:30	<br/>
eventEndTime	int (SMALLINT)	Time the event ends as HHMM, e.g. 1430 = 14:30	<br/>
eventColour	String (50)	Colour of the event (optional), e.g. Blue	<br/>
eventName	String (100)	Name of event (required)	<br/>

The database is created by src/main/resources/db/mysql/createDatabase.sql (database cis2232_day_planner).

## Calculation ##

Event distance:  Determine the number of days an event is away, or the hours and minutes if the event is less than one day away. The result is displayed when the user hovers over the event.

Event sorting:  Sort all events for a given month or day planner page (by start date, then start time).

Event count:  Get the number of events for a given month or day planner page.

The calculations are in EventCalculationBO and are unit tested in EventCalculationBOTest.

## Report Requirements (Sprint 2) ##

Report name:  Events by Month (Reports menu)

Inputs:	<br/>
- Year (required, 2000-2100)	<br/>
- Month (required, 1-12)	<br/>
- Event type (optional, chosen from the types in the database; blank = all types)	<br/>

Output displayed:	<br/>
- Every event whose start date is in the selected month (and of the selected type), sorted by start date then start time	<br/>
- For each event: start date, end date, start-end time, type, subtype, name, and the parent event name if it has one	<br/>
- The total number of events	<br/>
- A bar chart of the number of events on each day of the month	<br/>
- A message if no events are found	<br/>

File output:  The report is also written to c:\cis2232\ with the report name and current date/time, e.g. EventsByMonth202612171537.txt. The file lists the criteria, one line per event, and the total.

The report uses JDBC through a DAO class (EventReportDAO) rather than Spring Data JPA.

## CRUD and Validation (Sprint 3) ##

Events can be listed, added, updated and deleted (Events menu) using Spring Data JPA.

Field validation (Spring Validation):  name, type, dates and times are required; text lengths match the table; dates must be yyyy-MM-dd; times must be 0000-2359.

Business validation:	<br/>
- End date cannot be before the start date	<br/>
- End time cannot be before the start time on the same day	<br/>
- Time minutes must be 00-59 and dates must be real calendar dates	<br/>
- The parent must be an existing calendar (top-level) event and not the event itself	<br/>
- A day planner event must be within its parent event's dates	<br/>
- A parent event's dates cannot be changed so its day planner events fall outside them	<br/>
- A parent event that still has day planner events cannot be deleted	<br/>

Search:  the event list can be searched by name or type.

## Web Service API (Sprint 4) ##

REST API:  /api/EventService/v1/events (get all, get one, add, update, delete; 400 with error messages for invalid data)	<br/>
Secured API:  /apisecure/EventService/v1/events (needs a valid Google JWT bearer token, otherwise 401)	<br/>
Swagger:  /swagger-ui.html	<br/>
GraphQL:  /graphiql (view and add events)	<br/>
Client:  Other > API Client, or the EventApiClient console application	<br/>
Postman:  docs/DayPlanner-Sprint4.postman_collection.json	<br/>

More detail is in docs/SPRINT4.md and docs/SPRINT5.md.

## How to Run ##

1. Start MySQL (XAMPP).
2. Run src/main/resources/db/mysql/createDatabase.sql to create the database and sample events.
3. Check the database username/password in src/main/resources/application.properties.
4. Run TheApplication and open http://localhost:8080 (server.port=8080).
