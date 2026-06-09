package com.f1hof.server;

import com.f1hof.data.LegendRepository;
import com.f1hof.domain.CarSpecs;
import com.f1hof.domain.Category;
import com.f1hof.domain.DriverStats;
import com.f1hof.domain.Legend;
import com.f1hof.web.Pages;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

public final class HallOfFameServer {
    private final int port;
    private final LegendRepository repository;

    public HallOfFameServer(int port, LegendRepository repository) {
        this.port = port;
        this.repository = repository;
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", this::route);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.start();
    }

    private void route(HttpExchange exchange) throws IOException {
        String path = URLDecoder.decode(exchange.getRequestURI().getPath(), StandardCharsets.UTF_8);
        try {
            if (path.startsWith("/static/")) serveStatic(exchange, path);
            else if (path.equals("/api/legends") && exchange.getRequestMethod().equals("GET")) send(exchange, 200, "application/json", Json.legends(repository.findAll()));
            else if (path.equals("/api/legends") && exchange.getRequestMethod().equals("POST")) {
                repository.add(legendFromForm(readBody(exchange)));
                send(exchange, 303, "text/plain", "");
            } else if (path.startsWith("/api/legends/") && exchange.getRequestMethod().equals("DELETE")) {
                repository.delete(path.substring("/api/legends/".length()));
                send(exchange, 200, "application/json", "{\"ok\":true}");
            } else if (path.equals("/")) html(exchange, Pages.home(repository.findAll(), repository.featured()));
            else if (path.equals("/legends")) html(exchange, Pages.legends(repository.findAll()));
            else if (path.startsWith("/drivers/")) profile(exchange, path.substring("/drivers/".length()), Category.DRIVERS);
            else if (path.startsWith("/teams/")) profile(exchange, path.substring("/teams/".length()), Category.TEAMS);
            else if (path.startsWith("/circuits/")) profile(exchange, path.substring("/circuits/".length()), Category.CIRCUITS);
            else if (path.equals("/about")) html(exchange, Pages.about());
            else if (path.equals("/admin")) html(exchange, Pages.admin(repository.findAll()));
            else send(exchange, 404, "text/html", Pages.notFound());
        } catch (Exception exception) {
            send(exchange, 500, "text/plain", "Server error: " + exception.getMessage());
        } finally {
            exchange.close();
        }
    }

    private void profile(HttpExchange exchange, String slug, Category category) throws IOException {
        var legend = repository.findBySlug(slug).filter(item -> item.category() == category);
        if (legend.isEmpty()) {
            send(exchange, 404, "text/html", Pages.notFound());
        } else if (category == Category.DRIVERS) {
            html(exchange, Pages.driver(legend.get()));
        } else if (category == Category.TEAMS) {
            html(exchange, Pages.team(legend.get()));
        } else {
            html(exchange, Pages.circuit(legend.get()));
        }
    }

    private void serveStatic(HttpExchange exchange, String path) throws IOException {
        Path root = Path.of("src/main/resources");
        Path file = root.resolve(path.substring(1)).normalize();
        if (!file.startsWith(root) || !Files.exists(file)) {
            send(exchange, 404, "text/plain", "Not found");
            return;
        }
        String type = path.endsWith(".css") ? "text/css" : path.endsWith(".js") ? "application/javascript" : "image/svg+xml";
        send(exchange, 200, type, Files.readString(file, StandardCharsets.UTF_8));
    }

    private static Legend legendFromForm(String body) {
        var params = Form.parse(body);
        String name = params.getOrDefault("name", "Untitled F1 Entry");
        Category category = Category.fromLabel(params.getOrDefault("category", "Drivers"));
        String era = params.getOrDefault("era", "Modern Era");
        String image = params.getOrDefault("image", "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?auto=format&fit=crop&w=1200&q=80");
        List<String> gallery = gallery(params.getOrDefault("gallery", ""), image);
        DriverStats stats = category == Category.DRIVERS ? new DriverStats(0, 0, 0, 0, 0) : null;
        CarSpecs facts = category == Category.TEAMS ? new CarSpecs("Team headquarters pending", "Constructor profile", "Iconic drivers pending", era, "Formula 1 team")
                : category == Category.CIRCUITS ? new CarSpecs("Length pending", "Race distance pending", "Turns pending", era, "Grand Prix circuit") : null;
        return new Legend(params.getOrDefault("id", UUID.randomUUID().toString()), params.getOrDefault("slug", slugify(name)), name, category, era, image, image,
                params.getOrDefault("summary", "A new Formula 1 Hall of Fame profile awaiting curation."),
                params.getOrDefault("biography", "Use the admin dashboard to expand this profile with titles, history, photos, circuit notes, and archival context."),
                List.of("Curated Hall of Fame entry"), List.of(), false, stats, List.of(), facts, gallery, List.of("Curated Hall of Fame entry"), "", "");
    }

    private static List<String> gallery(String value, String fallback) {
        List<String> urls = Stream.of(value.split("[,\\n\\r]+"))
                .map(String::trim)
                .filter(item -> item.startsWith("http://") || item.startsWith("https://"))
                .toList();
        return urls.isEmpty() ? List.of(fallback) : urls;
    }

    private static String slugify(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private static void html(HttpExchange exchange, String body) throws IOException {
        send(exchange, 200, "text/html; charset=utf-8", body);
    }

    private static void send(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        if (status == 303) exchange.getResponseHeaders().set("Location", "/admin");
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}
