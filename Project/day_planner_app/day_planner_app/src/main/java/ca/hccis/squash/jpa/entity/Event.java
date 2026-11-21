package ca.hccis.squash.jpa.entity;

import ca.hccis.squash.entity.EventReportRow;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * JPA entity for the events table. Validation annotations are checked by
 * Spring (@Valid in the controller) on both add and update.
 *
 * Dates are stored as yyyy-MM-dd text and times as hhmm numbers (e.g. 930 = 09:30)
 * to match the existing events table.
 *
 * @since 2026-11-21
 */
@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "eventId", nullable = false)
    private Integer eventId;

    /** Null for a parent event; otherwise the eventId of the parent. */
    @Column(name = "eventParentId")
    private Integer eventParentId;

    @NotBlank(message = "Event type is required")
    @Size(max = 50, message = "Event type must be 50 characters or less")
    @Column(name = "eventType", nullable = false, length = 50)
    private String eventType;

    @Size(max = 50, message = "Subtype must be 50 characters or less")
    @Column(name = "eventSubtype", length = 50)
    private String eventSubtype;

    @NotBlank(message = "Start date is required")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Start date must be in the format yyyy-MM-dd")
    @Column(name = "eventStartDate", nullable = false, length = 10)
    private String eventStartDate;

    @NotBlank(message = "End date is required")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "End date must be in the format yyyy-MM-dd")
    @Column(name = "eventEndDate", nullable = false, length = 10)
    private String eventEndDate;

    @NotNull(message = "Start time is required (HHMM, e.g. 0930)")
    @Min(value = 0, message = "Start time must be between 0000 and 2359")
    @Max(value = 2359, message = "Start time must be between 0000 and 2359")
    @Column(name = "eventStartTime", nullable = false)
    private Integer eventStartTime;

    @NotNull(message = "End time is required (HHMM, e.g. 1030)")
    @Min(value = 0, message = "End time must be between 0000 and 2359")
    @Max(value = 2359, message = "End time must be between 0000 and 2359")
    @Column(name = "eventEndTime", nullable = false)
    private Integer eventEndTime;

    @Size(max = 50, message = "Colour must be 50 characters or less")
    @Column(name = "eventColour", length = 50)
    private String eventColour;

    @NotBlank(message = "Event name is required")
    @Size(max = 100, message = "Event name must be 100 characters or less")
    @Column(name = "eventName", nullable = false, length = 100)
    private String eventName;

    public Event() {
    }

    /** @return start time as hh:mm for display */
    public String getStartTimeText() {
        return eventStartTime == null ? "" : EventReportRow.formatTime(eventStartTime);
    }

    /** @return end time as hh:mm for display */
    public String getEndTimeText() {
        return eventEndTime == null ? "" : EventReportRow.formatTime(eventEndTime);
    }

    public Integer getEventId() { return eventId; }
    public void setEventId(Integer eventId) { this.eventId = eventId; }
    public Integer getEventParentId() { return eventParentId; }
    public void setEventParentId(Integer eventParentId) { this.eventParentId = eventParentId; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getEventSubtype() { return eventSubtype; }
    public void setEventSubtype(String eventSubtype) { this.eventSubtype = eventSubtype; }
    public String getEventStartDate() { return eventStartDate; }
    public void setEventStartDate(String eventStartDate) { this.eventStartDate = eventStartDate; }
    public String getEventEndDate() { return eventEndDate; }
    public void setEventEndDate(String eventEndDate) { this.eventEndDate = eventEndDate; }
    public Integer getEventStartTime() { return eventStartTime; }
    public void setEventStartTime(Integer eventStartTime) { this.eventStartTime = eventStartTime; }
    public Integer getEventEndTime() { return eventEndTime; }
    public void setEventEndTime(Integer eventEndTime) { this.eventEndTime = eventEndTime; }
    public String getEventColour() { return eventColour; }
    public void setEventColour(String eventColour) { this.eventColour = eventColour; }
    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }

    @Override
    public String toString() {
        return "Event{id=" + eventId + ", parentId=" + eventParentId + ", type='" + eventType
                + "', subtype='" + eventSubtype + "', name='" + eventName + "', "
                + eventStartDate + " " + getStartTimeText() + " to "
                + eventEndDate + " " + getEndTimeText() + "}";
    }
}
