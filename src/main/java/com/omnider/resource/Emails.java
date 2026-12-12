package com.omnider.resource;

import com.omnider.http.HttpClient;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** @see omniderrest/routes/emailRoutes.js */
public final class Emails {
  private final HttpClient http;

  public Emails(HttpClient http) {
    this.http = http;
  }

  public Map<String, Object> list(Map<String, Object> params) {
    Map<String, Object> query = new LinkedHashMap<>();
    if (params != null) {
      for (String key :
          new String[] {"page", "channel_id", "contact_id", "status", "search", "platform"}) {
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
    return http.get("/emails", query);
  }

  public Map<String, Object> find(Map<String, Object> params) {
    Map<String, Object> query = new LinkedHashMap<>();
    if (params != null) {
      for (String key : new String[] {"contact_id", "email", "channel_id"}) {
        if (params.containsKey(key) && params.get(key) != null) {
          query.put(key, params.get(key));
        }
      }
    }
    return http.get("/emails/find", query);
  }

  public Map<String, Object> messages(String id, Map<String, Object> params) {
    Map<String, Object> query = new LinkedHashMap<>();
    if (params != null && params.containsKey("page") && params.get("page") != null) {
      query.put("page", params.get("page"));
    }
    return http.get(
        "/emails/" + URLEncoder.encode(id, StandardCharsets.UTF_8) + "/messages", query);
  }

  public Map<String, Object> send(Map<String, Object> body) {
    return http.post("/emails/send", body);
  }

  public Map<String, Object> reply(String conversationId, Map<String, Object> body) {
    return http.post(
        "/emails/" + URLEncoder.encode(conversationId, StandardCharsets.UTF_8) + "/reply",
        body);
  }

  public Map<String, Object> status(String id) {
    return http.get(
        "/emails/" + URLEncoder.encode(id, StandardCharsets.UTF_8) + "/status", null);
  }
}
