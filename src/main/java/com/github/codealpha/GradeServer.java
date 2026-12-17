package com.github.codealpha;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Embedded HTTP server exposing a REST JSON API and serving the frontend
 * static files for the Student Grade Tracker. Runs on port 8090 by default.
 */
public class GradeServer {

    private static final int DEFAULT_PORT = 8090;
    private final GradeService service;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private HttpServer server;
    private final Path webappRoot;

    public GradeServer(GradeService service) {
        this(service, DEFAULT_PORT);
    }

    public GradeServer(GradeService service, int port) {
        this.service = service;
        this.webappRoot = Paths.get("src", "main", "resources", "webapp").toAbsolutePath();
        try {
            this.server = HttpServer.create(new InetSocketAddress(port), 0);
        } catch (IOException e) {
            throw new RuntimeException("Could not create HTTP server on port " + port, e);
        }
        registerRoutes();
    }

    private void registerRoutes() {
        server.createContext("/api/students", new StudentsHandler());
        server.createContext("/api/student", new StudentHandler());
        server.createContext("/api/grade", new GradeHandler());
        server.createContext("/api/stats", new StatsHandler());
        server.createContext("/", new FrontendHandler());
        server.setExecutor(null);
    }

    public void start() {
        server.start();
        System.out.println("Grade Tracker API running at http://localhost:" + server.getAddress().getPort());
        System.out.println("Frontend: http://localhost:" + server.getAddress().getPort() + "/");
    }

    public void stop() {
        server.stop(0);
    }

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try { port = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }
        GradeServer s = new GradeServer(new GradeService(), port);
        s.start();
        System.out.println("Press Ctrl+C to stop.");
    }

    /* ---------------------------------------------------------------- helpers */

    private void sendJson(HttpExchange exchange, int status, Object body) throws IOException {
        String json = gson.toJson(body);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendError(HttpExchange exchange, int status, String message) throws IOException {
        Map<String, String> err = new HashMap<>();
        err.put("error", message);
        sendJson(exchange, status, err);
    }

    private Map<String, String> parseQuery(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null) return params;
        for (String param : query.split("&")) {
            String[] pair = param.split("=", 2);
            if (pair.length == 2) {
                params.put(decode(pair[0]), decode(pair[1]));
            } else if (pair.length == 1) {
                params.put(decode(pair[0]), "");
            }
        }
        return params;
    }

    private String decode(String s) {
        try {
            return java.net.URLDecoder.decode(s, StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            return s;
        }
    }

    private String readBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        StringBuilder sb = new StringBuilder();
        int n;
        while ((n = is.read()) != -1) sb.append((char) n);
        return sb.toString();
    }

    /* ---------------------------------------------------------------- handlers */

    private class StudentsHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 200, service.getStudents());
            } else if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                AddStudentRequest req = gson.fromJson(body, AddStudentRequest.class);
                if (req == null || req.name == null) {
                    sendError(exchange, 400, "name required");
                    return;
                }
                GradeService.Result<Student> result = service.addStudent(req.name);
                if (result.ok) {
                    sendJson(exchange, 201, result.value);
                } else {
                    sendError(exchange, 400, result.error);
                }
            } else {
                sendError(exchange, 405, "Method not allowed");
            }
        }
    }

    private class StudentHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            Map<String, String> params = parseQuery(exchange.getRequestURI().getQuery());
            String id = params.get("id");

            if ("GET".equalsIgnoreCase(method)) {
                if (id == null) {
                    sendError(exchange, 400, "id query param required");
                    return;
                }
                Student s = service.findStudent(id);
                if (s == null) {
                    sendError(exchange, 404, "Student not found");
                    return;
                }
                sendJson(exchange, 200, s);
            } else if ("PUT".equalsIgnoreCase(method)) {
                if (id == null) {
                    sendError(exchange, 400, "id query param required");
                    return;
                }
                String body = readBody(exchange);
                UpdateRequest req = gson.fromJson(body, UpdateRequest.class);
                if (req == null || req.name == null) {
                    sendError(exchange, 400, "name required");
                    return;
                }
                GradeService.Result<Student> result = service.updateStudent(id, req.name);
                if (result.ok) {
                    sendJson(exchange, 200, result.value);
                } else {
                    sendError(exchange, 400, result.error);
                }
            } else if ("DELETE".equalsIgnoreCase(method)) {
                if (id == null) {
                    sendError(exchange, 400, "id query param required");
                    return;
                }
                GradeService.Result<Boolean> result = service.removeStudent(id);
                if (result.ok) {
                    sendJson(exchange, 200, Map.of("message", "Student removed"));
                } else {
                    sendError(exchange, 400, result.error);
                }
            } else {
                sendError(exchange, 405, "Method not allowed");
            }
        }
    }

    private class GradeHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendError(exchange, 405, "Method not allowed");
                return;
            }
            String body = readBody(exchange);
            GradeRequest req = gson.fromJson(body, GradeRequest.class);
            if (req == null || req.studentId == null || req.grade == null) {
                sendError(exchange, 400, "studentId and grade required");
                return;
            }
            String action = req.action == null ? "add" : req.action;
            GradeService.Result<Student> result;
            switch (action) {
                case "add":
                    result = service.addGrade(req.studentId, req.grade);
                    break;
                case "edit":
                    result = service.editGrade(req.studentId, req.index == null ? 0 : req.index, req.grade);
                    break;
                case "remove":
                    result = service.removeGrade(req.studentId, req.index == null ? 0 : req.index);
                    break;
                default:
                    sendError(exchange, 400, "unknown action: " + action);
                    return;
            }
            if (result.ok) {
                sendJson(exchange, 200, result.value);
            } else {
                sendError(exchange, 400, result.error);
            }
        }
    }

    private class StatsHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 200, service.getStats());
            } else {
                sendError(exchange, 405, "Method not allowed");
            }
        }
    }

    /* ---------------------------------------------------------------- frontend */

    private class FrontendHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if ("/".equals(path)) path = "/index.html";
            Path file = webappRoot.resolve(path.substring(1)).normalize();
            if (!file.startsWith(webappRoot)) {
                sendError(exchange, 403, "Forbidden");
                return;
            }
            if (Files.isDirectory(file)) file = file.resolve("index.html");
            if (Files.exists(file) && Files.isRegularFile(file)) {
                exchange.getResponseHeaders().set("Content-Type", contentTypeFor(file) + "; charset=UTF-8");
                byte[] bytes = Files.readAllBytes(file);
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            } else {
                Path index = webappRoot.resolve("index.html");
                if (Files.exists(index)) {
                    exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                    byte[] bytes = Files.readAllBytes(index);
                    exchange.sendResponseHeaders(200, bytes.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(bytes);
                    }
                } else {
                    sendError(exchange, 404, "Not found");
                }
            }
        }

        private String contentTypeFor(Path file) {
            String name = file.getFileName().toString().toLowerCase();
            if (name.endsWith(".html")) return "text/html";
            if (name.endsWith(".css")) return "text/css";
            if (name.endsWith(".js")) return "application/javascript";
            if (name.endsWith(".png")) return "image/png";
            if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
            if (name.endsWith(".svg")) return "image/svg+xml";
            return "application/octet-stream";
        }
    }

    /* ---------------------------------------------------------------- request DTOs */

    public static class AddStudentRequest {
        public String name;
    }

    public static class UpdateRequest {
        public String name;
    }

    public static class GradeRequest {
        public String studentId;
        public Double grade;
        public Integer index;
        public String action; // add, edit, remove
    }
}
