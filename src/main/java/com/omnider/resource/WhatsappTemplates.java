package com.omnider.resource;

import com.omnider.http.HttpClient;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/** @see omniderrest/routes/whatsappTemplateRoutes.js */
public final class WhatsappTemplates {
  private final HttpClient http;

  public WhatsappTemplates(HttpClient http) {
    this.http = http;
  }

  public Map<String, Object> list(Map<String, Object> params) {
    Map<String, Object> query = new LinkedHashMap<>();
    if (params != null) {
      for (String key :
          new String[] {"channel_id", "page", "search", "language", "meta_status", "local_status"}) {
        if (params.containsKey(key) && params.get(key) != null) {
          query.put(key, params.get(key));
        }
      }
    }
    return http.get("/whatsapp-templates", query);
  }

  public Map<String, Object> retrieve(String id) {
    return http.get("/whatsapp-templates/" + URLEncoder.encode(id, StandardCharsets.UTF_8), null);
  }
}