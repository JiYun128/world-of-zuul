package zuul.web;

import java.awt.Desktop;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

/**
 * 网页版入口：用 JDK 自带的 HttpServer 提供静态页面与两个游戏接口。
 *
 * <p>接口只有两个，尽量避免为网页引入额外的序列化与路由依赖：</p>
 * <ul>
 *   <li>{@code POST /api/new}：创建一局游戏，返回会话号、开场文本与初始状态。</li>
 *   <li>{@code POST /api/command?session=ID}：请求体就是一条命令原文，返回本轮文本与最新状态。</li>
 * </ul>
 *
 * @author JiYun128
 * @version 1.0
 */
public final class WebServer
{
    private static final int DEFAULT_PORT = 8080;

    private static final String WEB_DIR = "web";

    private final Map<String, WebGameSession> sessions = new ConcurrentHashMap<String, WebGameSession>();

    private WebServer()
    {
    }

    /**
     * 启动服务。
     *
     * @param args 可选参数：端口号；末尾可加 noopen 阻止自动打开浏览器
     * @throws IOException 端口被占用或服务启动失败
     */
    public static void main(String[] args) throws IOException
    {
        int port = DEFAULT_PORT;
        boolean open = true;
        for (String arg : args) {
            if ("noopen".equalsIgnoreCase(arg)) {
                open = false;
            }
            else {
                try {
                    port = Integer.parseInt(arg);
                }
                catch (NumberFormatException e) {
                    System.err.println("忽略无法识别的参数：" + arg);
                }
            }
        }

        WebServer app = new WebServer();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/new", app.new NewGameHandler());
        server.createContext("/api/command", app.new CommandHandler());
        server.createContext("/", app.new StaticHandler());
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();

        String url = "http://localhost:" + port + "/";
        System.out.println("World of Zuul web server started: " + url);
        System.out.println("Press Ctrl+C to stop.");
        if (open) {
            openBrowser(url);
        }
    }

    private static void openBrowser(String url)
    {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
            }
        }
        catch (Exception e) {
            System.out.println("请手动打开：" + url);
        }
    }

    private void writeJson(HttpExchange exchange, int status, Map<String, Object> payload) throws IOException
    {
        byte[] body = JsonWriter.write(payload).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }

    private Map<String, Object> result(boolean ok, String output, WebGameSession session, String error)
    {
        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("ok", ok);
        if (error != null) {
            payload.put("error", error);
        }
        if (output != null) {
            payload.put("output", output);
        }
        if (session != null) {
            payload.put("state", session.state());
            payload.put("finished", session.isOver());
            payload.put("won", session.isWon());
        }
        return payload;
    }

    private static String readBody(HttpExchange exchange) throws IOException
    {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (InputStream in = exchange.getRequestBody()) {
            byte[] chunk = new byte[4096];
            int read;
            while ((read = in.read(chunk)) != -1) {
                buffer.write(chunk, 0, read);
            }
        }
        return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
    }

    private static String queryParam(String rawQuery, String name)
    {
        if (rawQuery == null) {
            return null;
        }
        for (String pair : rawQuery.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0 && name.equals(pair.substring(0, eq))) {
                try {
                    return URLDecoder.decode(pair.substring(eq + 1), "UTF-8");
                }
                catch (Exception e) {
                    return null;
                }
            }
        }
        return null;
    }

    /** 新建一局游戏。 */
    private final class NewGameHandler implements HttpHandler
    {
        @Override
        public void handle(HttpExchange exchange) throws IOException
        {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                writeJson(exchange, 405, result(false, null, null, "只支持 POST"));
                return;
            }
            WebGameSession session = new WebGameSession();
            String id = UUID.randomUUID().toString();
            sessions.put(id, session);
            String opening = session.start();

            Map<String, Object> payload = result(true, opening, session, null);
            payload.put("sessionId", id);
            writeJson(exchange, 200, payload);
        }
    }

    /** 提交一条命令。 */
    private final class CommandHandler implements HttpHandler
    {
        @Override
        public void handle(HttpExchange exchange) throws IOException
        {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                writeJson(exchange, 405, result(false, null, null, "只支持 POST"));
                return;
            }
            String id = queryParam(exchange.getRequestURI().getRawQuery(), "session");
            WebGameSession session = id == null ? null : sessions.get(id);
            if (session == null) {
                writeJson(exchange, 404, result(false, null, null, "会话不存在，请重新开始"));
                return;
            }

            String command = readBody(exchange).trim();
            if (command.isEmpty()) {
                writeJson(exchange, 200, result(true, "", session, null));
                return;
            }

            String output = session.send(command);
            Map<String, Object> payload = result(true, output, session, null);
            if (session.isOver()) {
                sessions.remove(id);
            }
            writeJson(exchange, 200, payload);
        }
    }

    /** 静态资源：优先使用工作目录下的 web/，找不到时回落到 classpath。 */
    private final class StaticHandler implements HttpHandler
    {
        @Override
        public void handle(HttpExchange exchange) throws IOException
        {
            String path = exchange.getRequestURI().getPath();
            if (path == null || "/".equals(path)) {
                path = "/index.html";
            }
            if (path.contains("..")) {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }

            byte[] body = load(path);
            if (body == null) {
                byte[] bytes = "404 Not Found".getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
                exchange.sendResponseHeaders(404, bytes.length);
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(bytes);
                }
                return;
            }

            exchange.getResponseHeaders().set("Content-Type", contentType(path));
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        }

        private byte[] load(String path) throws IOException
        {
            Path file = Paths.get(WEB_DIR, path);
            if (Files.isRegularFile(file)) {
                return Files.readAllBytes(file);
            }
            File direct = new File(WEB_DIR + path);
            if (direct.isFile()) {
                return Files.readAllBytes(direct.toPath());
            }
            try (InputStream in = WebServer.class.getResourceAsStream("/web" + path)) {
                if (in == null) {
                    return null;
                }
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] chunk = new byte[8192];
                int read;
                while ((read = in.read(chunk)) != -1) {
                    buffer.write(chunk, 0, read);
                }
                return buffer.toByteArray();
            }
        }

        private String contentType(String path)
        {
            if (path.endsWith(".html")) {
                return "text/html; charset=utf-8";
            }
            if (path.endsWith(".css")) {
                return "text/css; charset=utf-8";
            }
            if (path.endsWith(".js")) {
                return "application/javascript; charset=utf-8";
            }
            if (path.endsWith(".svg")) {
                return "image/svg+xml";
            }
            if (path.endsWith(".png")) {
                return "image/png";
            }
            return "application/octet-stream";
        }
    }
}
