package com.omnider.resource;

import com.omnider.http.HttpClient;
import java.util.LinkedHashMap;
import java.util.Map;

/** @see omniderrest/routes/agentRoutes.js */
public final class Agents {
  private final HttpClient http;

  public Agents(HttpClient http) {
    this.http = http;
  }

  public Map<String, Object> list(Map<String, Object> params) {
    Map<String, Object> query = new LinkedHashMap<>();
    if (params != null) {
      for (String key : new String[] {"page", "department_id"}) {
        if (params.containsKey(key) && params.get(key) != null) {
          query.put(key, params.get(key));
        }
      }
    }
    return http.get("/agents", query);
  }
}