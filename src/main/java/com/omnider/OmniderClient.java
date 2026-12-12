package com.omnider;

import com.omnider.error.OmniderException;
import com.omnider.http.HttpClient;
import com.omnider.resource.Contacts;
import okhttp3.OkHttpClient;

/** Omnider REST API client. */
public final class OmniderClient {
  public static final String DEFAULT_BASE_URI = "https://rest.omnider.com";

  private final String apiKey;
  private final String baseUri;
  private final Contacts contacts;

  public OmniderClient(String apiKey) {
    this(apiKey, DEFAULT_BASE_URI, null);
  }

  public OmniderClient(String apiKey, String baseUri) {
    this(apiKey, baseUri, null);
  }

  public OmniderClient(String apiKey, String baseUri, OkHttpClient httpClient) {
    if (apiKey == null || apiKey.isEmpty()) {
      throw new OmniderException("Omnider API key must not be empty.");
    }
    this.apiKey = apiKey;
    this.baseUri = baseUri == null ? DEFAULT_BASE_URI : baseUri.replaceAll("/$", "");
    HttpClient http = new HttpClient(this.baseUri, apiKey, httpClient);
    this.contacts = new Contacts(http);
  }

  public String getApiKey() {
    return apiKey;
  }

  public String getBaseUri() {
    return baseUri;
  }

  public Contacts contacts() {
    return contacts;
  }
}
