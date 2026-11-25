package org.example;

import com.fastcgi.FCGIInterface;
import com.google.gson.Gson;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class Server{
    public static void main(String[] args) {
        ArrayList<Point> history = new ArrayList<>();
        ArrayList<Point> points = new ArrayList<>();
        int currentR = 3;
        FCGIInterface fcgi = new FCGIInterface();

        final String HTTP_RESPONSE = "Status: 200 OK\r\nContent-Type: application/json\r\nContent-Length: %d\r\n\r\n%s";
        final String HTTP_ERROR = "Status: 400 Bad Request\r\nContent-Type: application/json\r\nContent-Length: %d\r\n\r\n%s";
        
        while (fcgi.FCGIaccept() >= 0){
            String responseBody = "";
            try {
                long timestamp = System.currentTimeMillis();
                Gson gson = new Gson();
                String uri = FCGIInterface.request.params.getProperty("REQUEST_URI");
                if (uri.contains("api/add")){
                    String requestBody = readRequestBody();
                    Point p = gson.fromJson(requestBody, Point.class);
                    if (p.x < -4 || p.x > 4 || p.y < -3 || p.y > 5){
                        responseBody = "Invalid params";
                        throw new Exception();
                    }
                    p.hit = isHit(p.x, p.y, currentR);
                    p.r = currentR;
                    p.timestamp = timestamp;
                    boolean isDuplicate = points.stream().anyMatch(pt -> pt.x == p.x && pt.y == p.y);
                    if (isDuplicate) {
                        responseBody = "Duplicate";
                        throw new Exception();
                    }
                    points.add(p);
                    responseBody = gson.toJson(p);
                } else if (uri.contains("api/check")) {
                    RRequest req = gson.fromJson(readRequestBody(), RRequest.class);
                    currentR = (int) req.r;
                    int R = currentR;
                    points.forEach(point -> {
                        point.r = R;
                        point.hit = isHit(point.x, point.y, R);
                        point.timestamp = timestamp;
                        history.add(point);
                    });
                    responseBody = gson.toJson(points);
                } else if (uri.contains("api/history")) {
                    responseBody = gson.toJson(new HistoryData(history, points, currentR));
                } else if (uri.contains("api/clearTable")) {
                    history.clear();
                    responseBody = "";
                } else if (uri.contains("api/clearGraph")) {
                    points.clear();
                    responseBody = gson.toJson(currentR, int.class);
                }
                byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
                System.out.printf(HTTP_RESPONSE, bytes.length, responseBody);
                System.out.flush();

            } catch (Exception e) {
                byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
                System.out.printf(HTTP_ERROR, bytes.length, responseBody);
                System.out.flush();
            }
        }
    }

    private static String readRequestBody() throws IOException {
        FCGIInterface.request.inStream.fill();
        var contentLength = FCGIInterface.request.inStream.available();
        var buffer = ByteBuffer.allocate(contentLength);
        var readBytes = FCGIInterface.request.inStream.read(buffer.array(), 0, contentLength);
        var requestBodyRaw = new byte[readBytes];
        buffer.get(requestBodyRaw);
        buffer.clear();
        return new String(requestBodyRaw, StandardCharsets.UTF_8);
    }

    private static boolean isHit(float x, float y, int R) {
        boolean inCircle = (x <= 0 && y <= 0 && x * x + y * y <= R * R);
        boolean inRect = (x >= 0 && x <= (float) R / 2 && y >= 0 && y <= R);
        boolean inTriangle = (x >= 0 && x <= (float) R / 2 && y >= (float) -R / 2 && y <= 0 && y >= x - (float) R / 2);
        return inCircle || inRect || inTriangle;
    }

    private static class Point {
        public float x;
        public float y;
        public int r;
        public boolean hit;
        public long timestamp;

        public Point() {}

        public Point(int x, int y, int r, boolean hit, long timestamp){
            this.x = x;
            this.y = y;
            this.r = r;
            this.hit = hit;
            this.timestamp = timestamp;
        }

        public Point(int x, int y){
            this.x = x;
            this.y = y;
            this.r = 0;
            this.hit = false;
            this.timestamp = 0;
        }

    }
    private static class RRequest {
        public double r;
    }

    private static class HistoryData {
        public ArrayList<Point> table;
        public ArrayList<Point> graph;
        public int currentR;

        public HistoryData(ArrayList<Point> table, ArrayList<Point> graph, int currentR){
            this.table = table;
            this.graph = graph;
            this.currentR = currentR;
        }
    }

}
