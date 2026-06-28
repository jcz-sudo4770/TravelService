package utils;

import okhttp3.*;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class LLMUtils {
    private String apiKey;
    private String baseUrl;
    private String model;
    private OkHttpClient client;
    private static final int MAX_RETRIES = 5;
    private static final long INITIAL_DELAY_MS = 2000;

    public LLMUtils(String apiKey, String baseUrl, String model) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.model = model;
        this.client = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();
    }

    public String chat(String systemPrompt, String userPrompt) {
        String requestBody = buildRequestBody(systemPrompt, userPrompt, false);
        
        Request request = new Request.Builder()
                .url(baseUrl + "chat/completions")
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer " + apiKey)
                .post(RequestBody.create(MediaType.parse("application/json"), requestBody))
                .build();

        int attempts = 0;
        long delay = INITIAL_DELAY_MS;
        
        while (attempts < MAX_RETRIES) {
            Response response = null;
            try {
                response = client.newCall(request).execute();
                
                if (response.isSuccessful()) {
                    String responseBody = response.body().string();
                    System.out.println("LLM请求成功，状态码：" + response.code());
                    response.close();
                    return responseBody;
                } else if (response.code() == 429) {
                    attempts++;
                    String retryAfter = response.header("Retry-After");
                    long waitTime = retryAfter != null ? Long.parseLong(retryAfter) * 1000 : delay;
                    System.out.println("限流(429)，第" + attempts + "次重试，等待" + waitTime + "ms");
                    response.close();
                    Thread.sleep(waitTime);
                    delay *= 2;
                } else {
                    String errorBody = response.body() != null ? response.body().string() : "null";
                    System.out.println("请求失败，状态码：" + response.code() + ", 错误：" + errorBody);
                    response.close();
                    throw new IOException("LLM请求失败，状态码：" + response.code());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                if (response != null) response.close();
                return null;
            } catch (Exception e) {
                attempts++;
                if (response != null) response.close();
                if (attempts < MAX_RETRIES) {
                    try {
                        Thread.sleep(delay);
                        delay *= 2;
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return null;
                    }
                } else {
                    e.printStackTrace();
                    return null;
                }
            }
        }
        return null;
    }

    public String buildRequestBody(String systemPrompt, String userPrompt, Boolean stream) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = mapper.createObjectNode();
        root.put("model", model);
        root.put("stream", stream);
        ArrayNode messages = mapper.createArrayNode();
        if (systemPrompt != null && !systemPrompt.isEmpty()) {
            messages.add(mapper.createObjectNode().put("role", "system").put("content", systemPrompt));
        }
        if (userPrompt != null && !userPrompt.isEmpty()) {
            messages.add(mapper.createObjectNode().put("role", "user").put("content", userPrompt));
        }
        root.set("messages", messages);
        root.put("temperature", 0.7);
        return root.toString();
    }
}