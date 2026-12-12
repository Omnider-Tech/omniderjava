package com.omnider;

import com.omnider.http.HttpClient;
import com.omnider.resource.Agents;
import com.omnider.resource.Appointments;
import com.omnider.resource.Calls;
import com.omnider.resource.Campaigns;
import com.omnider.resource.Channels;
import com.omnider.resource.Contacts;
import com.omnider.resource.Conversations;
import com.omnider.resource.Departments;
import com.omnider.resource.Emails;
import com.omnider.resource.Labels;
import com.omnider.resource.Messages;
import com.omnider.resource.OAuth;
import com.omnider.resource.Templates;
import com.omnider.resource.WhatsappTemplates;
import okhttp3.OkHttpClient;

/** Omnider REST API client. */
public final class OmniderClient {
  public static final String DEFAULT_BASE_URI = "https://rest.omnider.com";

  private final String apiKey;
  private final String baseUri;
  private final Contacts contacts;
  private final OAuth oauth;
  private final Labels labels;
  private final Departments departments;
  private final Agents agents;
  private final Templates templates;
  private final WhatsappTemplates whatsappTemplates;
  private final Campaigns campaigns;
  private final Channels channels;
  private final Appointments appointments;
  private final Calls calls;
  private final Messages messages;
  private final Emails emails;
  private final Conversations conversations;

  public OmniderClient(String apiKey) {
    this(apiKey, DEFAULT_BASE_URI, null);
  }

  public OmniderClient(String apiKey, String baseUri) {
    this(apiKey, baseUri, null);
  }

  public OmniderClient(String apiKey, String baseUri, OkHttpClient httpClient) {
    this.apiKey = apiKey == null ? "" : apiKey;
    this.baseUri = baseUri == null ? DEFAULT_BASE_URI : baseUri.replaceAll("/$", "");
    HttpClient http = new HttpClient(this.baseUri, this.apiKey, httpClient);
    this.contacts = new Contacts(http);
    this.oauth = new OAuth(http);
    this.labels = new Labels(http);
    this.departments = new Departments(http);
    this.agents = new Agents(http);
    this.templates = new Templates(http);
    this.whatsappTemplates = new WhatsappTemplates(http);
    this.campaigns = new Campaigns(http);
    this.channels = new Channels(http);
    this.appointments = new Appointments(http);
    this.calls = new Calls(http);
    this.messages = new Messages(http);
    this.emails = new Emails(http);
    this.conversations = new Conversations(http);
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

  public OAuth oauth() {
    return oauth;
  }

  public Labels labels() {
    return labels;
  }

  public Departments departments() {
    return departments;
  }

  public Agents agents() {
    return agents;
  }

  public Templates templates() {
    return templates;
  }

  public WhatsappTemplates whatsappTemplates() {
    return whatsappTemplates;
  }

  public Campaigns campaigns() {
    return campaigns;
  }

  public Channels channels() {
    return channels;
  }

  public Appointments appointments() {
    return appointments;
  }

  public Calls calls() {
    return calls;
  }

  public Messages messages() {
    return messages;
  }

  public Emails emails() {
    return emails;
  }

  public Conversations conversations() {
    return conversations;
  }
}
