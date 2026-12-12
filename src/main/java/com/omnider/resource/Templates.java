package com.omnider.resource;

import com.omnider.http.HttpClient;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** @see omniderrest/routes/templateRoutes.js */
public final class Templates {
  private final HttpClient http;

  public Templates(HttpClient http) {
    this.http = http;
  }

  public Map<String, Object> list(Map<String, Object> params) {
    Map<String, Object> query = new LinkedHashMap<>();
    if (params != null) {
      for (String key : new String[] {"page", "search", "message_type", "tag"}) {
        if (params.containsKey(key) && params.get(key) != null) {
          query.put(key, params.get(key));
        }
      }
      if (params.containsKey("is_active") && params.get("is_active") != null) {
        Object active = params.get("is_active");
        if (active instanceof Boolean b) {
          query.put("is_active", b ? "true" : "false");
        } else {
          query.put("is_active", active);
        }
      }
    }
    return http.get("/templates", query);
  }

  public Map<String, Object> retrieve(String id) {
    return http.get("/templates/" + URLEncoder.encode(id, StandardCharsets.UTF_8), null);
  }
}