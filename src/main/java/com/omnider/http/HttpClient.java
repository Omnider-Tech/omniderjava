package com.omnider.http;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.omnider.error.ApiException;
import com.omnider.error.OmniderException;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

public final class HttpClient {
  private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
  private static final Type MAP_TYPE = new TypeToken<Map<String, Object>>() {}.getType();

  private final String baseUri;
  private final String apiKey;
  private final OkHttpClient client;
  private final Gson gson = new Gson();

  public HttpClient(String baseUri, String apiKey, OkHttpClient client) {
    this.baseUri = baseUri.replaceAll("/$", "");
    this.apiKey = apiKey;
    this.client = client != null ? client : new OkHttpClient.Builder()
        .callTimeout(30, TimeUnit.SECONDS)
        .build();
  }

  public HttpClient(String baseUri, String apiKey) {
    this(baseUri, apiKey, null);
  }

  public Map<String, Object> get(String path, Map<String, Object> query) {
    return request("GET", path, query, null, false);
  }

  public Map<String, Object> post(String path, Map<String, Object> body) {
    return request("POST", path, null, body, false);
  }

  public Map<String, Object> postPublic(String path, Map<String, Object> body) {
    return request("POST", path, null, body, true);
  }

  public String baseUri() {
    return baseUri;
  }

  public Map<String, Object> put(String path, Map<String, Object> body) {
    return request("PUT", path, null, body, false);
  }

  public Map<String, Object> patch(String path, Map<String, Object> body) {
    return request("PATCH", path, null, body, false);
  }

  public Map<String, Object> delete(String path, Map<String, Object> query) {
    return request("DELETE", path, query, null, false);
  }

  public Map<String, Object> request(String method, String path, Map<String, Object> query, Map<String, Object> body) {
    return request(method, path, query, body, false);
  }

  public Map<String, Object> request(
      String method, String path, Map<String, Object> query, Map<String, Object> body, boolean isPublic) {
    String uri = baseUri + "/" + path.replaceFirst("^/", "");
    String qs = buildQuery(query);
    if (!qs.isEmpty()) {
      uri = uri + (uri.contains("?") ? "&" : "?") + qs;
    }

    Request.Builder builder = new Request.Builder()
        .url(uri)
        .header("Accept", "application/json");
    if (!isPublic && apiKey != null && !apiKey.isEmpty()) {
      builder.header("Authorization", "Bearer " + apiKey);
      builder.header("X-API-Token", apiKey);
    }

    if (body != null) {
      builder.method(method, RequestBody.create(gson.toJson(body), JSON));
    } else if ("POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method)) {
      builder.method(method, RequestBody.create("{}", JSON));
    } else {
      builder.method(method, null);
    }

    try (Response response = client.newCall(builder.build()).execute()) {
      ResponseBody responseBody = response.body();
      String raw = responseBody != null ? responseBody.string() : "";
      Object parsed = null;
      if (!raw.isEmpty()) {
        try {
          JsonElement el = JsonParser.parseString(raw);
          if (el.isJsonObject()) {
            parsed = gson.fromJson(el, MAP_TYPE);
          } else {
            parsed = raw;
          }
        } catch (RuntimeException e) {
          parsed = raw;
        }
      }

      if (!response.isSuccessful()) {
        throw new ApiException(messageFromBody(parsed, response.code()), response.code(), parsed);
      }
      if (parsed == null) {
        return Collections.emptyMap();
      }
      if (parsed instanceof String) {
        Map<String, Object> wrap = new LinkedHashMap<>();
        wrap.put("raw", parsed);
        return wrap;
      }
      @SuppressWarnings("unchecked")
      Map<String, Object> map = (Map<String, Object>) parsed;
      return map;
    } catch (IOException e) {
      throw new OmniderException(e.getMessage(), e);
    }
  }

  private static String buildQuery(Map<String, Object> query) {
    if (query == null || query.isEmpty()) {
      return "";
    }
    List<String> parts = new ArrayList<>();
    for (Map.Entry<String, Object> entry : query.entrySet()) {
      Object value = entry.getValue();
      if (value == null) {
        continue;
      }
      if (value instanceof Iterable<?> iterable) {
        for (Object item : iterable) {
          if (item == null) continue;
          parts.add(enc(entry.getKey()) + "=" + enc(String.valueOf(item)));
        }
      } else {
        parts.add(enc(entry.getKey()) + "=" + enc(String.valueOf(value)));
      }
    }
    return String.join("&", parts);
  }

  private static String enc(String value) {
    return URLEncoder.encode(value, StandardCharsets.UTF_8);
  }

  private static String messageFromBody(Object body, int status) {
    if (body instanceof Map<?, ?> map) {
      Object error = map.get("error");
      if (error instanceof String s && !s.isEmpty()) return s;
      Object message = map.get("message");
      if (message instanceof String s && !s.isEmpty()) return s;
    }
    if (body instanceof String s && !s.isEmpty()) return s;
    return "Omnider API request failed with status " + status;
  }
}
