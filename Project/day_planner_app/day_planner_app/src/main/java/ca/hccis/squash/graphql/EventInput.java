package ca.hccis.squash.graphql;

import ca.hccis.squash.jpa.entity.Event;

/**
 * GraphQL input for adding / updating an event.
 *
 * @since 2026-12-08
 */
public class EventInput {
    public Integer eventParentId;
    public String eventType;
    public String eventSubtype;
    public String eventStartDate;
    public String eventEndDate;
    public Integer eventStartTime;
    public Integer eventEndTime;
    public String eventColour;
    public String eventName;

    public Event toEntity() {
        Event e = new Event();
        e.setEventParentId(eventParentId);
        e.setEventType(eventType);
        e.setEventSubtype(eventSubtype);
        e.setEventStartDate(eventStartDate);
        e.setEventEndDate(eventEndDate);
        e.setEventStartTime(eventStartTime);
        e.setEventEndTime(eventEndTime);
        e.setEventColour(eventColour);
        e.setEventName(eventName);
        return e;
    }
}
