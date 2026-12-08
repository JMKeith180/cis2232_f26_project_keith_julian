package ca.hccis.squash.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Sprint 4 - console client used to test the event REST services. Start the web
 * application first, then run this class's main method (optional argument: base url).
 *
 * Menu: get all, get one, add, delete, and the secured service (paste a JWT).
 * The status code is printed for every call so success / failure is visible.
 *
 * @since 2026-12-08
 */
public class EventApiClient {

    private static final String OPEN_PATH = "/api/EventService/v1/events";
    private static final String SECURE_PATH = "/apisecure/EventService/v1/events";

    private static final HttpClient http = HttpClient.newHttpClient();
    private static final Gson pretty = new GsonBuilder().setPrettyPrinting().create();

    public static void main(String[] args) {
        String baseUrl = args.length > 0 ? args[0] : "http://localhost:8080";
        Scanner in = new Scanner(System.in);
        String choice = "";

        while (!choice.equals("X")) {
            System.out.println("""

                    Day Planner API client  (%s)
                    A) Get all events
                    B) Get one event
                    C) Add an event
                    D) Delete an event
                    E) Get all events from the SECURED service (JWT)
                    X) Exit""".formatted(baseUrl));
            System.out.print("Choice: ");
            choice = in.nextLine().trim().toUpperCase();

            try {
                switch (choice) {
                    case "A" -> send(HttpRequest.newBuilder(URI.create(baseUrl + OPEN_PATH)).GET());
                    case "B" -> send(HttpRequest.newBuilder(URI.create(baseUrl + OPEN_PATH + "/" + ask(in, "Event id"))).GET());
                    case "C" -> send(HttpRequest.newBuilder(URI.create(baseUrl + OPEN_PATH))
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString(readEvent(in))));
                    case "D" -> send(HttpRequest.newBuilder(URI.create(baseUrl + OPEN_PATH + "/" + ask(in, "Event id"))).DELETE());
                    case "E" -> send(HttpRequest.newBuilder(URI.create(baseUrl + SECURE_PATH))
                            .header("Authorization", "Bearer " + ask(in, "JWT (blank to test without a token)")).GET());
                    case "X" -> System.out.println("Bye");
                    default -> System.out.println("Invalid choice");
                }
            } catch (Exception e) {
                System.out.println("Call failed: " + e.getMessage());
            }
        }
    }

    private static String ask(Scanner in, String label) {
        System.out.print(label + ": ");
        return in.nextLine().trim();
    }

    /** Build the JSON for a new event from the user's answers (blank optional values are left out). */
    private static String readEvent(Scanner in) {
        Map<String, Object> e = new LinkedHashMap<>();
        e.put("eventName", ask(in, "Name"));
        e.put("eventType", ask(in, "Type"));
        putIfNotBlank(e, "eventSubtype", ask(in, "Subtype (optional)"));
        e.put("eventStartDate", ask(in, "Start date yyyy-MM-dd"));
        e.put("eventEndDate", ask(in, "End date yyyy-MM-dd"));
        e.put("eventStartTime", parseIntOrString(ask(in, "Start time HHMM, e.g. 930")));
        e.put("eventEndTime", parseIntOrString(ask(in, "End time HHMM, e.g. 1030")));
        putIfNotBlank(e, "eventColour", ask(in, "Colour (optional)"));
        String parent = ask(in, "Parent event id (optional)");
        if (!parent.isBlank()) e.put("eventParentId", parseIntOrString(parent));
        return new Gson().toJson(e);
    }

    private static void putIfNotBlank(Map<String, Object> map, String key, String value) {
        if (!value.isBlank()) map.put(key, value);
    }

    /** Non-numbers are sent as text on purpose so the server's 400 can be seen. */
    private static Object parseIntOrString(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return value;
        }
    }

    private static void send(HttpRequest.Builder builder) throws Exception {
        HttpResponse<String> response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("HTTP " + response.statusCode());
        String body = response.body();
        if (body != null && !body.isBlank()) {
            try {
                JsonElement json = JsonParser.parseString(body);
                System.out.println(pretty.toJson(json));
            } catch (Exception notJson) {
                System.out.println(body);
            }
        }
    }
}
