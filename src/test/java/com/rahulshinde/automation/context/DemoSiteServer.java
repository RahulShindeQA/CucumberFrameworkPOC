package com.rahulshinde.automation.context;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpServer;

public final class DemoSiteServer implements AutoCloseable {
    private final HttpServer server;

    private DemoSiteServer(HttpServer server) { this.server = server; }

    public static DemoSiteServer start() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/", exchange -> {
                String resource = switch (exchange.getRequestURI().getPath()) {
                    case "/", "/index.html" -> "/demo/store.html";
                    case "/demo.html" -> "/demo/demo.html";
                    default -> null;
                };
                try (InputStream page = resource == null ? null : DemoSiteServer.class.getResourceAsStream(resource)) {
                    if (page == null) {
                        exchange.sendResponseHeaders(404, -1);
                        return;
                    }
                    byte[] content = page.readAllBytes();
                    exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
                    exchange.sendResponseHeaders(200, content.length);
                    exchange.getResponseBody().write(content);
                } finally {
                    exchange.close();
                }
            });
            server.setExecutor(Executors.newSingleThreadExecutor(task -> {
                Thread thread = new Thread(task, "demo-site-server");
                thread.setDaemon(true);
                return thread;
            }));
            server.start();
            return new DemoSiteServer(server);
        } catch (IOException e) {
            throw new IllegalStateException("Could not start the local demo page server.", e);
        }
    }

    public String getBaseUrl(boolean browserStack) {
        String host = browserStack ? "bs-local.com" : "127.0.0.1";
        return "http://" + host + ":" + server.getAddress().getPort() + "/";
    }

    @Override
    public void close() { server.stop(0); }
}
