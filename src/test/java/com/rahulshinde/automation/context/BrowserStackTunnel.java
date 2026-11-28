package com.rahulshinde.automation.context;

import java.util.HashMap;
import java.util.Map;

import com.browserstack.local.Local;

public final class BrowserStackTunnel implements AutoCloseable {
    private final Local local = new Local();

    public void start(String accessKey) {
        if (accessKey == null || accessKey.isBlank()) {
            throw new IllegalStateException("Set BROWSERSTACK_ACCESS_KEY to use remote mode.");
        }
        Map<String, String> arguments = new HashMap<>();
        arguments.put("key", accessKey);
        arguments.put("force", "true");
        try {
            local.start(arguments);
            if (!local.isRunning()) throw new IllegalStateException("The remote local-testing tunnel did not start.");
        } catch (Exception e) {
            throw new IllegalStateException("Could not start the remote local-testing tunnel.", e);
        }
    }

    @Override
    public void close() throws Exception {
        if (local.isRunning()) local.stop();
    }
}
