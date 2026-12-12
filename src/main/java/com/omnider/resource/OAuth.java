package com.omnider.resource;

import com.omnider.error.OmniderException;
import com.omnider.http.HttpClient;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** OAuth 2.1 Authorization Code + PKCE (S256). */
public final class OAuth {
  private static final String VERIFIER_ALPHABET =
      "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~";
  private static final Pattern VERIFIER_PATTERN = Pattern.compile("^[A-Za-z0-9\\-._~]+$");
  private static final SecureRandom RANDOM = new SecureRandom();

  private final HttpClient http;

  public OAuth(HttpClient http) {
    this.http = http;
  }

  /**
   * Build GET /oauth/authorize URL and PKCE material.
   *
   * @param params client_id, redirect_uri (required); scope, state, code_verifier (optional)
   * @return url, state, code_verifier, code_challenge
   */
  public Map<String, Object> createAuthorizationUrl(Map<String, Object> params) {
    if (params == null) {
      params = Map.of();
    }
    String clientId = trimString(params.get("client_id"));
    String redirectUri = trimString(params.get("redirect_uri"));
    if (clientId.isEmpty()) {
      throw new OmniderException("client_id is required.");
    }
    if (redirectUri.isEmpty()) {
      throw new OmniderException("redirect_uri is required.");
    }

    String state = trimString(params.get("state"));
    if (state.isEmpty()) {
      state = randomUrlSafe(32);
    }

    String verifier = trimString(params.get("code_verifier"));
    if (verifier.isEmpty()) {
      verifier = randomUrlSafe(64);
    }
    assertValidCodeVerifier(verifier);
    String challenge = codeChallengeS256(verifier);

    Map<String, String> query = new LinkedHashMap<>();
    query.put("response_type", "code");
    query.put("client_id", clientId);
    query.put("redirect_uri", redirectUri);
    query.put("state", state);
    query.put("code_challenge", challenge);
    query.put("code_challenge_method", "S256");

    if (params.containsKey("scope") && params.get("scope") != null && !"".equals(params.get("scope"))) {
      query.put("scope", normalizeScope(params.get("scope")));
    }

    String url = http.baseUri() + "/oauth/authorize?" + buildQuery(query);

    Map<String, Object> result = new LinkedHashMap<>();
    result.put("url", url);
    result.put("state", state);
    result.put("code_verifier", verifier);
    result.put("code_challenge", challenge);
    return result;
  }

  public Map<String, Object> exchangeCode(Map<String, Object> params) {
    if (params == null) {
      params = Map.of();
    }
    String code = trimString(params.get("code"));
    String redirectUri = trimString(params.get("redirect_uri"));
    String clientId = trimString(params.get("client_id"));
    String verifier = params.get("code_verifier") != null ? String.valueOf(params.get("code_verifier")) : "";

    if (code.isEmpty() || redirectUri.isEmpty() || clientId.isEmpty() || verifier.isEmpty()) {
      throw new OmniderException(
          "code, redirect_uri, client_id, and code_verifier are required.");
    }

    Map<String, Object> body = new LinkedHashMap<>();
    body.put("grant_type", "authorization_code");
    body.put("code", code);
    body.put("redirect_uri", redirectUri);
    body.put("client_id", clientId);
    body.put("code_verifier", verifier);
    return http.postPublic("/oauth/token", body);
  }

  public Map<String, Object> refresh(Map<String, Object> params) {
    if (params == null) {
      params = Map.of();
    }
    String refreshToken = trimString(params.get("refresh_token"));
    String clientId = trimString(params.get("client_id"));
    if (refreshToken.isEmpty() || clientId.isEmpty()) {
      throw new OmniderException("refresh_token and client_id are required.");
    }

    Map<String, Object> body = new LinkedHashMap<>();
    body.put("grant_type", "refresh_token");
    body.put("refresh_token", refreshToken);
    body.put("client_id", clientId);
    return http.postPublic("/oauth/token", body);
  }

  private static String normalizeScope(Object scope) {
    if (scope instanceof List<?> list) {
      StringBuilder sb = new StringBuilder();
      for (Object item : list) {
        if (item == null) continue;
        String part = String.valueOf(item).trim();
        if (!part.isEmpty()) {
          if (sb.length() > 0) sb.append(' ');
          sb.append(part);
        }
      }
      return sb.toString();
    }
    if (scope instanceof Iterable<?> iterable && !(scope instanceof String)) {
      StringBuilder sb = new StringBuilder();
      for (Object item : iterable) {
        if (item == null) continue;
        String part = String.valueOf(item).trim();
        if (!part.isEmpty()) {
          if (sb.length() > 0) sb.append(' ');
          sb.append(part);
        }
      }
      return sb.toString();
    }
    return String.valueOf(scope).trim();
  }

  private static void assertValidCodeVerifier(String verifier) {
    int len = verifier.length();
    if (len < 43 || len > 128 || !VERIFIER_PATTERN.matcher(verifier).matches()) {
      throw new OmniderException(
          "code_verifier must be 43–128 characters from [A-Za-z0-9-._~].");
    }
  }

  private static String codeChallengeS256(String verifier) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hash = digest.digest(verifier.getBytes(StandardCharsets.US_ASCII));
      return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
    } catch (NoSuchAlgorithmException e) {
      throw new OmniderException(e.getMessage(), e);
    }
  }

  private static String randomUrlSafe(int length) {
    StringBuilder out = new StringBuilder(length);
    for (int i = 0; i < length; i++) {
      out.append(VERIFIER_ALPHABET.charAt(RANDOM.nextInt(VERIFIER_ALPHABET.length())));
    }
    return out.toString();
  }

  private static String buildQuery(Map<String, String> query) {
    StringBuilder sb = new StringBuilder();
    boolean first = true;
    for (Map.Entry<String, String> entry : query.entrySet()) {
      if (!first) sb.append('&');
      first = false;
      sb.append(rawUrlEncode(entry.getKey())).append('=').append(rawUrlEncode(entry.getValue()));
    }
    return sb.toString();
  }

  private static String rawUrlEncode(String value) {
    return URLEncoder.encode(value, StandardCharsets.UTF_8)
        .replace("+", "%20")
        .replace("*", "%2A")
        .replace("%7E", "~");
  }

  private static String trimString(Object value) {
    if (value == null) return "";
    return String.valueOf(value).trim();
  }
}