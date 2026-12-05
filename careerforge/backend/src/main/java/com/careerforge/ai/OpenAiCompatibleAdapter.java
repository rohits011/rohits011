package com.careerforge.ai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Chat Completions wire protocol, shared by OpenAI and many compatible servers (Azure OpenAI, Gemini's
 * OpenAI-compatible endpoint, Groq, Together, OpenRouter, DeepSeek, and local Ollama / vLLM / LM Studio).
 */
@Component
public class OpenAiCompatibleAdapter implements ChatModelAdapter {
    private final JsonMapper mapper;
    private final HttpClient http;
    private final Duration timeout;

    public OpenAiCompatibleAdapter(JsonMapper mapper, AiProperties props) {
        this.mapper = mapper;
        this.timeout = props.requestTimeout();
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    @Override
    public String kind() {
        return "openai_compatible";
    }

    @Override
    public ChatResult complete(ResolvedProvider p, ChatRequest req) {
        ObjectNode body = mapper.createObjectNode();
        body.put("model", req.model());
        body.put("temperature", 0);
        body.put("max_tokens", req.maxOutputTokens());
        ArrayNode msgs = body.putArray("messages");
        for (Message m : req.messages()) msgs.addObject().put("role", m.role()).put("content", m.content());
        if (req.jsonSchema() != null && p.supportsJsonSchema()) {
            ObjectNode rf = body.putObject("response_format");
            rf.put("type", "json_schema");
            ObjectNode js = rf.putObject("json_schema");
            js.put("name", req.schemaName());
            js.put("strict", false);
            js.set("schema", req.jsonSchema());
        } else if (req.jsonSchema() != null) {
            body.putObject("response_format").put("type", "json_object");
        }
        String url = p.baseUrl().replaceAll("/+$", "") + "/chat/completions";
        HttpRequest.Builder rb = HttpRequest.newBuilder(URI.create(url)).timeout(timeout)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)));
        if (p.apiKey() != null && !p.apiKey().isBlank()) rb.header("Authorization", "Bearer " + p.apiKey());
        HttpResponse<String> res;
        try {
            res = http.send(rb.build(), HttpResponse.BodyHandlers.ofString());
        } catch (java.io.IOException e) {
            throw new ProviderException("Provider unreachable: " + e.getClass().getSimpleName(), 0, true);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ProviderException("Interrupted", 0, false);
        }
        int status = res.statusCode();
        if (status == 429 || status >= 500) throw new ProviderException("Provider returned HTTP " + status, status, true);
        if (status >= 400) throw new ProviderException("Provider rejected the request (HTTP " + status + ")", status, false);
        JsonNode json;
        try {
            json = mapper.readTree(res.body());
        } catch (RuntimeException e) {
            throw new ProviderException("Provider returned a non-JSON envelope", status, true);
        }
        JsonNode content = json.at("/choices/0/message/content");
        if (content.isMissingNode() || content.isNull()) {
            throw new ProviderException("Provider response had no message content", status, true);
        }
        JsonNode usage = json.path("usage");
        return new ChatResult(content.asString(),
                usage.has("prompt_tokens") ? usage.get("prompt_tokens").asInt() : null,
                usage.has("completion_tokens") ? usage.get("completion_tokens").asInt() : null);
    }

    static List<Message> repairMessages(List<Message> original, String badOutput, String errors) {
        var list = new java.util.ArrayList<>(original);
        list.add(new Message("assistant", badOutput.length() > 8000 ? badOutput.substring(0, 8000) : badOutput));
        list.add(new Message("user", "Your previous output was invalid:\n" + errors
                + "\nReturn ONLY the corrected JSON object that satisfies the schema. No prose, no code fences."));
        return list;
    }
}
