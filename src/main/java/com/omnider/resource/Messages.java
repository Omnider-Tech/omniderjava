package com.omnider.resource;

import com.omnider.http.HttpClient;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** @see omniderrest/routes/messageRoutes.js */
public final class Messages {
  private final HttpClient http;

  public Messages(HttpClient http) {
    this.http = http;
  }

  public Map<String, Object> status(String id) {
    return http.get(
        "/messages/" + URLEncoder.encode(id, StandardCharsets.UTF_8) + "/status", null);
  }
}
