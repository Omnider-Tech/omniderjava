package com.omnider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CatalogResourcesTest {
  private MockWebServer server;

  @BeforeEach
  void setUp() throws Exception {
    server = new MockWebServer();
    server.start();
  }

  @AfterEach
  void tearDown() throws Exception {
    server.shutdown();
  }

  private OmniderClient client() {
    String baseUri = server.url("/").toString().replaceAll("/$", "");
    return new OmniderClient("od_test", baseUri);
  }

  private MockResponse okList() {
    return new MockResponse()
        .setResponseCode(200)
        .addHeader("Content-Type", "application/json")
        .setBody(
            """
            {"success":true,"data":[{"id":"x1","name":"A"}],"meta":{"total":1,"page":1,"limit":500,"pages":1}}
            """);
  }

  private static Map<String, String> parseQuery(String query) {
    Map<String, String> result = new LinkedHashMap<>();
    if (query == null || query.isEmpty()) {
      return result;
    }
    for (String part : query.split("&")) {
      int eq = part.indexOf('=');
      if (eq < 0) continue;
      String key = URLDecoder.decode(part.substring(0, eq), StandardCharsets.UTF_8);
      String value = URLDecoder.decode(part.substring(eq + 1), StandardCharsets.UTF_8);
      result.put(key, value);
    }
    return result;
  }

  @Test
  void labelsList() throws Exception {
    server.enqueue(okList());
    OmniderClient client = client();
    Map<String, Object> res = client.labels().list(Map.of("page", 2));
    RecordedRequest req = server.takeRequest();
    assertEquals("GET", req.getMethod());
    assertEquals("/labels", req.getPath().split("\\?")[0]);
    assertEquals("2", parseQuery(req.getRequestUrl().query()).get("page"));
    @SuppressWarnings("unchecked")
    List<Map<String, Object>> data = (List<Map<String, Object>>) res.get("data");
    assertEquals("x1", data.get(0).get("id"));
  }

  @Test
  void departmentsList() throws Exception {
    server.enqueue(okList());
    OmniderClient client = client();
    client.departments().list(Map.of("page", 1));
    RecordedRequest req = server.takeRequest();
    assertEquals("/departments", req.getPath().split("\\?")[0]);
  }

  @Test
  void agentsListWithDepartment() throws Exception {
    server.enqueue(okList());
    OmniderClient client = client();
    Map<String, Object> params = new LinkedHashMap<>();
    params.put("page", 1);
    params.put("department_id", "dep1");
    client.agents().list(params);
    RecordedRequest req = server.takeRequest();
    assertEquals("/agents", req.getPath().split("\\?")[0]);
    assertEquals("dep1", parseQuery(req.getRequestUrl().query()).get("department_id"));
  }

  @Test
  void templatesListAndRetrieve() throws Exception {
    server.enqueue(okList());
    server.enqueue(
        new MockResponse()
            .setResponseCode(200)
            .addHeader("Content-Type", "application/json")
            .setBody("{\"success\":true,\"data\":{\"id\":\"t1\",\"title\":\"Hi\"}}"));
    OmniderClient client = client();
    Map<String, Object> params = new LinkedHashMap<>();
    params.put("page", 1);
    params.put("search", "siparis");
    params.put("message_type", "text");
    params.put("is_active", true);
    params.put("tag", "order");
    client.templates().list(params);
    RecordedRequest req = server.takeRequest();
    assertEquals("/templates", req.getPath().split("\\?")[0]);
    Map<String, String> q = parseQuery(req.getRequestUrl().query());
    assertEquals("siparis", q.get("search"));
    assertEquals("true", q.get("is_active"));
    assertEquals("order", q.get("tag"));

    Map<String, Object> detail = client.templates().retrieve("t1");
    RecordedRequest req2 = server.takeRequest();
    assertEquals("/templates/t1", req2.getPath());
    @SuppressWarnings("unchecked")
    Map<String, Object> data = (Map<String, Object>) detail.get("data");
    assertEquals("t1", data.get("id"));
    assertNotNull(detail);
  }

  @Test
  void whatsappTemplatesListAndRetrieve() throws Exception {
    server.enqueue(okList());
    server.enqueue(
        new MockResponse()
            .setResponseCode(200)
            .addHeader("Content-Type", "application/json")
            .setBody("{\"success\":true,\"data\":{\"id\":\"wt1\",\"name\":\"order\"}}"));
    OmniderClient client = client();
    Map<String, Object> params = new LinkedHashMap<>();
    params.put("channel_id", "ch_wa");
    params.put("page", 1);
    params.put("search", "siparis");
    params.put("language", "tr");
    params.put("meta_status", "APPROVED");
    params.put("local_status", "SUBMITTED");
    client.whatsappTemplates().list(params);
    RecordedRequest req = server.takeRequest();
    assertEquals("/whatsapp-templates", req.getPath().split("\\?")[0]);
    Map<String, String> q = parseQuery(req.getRequestUrl().query());
    assertEquals("ch_wa", q.get("channel_id"));
    assertEquals("APPROVED", q.get("meta_status"));

    Map<String, Object> detail = client.whatsappTemplates().retrieve("wt1");
    RecordedRequest req2 = server.takeRequest();
    assertEquals("/whatsapp-templates/wt1", req2.getPath());
    @SuppressWarnings("unchecked")
    Map<String, Object> data = (Map<String, Object>) detail.get("data");
    assertEquals("wt1", data.get("id"));
  }
}