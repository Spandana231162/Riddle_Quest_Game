import com.sun.net.httpserver.*;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.util.*;

public class UnifiedGameServer {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<Map<String, Object>>>() {}.getType();
    private static final Path SCORE_FILE = Paths.get("scores.json");
    private static final Path RIDDLE_FILE = Paths.get("riddles.txt");

    public static void main(String[] args) throws Exception {
        int port = 8085;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Create scores.json if missing
        if (!Files.exists(SCORE_FILE)) {
            Files.writeString(SCORE_FILE, "[]", StandardOpenOption.CREATE);
        }

        server.createContext("/riddles", UnifiedGameServer::handleRiddles);
        server.createContext("/submitScore", UnifiedGameServer::handleSubmitScore);
        server.createContext("/scores", UnifiedGameServer::handleGetScores);

        server.setExecutor(null);
        server.start();
        System.out.println("✅ Game Server running at http://localhost:" + port);
        System.out.println("   ➜ /riddles      → Get riddles");
        System.out.println("   ➜ /submitScore  → Submit new score");
        System.out.println("   ➜ /scores       → View all scores");
    }

    // ------------------- RIDDLES -------------------
    private static void handleRiddles(HttpExchange exchange) throws IOException {
        addCORS(exchange);

        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
            sendOptions(exchange);
            return;
        }

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendText(exchange, 405, "Method Not Allowed");
            return;
        }

        if (!Files.exists(RIDDLE_FILE)) {
            sendText(exchange, 404, "⚠️ riddles.txt not found!");
            return;
        }

        List<Map<String, String>> riddles = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(RIDDLE_FILE)) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length < 2) continue;
                Map<String, String> r = new LinkedHashMap<>();
                r.put("question", parts[0].trim());
                r.put("answer", parts[1].trim());
                riddles.add(r);
            }
        }
        sendJson(exchange, 200, riddles);
    }

    // ------------------- SCORES -------------------
    private static synchronized List<Map<String, Object>> readScores() {
        try {
            String json = Files.readString(SCORE_FILE);
            List<Map<String, Object>> list = GSON.fromJson(json, LIST_TYPE);
            return list != null ? list : new ArrayList<>();
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private static synchronized void writeScores(List<Map<String, Object>> data) throws IOException {
        Files.writeString(SCORE_FILE, GSON.toJson(data), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private static void handleGetScores(HttpExchange exchange) throws IOException {
        addCORS(exchange);
        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
            sendOptions(exchange);
            return;
        }

        List<Map<String, Object>> scores = readScores();
        sendJson(exchange, 200, scores);
    }

    private static void handleSubmitScore(HttpExchange exchange) throws IOException {
        addCORS(exchange);
        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
            sendOptions(exchange);
            return;
        }

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendText(exchange, 405, "Method Not Allowed");
            return;
        }

        try (InputStream is = exchange.getRequestBody()) {
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            Map<String, Object> json = GSON.fromJson(body, Map.class);

            if (json == null || json.get("player") == null) {
                sendText(exchange, 400, "❌ Missing player name");
                return;
            }

            json.put("timestamp", Instant.now().toString());

            List<Map<String, Object>> scores = readScores();
            scores.add(json);
            writeScores(scores);

            sendJson(exchange, 201, Map.of("message", "✅ Score saved successfully", "player", json.get("player")));
        } catch (Exception e) {
            e.printStackTrace();
            sendText(exchange, 500, "Server error: " + e.getMessage());
        }
    }

    // ------------------- UTILITY -------------------
    private static void addCORS(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void sendOptions(HttpExchange exchange) throws IOException {
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
    }

    private static void sendJson(HttpExchange ex, int code, Object obj) throws IOException {
        byte[] data = GSON.toJson(obj).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(code, data.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(data); }
    }

    private static void sendText(HttpExchange ex, int code, String text) throws IOException {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
        ex.sendResponseHeaders(code, data.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(data); }
    }
}
