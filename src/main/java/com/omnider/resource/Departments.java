package com.omnider.resource;

import com.omnider.http.HttpClient;
import java.util.LinkedHashMap;
import java.util.Map;

/** @see omniderrest/routes/departmentRoutes.js */
public final class Departments {
  private final HttpClient http;

  public Departments(HttpClient http) {
    this.http = http;
  }

  public Map<String, Object> list(Map<String, Object> params) {
    Map<String, Object> query = new LinkedHashMap<>();
    if (params != null && params.containsKey("page") && params.get("page") != null) {
      query.put("page", params.get("page"));
    }
    return http.get("/departments", query);
  }
}