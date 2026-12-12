package com.omnider.resource;

import com.omnider.http.HttpClient;
import java.util.LinkedHashMap;
import java.util.Map;

/** @see omniderrest/routes/labelRoutes.js */
public final class Labels {
  private final HttpClient http;

  public Labels(HttpClient http) {
    this.http = http;
  }

  public Map<String, Object> list(Map<String, Object> params) {
    Map<String, Object> query = new LinkedHashMap<>();
    if (params != null && params.containsKey("page") && params.get("page") != null) {
      query.put("page", params.get("page"));
    }
    return http.get("/labels", query);
  }
}