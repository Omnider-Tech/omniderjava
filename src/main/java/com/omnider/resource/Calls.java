package com.omnider.resource;

import com.omnider.http.HttpClient;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** @see omniderrest/routes/callRoutes.js */
public final class Calls {
  private final HttpClient http;

  public Calls(HttpClient http) {
    this.http = http;
  }

  public Map<String, Object> list(Map<String, Object> params) {
    Map<String, Object> query = new LinkedHashMap<>();
    if (params != null) {
      for (String key :
          new String[] {"page", "limit", "channel_id", "direction", "status", "from", "to"}) {
        if (params.containsKey(key) && params.get(key) != null) {
          query.put(key, params.get(key));
        }
      }
    }
    return http.get("/calls", query);
  }

  public Map<String, Object> retrieve(String id) {
    return http.get("/calls/" + URLEncoder.encode(id, StandardCharsets.UTF_8), null);
  }

  public Map<String, Object> dial(Map<String, Object> body) {
    return http.post("/calls/dial", body);
  }
}
