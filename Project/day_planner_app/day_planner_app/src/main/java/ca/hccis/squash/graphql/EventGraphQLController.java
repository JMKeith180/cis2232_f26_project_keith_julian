package ca.hccis.squash.graphql;

import ca.hccis.squash.bo.EventApiBO;
import ca.hccis.squash.jpa.entity.Event;
import ca.hccis.squash.repositories.EventRepository;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Controller;

import java.util.List;

/**
 * Sprint 4 - GraphQL view / add of events. Try it at /graphiql.
 * Schema is in resources/graphql/events.graphqls.
 *
 * @since 2026-12-08
 */
@Controller
public class EventGraphQLController {

    private final EventRepository repo;

    public EventGraphQLController(EventRepository repo) {
        this.repo = repo;
    }

    @QueryMapping
    public List<Event> events() {
        return repo.findAll(Sort.by("eventStartDate", "eventStartTime"));
    }

    @QueryMapping
    public Event eventById(@Argument Integer id) {
        return repo.findById(id).orElse(null);
    }

    @QueryMapping
    public List<Event> eventsByName(@Argument String name) {
        return repo.findByEventNameContainingIgnoreCase(name);
    }

    @MutationMapping
    public Event createEvent(@Argument EventInput input) {
        Event event = input.toEntity();
        checkValid(event);
        return repo.save(event);
    }

    @MutationMapping
    public Event updateEvent(@Argument Integer id, @Argument EventInput input) {
        if (!repo.existsById(id)) {
            throw new IllegalArgumentException("Could not find event " + id);
        }
        Event event = input.toEntity();
        event.setEventId(id);
        checkValid(event);
        return repo.save(event);
    }

    @MutationMapping
    public Boolean deleteEvent(@Argument Integer id) {
        if (!repo.existsById(id)) {
            return false;
        }
        if (repo.existsByEventParentId(id)) {
            throw new IllegalArgumentException("Delete this event's child events first");
        }
        repo.deleteById(id);
        return true;
    }

    private void checkValid(Event event) {
        List<String> errors = EventApiBO.validate(event, repo);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errors));
        }
    }

    /** Show validation messages to the caller instead of a generic INTERNAL_ERROR. */
    @GraphQlExceptionHandler
    public GraphQLError handle(IllegalArgumentException ex, DataFetchingEnvironment env) {
        return GraphqlErrorBuilder.newError(env)
                .errorType(ErrorType.BAD_REQUEST)
                .message(ex.getMessage())
                .build();
    }
}
