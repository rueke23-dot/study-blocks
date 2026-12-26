package study;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

final class PlanApi {
    // health: 200 {"status":"ok"}; plan: /api/plan/{available}/{duration}/{pause}
    private static final String PATH = "/api/plan/";

    static void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext(PATH, PlanApi::handle);
        server.createContext("/api/health", PlanApi::health);
        server.start();
    }

    private static void health(HttpExchange request) throws IOException {
        try (request) {
            if (!request.getRequestMethod().equals("GET")) {
                reply(request, 405, "{\"error\":\"GET required\"}");
                return;
            }
            reply(request, 200, "{\"status\":\"ok\"}");
        }
    }

    private static void handle(HttpExchange request) throws IOException {
        try (request) {
            if (!request.getRequestMethod().equals("GET")) {
                request.getResponseHeaders().set("Allow", "GET");
                reply(request, 405, "{\"error\":\"GET required\"}");
                return;
            }
            String[] values = request.getRequestURI().getPath().substring(PATH.length()).split("/", -1);
            StudyPlan plan;
            try {
                if (values.length != 3) {
                    throw new IllegalArgumentException();
                }
                plan = StudyPlan.calculate(Integer.parseInt(values[0]),
                        Integer.parseInt(values[1]), Integer.parseInt(values[2]));
            } catch (IllegalArgumentException invalid) {
                reply(request, 400, "{\"error\":\"invalid input\"}");
                return;
            }
            reply(request, 200, "{\"blocks\":" + plan.blocks() + ",\"remaining\":" + plan.remainingMinutes() + "}");
        }
    }

    private static void reply(HttpExchange request, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        request.getResponseHeaders().set("Content-Type", "application/json");
        request.sendResponseHeaders(status, bytes.length);
        request.getResponseBody().write(bytes);
    }
}
