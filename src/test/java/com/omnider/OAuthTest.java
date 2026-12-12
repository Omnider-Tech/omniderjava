package com.omnider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.omnider.error.OmniderException;
import java.net.URI;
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

class OAuthTest {
  private static final String RFC_VERIFIER = "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk";
  private static final String RFC_CHALLENGE = "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM";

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
    return new OmniderClient("", baseUri);
  }

  @Test
  void createAuthorizationUrlBuildsPkceS256Link() throws Exception {
    OmniderClient client = client();
    Map<String, Object> params = new LinkedHashMap<>();
    params.put("client_id", "omnider-mcp");
    params.put("redirect_uri", "https://app.example.com/oauth/callback");
    params.put("scope", List.of("contacts:list", "messages:send"));
    params.put("state", "demo-state");
    params.put("code_verifier", RFC_VERIFIER);

    Map<String, Object> result = client.oauth().createAuthorizationUrl(params);

    assertEquals(RFC_VERIFIER, result.get("code_verifier"));
    assertEquals(RFC_CHALLENGE, result.get("code_challenge"));
    assertEquals("demo-state", result.get("state"));

    URI uri = URI.create((String) result.get("url"));
    assertEquals("/oauth/authorize", uri.getPath());
    Map<String, String> query = parseQuery(uri.getRawQuery());
    assertEquals("code", query.get("response_type"));
    assertEquals("omnider-mcp", query.get("client_id"));
    assertEquals("https://app.example.com/oauth/callback", query.get("redirect_uri"));
    assertEquals("contacts:list messages:send", query.get("scope"));
    assertEquals("demo-state", query.get("state"));
    assertEquals(RFC_CHALLENGE, query.get("code_challenge"));
    assertEquals("S256", query.get("code_challenge_method"));
  }

  @Test
  void createAuthorizationUrlGeneratesStateAndVerifier() {
    OmniderClient client = client();
    Map<String, Object> result =
        client.oauth().createAuthorizationUrl(Map.of(
            "client_id", "my-app",
            "redirect_uri", "https://app.example.com/cb"));
    assertNotNull(result.get("state"));
    assertTrue(((String) result.get("state")).length() > 0);
    String verifier = (String) result.get("code_verifier");
    assertTrue(verifier.length() >= 43);
    assertTrue(verifier.length() <= 128);
    assertTrue(verifier.matches("^[A-Za-z0-9\\-._~]+$"));
    assertTrue(((String) result.get("url")).contains("code_challenge="));
  }

  @Test
  void createAuthorizationUrlRequiresClientId() {
    OmniderClient client = client();
    assertThrows(
        OmniderException.class,
        () ->
            client.oauth().createAuthorizationUrl(Map.of(
                "client_id", "",
                "redirect_uri", "https://app.example.com/cb")));
  }

  @Test
  void exchangeCodePostsTokenWithoutAuthHeaders() throws Exception {
    server.enqueue(
        new MockResponse()
            .setBody(
                "{\"access_token\":\"access-1\",\"token_type\":\"Bearer\","
                    + "\"expires_in\":3600,\"refresh_token\":\"refresh-1\"}")
            .addHeader("Content-Type", "application/json"));

    OmniderClient client = client();
    Map<String, Object> res =
        client.oauth().exchangeCode(Map.of(
            "code", "auth-code",
            "redirect_uri", "https://app.example.com/oauth/callback",
            "client_id", "omnider-mcp",
            "code_verifier", RFC_VERIFIER));

    assertEquals("access-1", res.get("access_token"));
    RecordedRequest request = server.takeRequest();
    assertEquals("POST", request.getMethod());
    assertEquals("/oauth/token", request.getPath());
    assertTrue(request.getHeader("Authorization") == null || request.getHeader("Authorization").isEmpty());
    assertTrue(request.getHeader("X-API-Token") == null || request.getHeader("X-API-Token").isEmpty());
    assertTrue(request.getBody().readUtf8().contains("\"grant_type\":\"authorization_code\""));
  }

  @Test
  void refreshPostsRefreshTokenGrant() throws Exception {
    server.enqueue(
        new MockResponse()
            .setBody("{\"access_token\":\"access-2\",\"token_type\":\"Bearer\"}")
            .addHeader("Content-Type", "application/json"));

    OmniderClient client = client();
    Map<String, Object> res =
        client.oauth().refresh(Map.of(
            "refresh_token", "refresh-1",
            "client_id", "omnider-mcp"));
    assertEquals("access-2", res.get("access_token"));
    RecordedRequest request = server.takeRequest();
    assertEquals("/oauth/token", request.getPath());
    assertTrue(request.getBody().readUtf8().contains("\"grant_type\":\"refresh_token\""));
  }

  @Test
  void clientAllowsEmptyApiKeyForOAuthBootstrap() {
    OmniderClient client = client();
    assertEquals("", client.getApiKey());
    assertNotNull(client.oauth());
  }

  private static Map<String, String> parseQuery(String rawQuery) {
    Map<String, String> map = new LinkedHashMap<>();
    if (rawQuery == null) return map;
    for (String part : rawQuery.split("&")) {
      int eq = part.indexOf('=');
      if (eq < 0) continue;
      String key = URLDecoder.decode(part.substring(0, eq), StandardCharsets.UTF_8);
      String value = URLDecoder.decode(part.substring(eq + 1), StandardCharsets.UTF_8);
      map.put(key, value);
    }
    return map;
  }
}