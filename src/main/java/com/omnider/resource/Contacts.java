package com.omnider.resource;

import com.omnider.http.HttpClient;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** Contacts resource — mirrors omniderrest /contacts routes. */
public final class Contacts {
  private final HttpClient http;

  public Contacts(HttpClient http) {
    this.http = http;
  }

  public Map<String, Object> list(Map<String, Object> params) {
    Map<String, Object> query = new LinkedHashMap<>();
    if (params != null) {
      for (String key : new String[] {"page", "search", "channel_id", "platform"}) {
        if (params.containsKey(key) && params.get(key) != null) {
          query.put(key, params.get(key));
        }
      }
    }
    return http.get("/contacts", query);
  }

  public Map<String, Object> find(Map<String, Object> params) {
    Map<String, Object> query = new LinkedHashMap<>();
    if (params != null) {
      for (String key : new String[] {"phone", "whatsapp", "email"}) {
        if (params.containsKey(key) && params.get(key) != null) {
          query.put(key, params.get(key));
        }
      }
    }
    return http.get("/contacts/find", query);
  }

  public Map<String, Object> retrieve(String id) {
    return http.get("/contacts/" + URLEncoder.encode(id, StandardCharsets.UTF_8), null);
  }

  public Map<String, Object> create(Map<String, Object> body) {
    return http.post("/contacts", body);
  }

  public Map<String, Object> capture(Map<String, Object> body) {
    return http.post("/contacts/capture", body);
  }

  public Map<String, Object> update(String id, Map<String, Object> body) {
    return http.put("/contacts/" + URLEncoder.encode(id, StandardCharsets.UTF_8), body);
  }

  public Map<String, Object> upsert(Map<String, Object> body) {
    return http.put("/contacts/update", body);
  }
}
