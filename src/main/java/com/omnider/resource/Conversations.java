package com.omnider.resource;

import com.omnider.http.HttpClient;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** @see omniderrest/routes/conversationRoutes.js */
public final class Conversations {
  private final HttpClient http;

  public Conversations(HttpClient http) {
    this.http = http;
  }

  public Map<String, Object> list(Map<String, Object> params) {
    Map<String, Object> query = new LinkedHashMap<>();
    if (params != null) {
      for (String key :
          new String[] {"page", "channel_id", "contact_id", "platform", "status", "search"}) {
        if (params.containsKey(key) && params.get(key) != null) {
          query.put(key, params.get(key));
        }
      }
      if (params.containsKey("unread") && params.get("unread") != null) {
        Object unread = params.get("unread");
        if (unread instanceof Boolean b) {
          query.put("unread", b ? "true" : "false");
        } else {
          query.put("unread", unread);
        }
      }
    }
    return http.get("/conversations", query);
  }

  public Map<String, Object> find(Map<String, Object> params) {
    Map<String, Object> query = new LinkedHashMap<>();
    if (params != null) {
      for (String key : new String[] {"contact_id", "phone", "channel_id"}) {
        if (params.containsKey(key) && params.get(key) != null) {
          query.put(key, params.get(key));
        }
      }
    }
    return http.get("/conversations/find", query);
  }

  public Map<String, Object> messages(String id, Map<String, Object> params) {
    Map<String, Object> query = new LinkedHashMap<>();
    if (params != null && params.containsKey("page") && params.get("page") != null) {
      query.put("page", params.get("page"));
    }
    return http.get(
        "/conversations/" + URLEncoder.encode(id, StandardCharsets.UTF_8) + "/messages", query);
  }

  public Map<String, Object> send(Map<String, Object> body) {
    return http.post("/conversations/send", body);
  }

  public Map<String, Object> assign(String id, Map<String, Object> body) {
    return http.patch(
        "/conversations/" + URLEncoder.encode(id, StandardCharsets.UTF_8) + "/assign", body);
  }

  public Map<String, Object> close(String id) {
    return http.patch(
        "/conversations/" + URLEncoder.encode(id, StandardCharsets.UTF_8) + "/close", null);
  }

  public Map<String, Object> reopen(String id) {
    return http.patch(
        "/conversations/" + URLEncoder.encode(id, StandardCharsets.UTF_8) + "/reopen", null);
  }

  public Map<String, Object> addLabel(String id, String labelId) {
    return http.put(
        "/conversations/"
            + URLEncoder.encode(id, StandardCharsets.UTF_8)
            + "/labels/"
            + URLEncoder.encode(labelId, StandardCharsets.UTF_8),
        null);
  }

  public Map<String, Object> removeLabel(String id, String labelId) {
    return http.delete(
        "/conversations/"
            + URLEncoder.encode(id, StandardCharsets.UTF_8)
            + "/labels/"
            + URLEncoder.encode(labelId, StandardCharsets.UTF_8),
        null);
  }
}
