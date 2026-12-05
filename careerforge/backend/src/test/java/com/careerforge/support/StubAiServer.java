package com.careerforge.support;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

/** Minimal OpenAI-compatible /chat/completions endpoint with scripted responses and request capture. */
public final class StubAiServer implements AutoCloseable {
    public record Reply(int status, String body) {}

    private final HttpServer server;
    private final ConcurrentLinkedDeque<Reply> replies = new ConcurrentLinkedDeque<>();
    public final List<String> requests = Collections.synchronizedList(new ArrayList<>());
    public final List<String> authHeaders = Collections.synchronizedList(new ArrayList<>());

    public StubAiServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/chat/completions", ex -> {
            requests.add(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            authHeaders.add(ex.getRequestHeaders().getFirst("Authorization"));
            Reply r = replies.pollFirst();
            if (r == null && dynamic != null) r = completion(dynamic.apply(requests.get(requests.size() - 1)), 500, 300);
            if (r == null) r = new Reply(500, "{\"error\":\"no scripted reply\"}");
            byte[] b = r.body().getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().add("Content-Type", "application/json");
            ex.sendResponseHeaders(r.status(), b.length);
            ex.getResponseBody().write(b);
            ex.close();
        });
        server.start();
    }

    public String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/v1";
    }

    /** Queues a successful completion whose message content is {@code content}. */
    /** Used when no scripted reply is queued: computes the message content from the raw request body. */
    public volatile java.util.function.Function<String, String> dynamic;

    public StubAiServer replyContent(String content, int promptTokens, int completionTokens) {
        replies.add(completion(content, promptTokens, completionTokens));
        return this;
    }

    private static Reply completion(String content, int promptTokens, int completionTokens) {
        var json = tools.jackson.databind.json.JsonMapper.builder().build();
        var root = json.createObjectNode();
        root.putArray("choices").addObject().putObject("message").put("role", "assistant").put("content", content);
        root.putObject("usage").put("prompt_tokens", promptTokens).put("completion_tokens", completionTokens);
        return new Reply(200, json.writeValueAsString(root));
    }

    public StubAiServer replyStatus(int status) {
        replies.add(new Reply(status, "{\"error\":{\"message\":\"scripted failure\"}}"));
        return this;
    }

    public void reset() {
        dynamic = null;
        replies.clear();
        requests.clear();
        authHeaders.clear();
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
