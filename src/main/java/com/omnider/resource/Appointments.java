package com.omnider.resource;

import com.omnider.http.HttpClient;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** @see omniderrest/routes/appointmentRoutes.js */
public final class Appointments {
  private final HttpClient http;

  public Appointments(HttpClient http) {
    this.http = http;
  }

  public Map<String, Object> availability(Map<String, Object> params) {
    Map<String, Object> query = new LinkedHashMap<>();
    if (params != null && params.containsKey("date") && params.get("date") != null) {
      query.put("date", params.get("date"));
    }
    return http.get("/appointments/availability", query);
  }

  public Map<String, Object> create(Map<String, Object> body) {
    return http.post("/appointments", body);
  }

  public Map<String, Object> retrieve(String id) {
    return http.get("/appointments/" + URLEncoder.encode(id, StandardCharsets.UTF_8), null);
  }

  /** PATCH /appointments/:id — defaults to status=cancelled when body is null. */
  public Map<String, Object> cancel(String id, Map<String, Object> body) {
    Map<String, Object> payload = body;
    if (payload == null) {
      payload = new LinkedHashMap<>();
      payload.put("status", "cancelled");
    }
    return http.patch(
        "/appointments/" + URLEncoder.encode(id, StandardCharsets.UTF_8), payload);
  }

  public Map<String, Object> cancel(String id) {
    return cancel(id, null);
  }
}
