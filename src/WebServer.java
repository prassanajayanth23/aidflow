import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class WebServer {
    private static AllocationService service = new AllocationService();
    private static Repository repo = new Repository();
    private static Neighborhood[] areas;
    private static ReliefCenter[] warehouses;
    private static ResourceRequest[] requests = new ResourceRequest[500];
    private static int count = 0;

    public static void main(String[] args) throws Exception {
        Database.initialize();
        loadData();

        String portStr = System.getenv("PORT");
        int port = (portStr != null) ? Integer.parseInt(portStr) : 8080;

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", new StaticFileHandler());
        server.createContext("/api/data", new DataHandler());
        server.createContext("/api/action", new ActionHandler());

        server.setExecutor(null);
        System.out.println("Server started on port " + port);
        server.start();
    }

    private static void loadData() {
        areas = repo.loadNeighborhoods();
        warehouses = repo.loadWarehouses();
        count = repo.loadRequests(areas, requests);

        if (areas.length == 0) {
            seedDatabase();
        }
    }

    private static void seedDatabase() {
        areas = new Neighborhood[] {
                new Neighborhood("Harbor District", "Coastal flooding, homes submerged", 500, "CRITICAL", "Bayport Central"),
                new Neighborhood("Old Town", "Power outage, roads blocked", 700, "HIGH", "Bayport Central"),
                new Neighborhood("Market Square", "Water rising in lower streets", 450, "MEDIUM", "Bayport Central"),
                new Neighborhood("Hillview", "Safe high ground, sheltering evacuees", 350, "LOW", "Hillview Depot")
        };
        warehouses = new ReliefCenter[] {
                new ReliefCenter("Bayport Central", 300, 350, 25),
                new ReliefCenter("Hillview Depot", 200, 250, 15)
        };
        for (Neighborhood n : areas) repo.saveNeighborhood(n);
        for (ReliefCenter w : warehouses) repo.saveWarehouse(w);
    }

    static class StaticFileHandler implements HttpHandler {
        public void handle(HttpExchange t) throws IOException {
            String path = t.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";

            File file = new File("." + path);
            if (file.exists() && !file.isDirectory()) {
                byte[] response = Files.readAllBytes(file.toPath());
                if (path.endsWith(".css")) t.getResponseHeaders().set("Content-Type", "text/css");
                else if (path.endsWith(".js")) t.getResponseHeaders().set("Content-Type", "application/javascript");
                else t.getResponseHeaders().set("Content-Type", "text/html");

                t.sendResponseHeaders(200, response.length);
                OutputStream os = t.getResponseBody();
                os.write(response);
                os.close();
            } else {
                String error = "404 Not Found";
                t.sendResponseHeaders(404, error.length());
                OutputStream os = t.getResponseBody();
                os.write(error.getBytes());
                os.close();
            }
        }
    }

    static class DataHandler implements HttpHandler {
        public void handle(HttpExchange t) throws IOException {
            StringBuilder json = new StringBuilder("{");
            json.append("\"areas\":[");
            for (int i = 0; i < areas.length; i++) {
                json.append(String.format("{\"name\":\"%s\",\"danger\":\"%s\",\"pop\":%d,\"score\":%d,\"road\":%b,\"depot\":\"%s\"}",
                        areas[i].getName(), areas[i].getDanger(), areas[i].getPopulation(), areas[i].getPriorityScore(), areas[i].isRoadOpen(), areas[i].getNearestWarehouse()));
                if (i < areas.length - 1) json.append(",");
            }
            json.append("],");
            json.append("\"warehouses\":[");
            for (int i = 0; i < warehouses.length; i++) {
                json.append(String.format("{\"name\":\"%s\",\"food\":%d,\"water\":%d,\"med\":%d}",
                        warehouses[i].getName(), warehouses[i].getFood(), warehouses[i].getWater(), warehouses[i].getMedical()));
                if (i < warehouses.length - 1) json.append(",");
            }
            json.append("],");
            json.append("\"requests\":[");
            for (int i = 0; i < count; i++) {
                json.append(String.format("{\"area\":\"%s\",\"item\":\"%s\",\"needed\":%d,\"delivered\":%d,\"status\":\"%s\"}",
                        requests[i].getArea().getName(), requests[i].getItem(), requests[i].getNeeded(), requests[i].getDelivered(), requests[i].getStatus()));
                if (i < count - 1) json.append(",");
            }
            json.append("]}");
            sendResponse(t, json.toString());
        }
    }

    static class ActionHandler implements HttpHandler {
        public void handle(HttpExchange t) throws IOException {
            String query = t.getRequestURI().getQuery();
            String type = getParam(query, "type");
            String logOutput = "";

            try {
                if ("dispatch".equals(type)) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    PrintStream ps = new PrintStream(baos);
                    PrintStream old = System.out;
                    System.setOut(ps);

                    service.dispatch(requests, count, warehouses);

                    System.setOut(old);
                    logOutput = baos.toString();
                    logOutput = logOutput.replaceAll("\\u001B\\[[;\\d]*m", "").replace("\r", "");

                    for (ReliefCenter w : warehouses) repo.saveWarehouse(w);
                    for (int i = 0; i < count; i++) repo.updateRequest(requests[i]);
                }
                else if ("reset".equals(type)) {
                    try (Connection c = Database.getConnection(); Statement s = c.createStatement()) {
                        s.executeUpdate("DROP TABLE IF EXISTS requests");
                        s.executeUpdate("DROP TABLE IF EXISTS neighborhoods");
                        s.executeUpdate("DROP TABLE IF EXISTS warehouses");
                    } catch (SQLException e) {}
                    Database.initialize();
                    seedDatabase();
                    count = 0;
                    requests = new ResourceRequest[500];
                    logOutput = "System has been reset. All data wiped and reseeded.";
                }
                else if ("add_request".equals(type)) {
                    String areaName = URLDecoder.decode(getParam(query, "area"), StandardCharsets.UTF_8.name()).trim();
                    String item = getParam(query, "item").trim();
                    int amount = Integer.parseInt(getParam(query, "amount"));

                    Neighborhood target = null;
                    for (Neighborhood n : areas) {
                        if (n.getName().equals(areaName)) { target = n; break; }
                    }

                    if (target != null && count < requests.length) {
                        ResourceRequest newReq = new ResourceRequest(target, item, amount);
                        repo.saveRequest(newReq);
                        requests[count++] = newReq;
                        logOutput = "Added request: " + amount + " " + item + " for " + areaName;
                    }
                }
                else if ("simulate".equals(type)) {
                    java.util.Random rand = new java.util.Random();
                    for (Neighborhood n : areas) {
                        int risk = n.getName().equals("Harbor District") ? 40 : n.getName().equals("Old Town") ? 10 : 0;
                        int roll = rand.nextInt(100);
                        if (roll < risk && n.isRoadOpen()) n.setRoadOpen(false);
                        else if (roll > 90 && !n.isRoadOpen()) n.setRoadOpen(true);
                        repo.saveNeighborhood(n);
                    }
                    for (int i = 0; i < areas.length && count < requests.length; i++) {
                        Neighborhood n = areas[i];
                        boolean hasPending = false;
                        for (int j = 0; j < count; j++) if (requests[j].getArea() == n && requests[j].getRemaining() > 0) hasPending = true;
                        if (!hasPending && rand.nextInt(100) < 70) {
                            ResourceRequest req = new ResourceRequest(n, rand.nextBoolean() ? "FOOD" : "WATER", n.getPopulation() / 5);
                            repo.saveRequest(req); requests[count++] = req;
                        }
                    }
                    logOutput = "Simulated Next Day. Roads updated and new requests generated.";
                }
                else if ("toggle_road".equals(type)) {
                    String areaName = URLDecoder.decode(getParam(query, "area"), StandardCharsets.UTF_8.name()).trim();
                    for (Neighborhood n : areas) {
                        if (n.getName().trim().equals(areaName)) {
                            n.setRoadOpen(!n.isRoadOpen());
                            repo.saveNeighborhood(n);
                            break;
                        }
                    }
                    logOutput = "Toggled road status for " + areaName;
                }
                else if ("restock".equals(type)) {
                    String wName = URLDecoder.decode(getParam(query, "warehouse"), StandardCharsets.UTF_8.name()).trim();
                    String item = getParam(query, "item").trim();
                    int amount = Integer.parseInt(getParam(query, "amount"));
                    for (ReliefCenter w : warehouses) {
                        if (w.getName().trim().equals(wName)) { w.restock(item, amount); repo.saveWarehouse(w); break; }
                    }
                    logOutput = "Restocked " + amount + " " + item + " to " + wName;
                }
                else if ("add_area".equals(type)) {
                    String name = URLDecoder.decode(getParam(query, "name"), StandardCharsets.UTF_8.name()).trim();
                    int pop = Integer.parseInt(getParam(query, "pop"));
                    String danger = getParam(query, "danger").trim();
                    Neighborhood newArea = new Neighborhood(name, "Added via web", pop, danger, warehouses[0].getName());
                    repo.saveNeighborhood(newArea);
                    Neighborhood[] bigger = new Neighborhood[areas.length + 1];
                    for (int i = 0; i < areas.length; i++) bigger[i] = areas[i];
                    bigger[areas.length] = newArea;
                    areas = bigger;
                    logOutput = "Added new area: " + name;
                }
                else if ("add_warehouse".equals(type)) {
                    String name = URLDecoder.decode(getParam(query, "name"), StandardCharsets.UTF_8.name()).trim();
                    int food = Integer.parseInt(getParam(query, "food"));
                    int water = Integer.parseInt(getParam(query, "water"));
                    int med = Integer.parseInt(getParam(query, "med"));
                    ReliefCenter newW = new ReliefCenter(name, food, water, med);
                    repo.saveWarehouse(newW);
                    ReliefCenter[] bigger = new ReliefCenter[warehouses.length + 1];
                    for (int i = 0; i < warehouses.length; i++) bigger[i] = warehouses[i];
                    bigger[warehouses.length] = newW;
                    warehouses = bigger;
                    logOutput = "Added new warehouse: " + name;
                }
            } catch (Exception e) {
                System.out.println("Backend Error: " + e.getMessage());
                logOutput = "Server Error: " + e.getMessage();
            }

            logOutput = logOutput.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
            sendResponse(t, "{\"status\":\"success\", \"log\":\"" + logOutput + "\"}");
        }
    }

    private static String getParam(String query, String key) {
        if (query == null) return "";
        for (String param : query.split("&")) {
            String[] pair = param.split("=");
            if (pair.length > 1 && pair[0].equals(key)) return pair[1];
        }
        return "";
    }

    private static void sendResponse(HttpExchange t, String response) throws IOException {
        t.getResponseHeaders().set("Content-Type", "application/json");
        t.sendResponseHeaders(200, response.getBytes().length);
        OutputStream os = t.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}