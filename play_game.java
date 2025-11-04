import com.sun.net.httpserver.*;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;

public class play_game {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<Map<String, Object>>>() {}.getType();
    private static final Path SCORE_FILE = Paths.get("scores.json");
    private static final Path RIDDLE_FILE = Paths.get("riddles.txt");

    public static void main(String[] args) throws Exception {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // ✅ Ensure scores.json exists
        if (!Files.exists(SCORE_FILE)) {
            Files.writeString(SCORE_FILE, "[]", StandardOpenOption.CREATE);
        }

        // ✅ Register endpoints
        server.createContext("/riddles", play_game::handleRiddles);
        server.createContext("/submitScore", play_game::handleSubmitScore);
        server.createContext("/scores", play_game::handleGetScores);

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

    if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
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
    try (BufferedReader br = Files.newBufferedReader(RIDDLE_FILE, StandardCharsets.UTF_8)) {
        String line;
        while ((line = br.readLine()) != null) {
            String[] parts = line.split(":", 2); // ✅ Ensure split only into 2 parts
            if (parts.length < 2) continue;
            Map<String, String> r = new LinkedHashMap<>();
            r.put("question", parts[0].trim());
            r.put("answer", parts[1].trim());
            riddles.add(r);
        }
    }

    // 🔀 Shuffle riddles so each game load is random
    Collections.shuffle(riddles, new Random());

    sendJson(exchange, 200, riddles);
}
    // ------------------- SCORES -------------------
    private static synchronized List<Map<String, Object>> readScores() {
        try {
            if (!Files.exists(SCORE_FILE)) return new ArrayList<>();
            String json = Files.readString(SCORE_FILE, StandardCharsets.UTF_8);
            List<Map<String, Object>> list = GSON.fromJson(json, LIST_TYPE);
            return (list != null) ? list : new ArrayList<>();
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    private static synchronized void writeScores(List<Map<String, Object>> data) throws IOException {
        Files.writeString(SCORE_FILE, GSON.toJson(data), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
    private static void handleGetScores(HttpExchange exchange) throws IOException {
    addCORS(exchange);
    if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
        sendOptions(exchange);
        return;
    }
    List<Map<String, Object>> scores = readScores();

    // ✅ Filter only today's scores
    String today = Instant.now().toString().substring(0, 10); // e.g. "2025-10-29"
    List<Map<String, Object>> todayScores = new ArrayList<>();
    for (Map<String, Object> s : scores) {
        Object ts = s.get("timestamp");
        if (ts != null && ts.toString().startsWith(today)) {
            todayScores.add(s);
        }
    }
    // Sort by score descending
    todayScores.sort((a, b) -> {
        double scoreA = ((Number)a.get("score")).doubleValue();
        double scoreB = ((Number)b.get("score")).doubleValue();
        return Double.compare(scoreB, scoreA);
    });

    sendJson(exchange, 200, todayScores);
}

    private static void handleSubmitScore(HttpExchange exchange) throws IOException {
    addCORS(exchange);
    if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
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

        // ✅ Prevent duplicates (same player + same score)
        boolean alreadyExists = scores.stream().anyMatch(entry ->
                entry.get("player").equals(json.get("player")) &&
                entry.get("score").equals(json.get("score"))
        );

        if (!alreadyExists) {
            scores.add(json);

            // Sort newest first
            scores.sort((a, b) -> ((String)b.get("timestamp")).compareTo((String)a.get("timestamp")));

            writeScores(scores);
        }

        sendJson(exchange, 201, Map.of(
                "message", "✅ Score saved successfully",
                "player", json.get("player")
        ));
    } catch (Exception e) {
        e.printStackTrace();
        sendText(exchange, 500, "Server error: " + e.getMessage());
    }
}

    // ------------------- UTILITY METHODS -------------------
    private static void addCORS(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void sendOptions(HttpExchange exchange) throws IOException {
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
    }

    private static void sendJson(HttpExchange exchange, int code, Object obj) throws IOException {
        byte[] data = GSON.toJson(obj).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(code, data.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        }
    }

    private static void sendText(HttpExchange exchange, int code, String text) throws IOException {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(code, data.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        }
    }
}
