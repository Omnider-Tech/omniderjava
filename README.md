# com.omnider:omnider

Official Java SDK for the Omnider REST API.

## Requirements

- Java **17+**
- Maven 3.9+

## Install

Maven:

```xml
<dependency>
  <groupId>com.omnider</groupId>
  <artifactId>omnider</artifactId>
  <version>0.1.0</version>
</dependency>
```

## Quick start

```java
import com.omnider.OmniderClient;

OmniderClient omnider = new OmniderClient(System.getenv().getOrDefault("OMNIDER_API_KEY", "od_..."));
System.out.println(omnider.getBaseUri());
```

## Develop

```bash
mvn test
```

## Package

| Field | Value |
|-------|-------|
| Maven | `com.omnider:omnider` |
| License | MIT |

## Contacts

| Method | HTTP |
|--------|------|
| `contacts.list` / `List` / `list` | `GET /contacts` |
| `contacts.find` | `GET /contacts/find` |
| `contacts.retrieve` | `GET /contacts/:id` |
| `contacts.create` | `POST /contacts` |
| `contacts.capture` | `POST /contacts/capture` |
| `contacts.update` | `PUT /contacts/:id` |
| `contacts.upsert` | `PUT /contacts/update` |

Auth: `Authorization: Bearer` + `X-API-Token`. Responses are native maps/dicts/objects.

## OAuth (Authorization Code + PKCE)

```text
oauth().createAuthorizationUrl  → GET /oauth/authorize (URL + PKCE)
oauth().exchangeCode              → POST /oauth/token (authorization_code)
oauth().refresh                   → POST /oauth/token (refresh_token)
```

```java
OmniderClient bootstrap = new OmniderClient("", "https://rest.omnider.com");
var auth = bootstrap.oauth().createAuthorizationUrl(Map.of(
    "client_id", "my-app",
    "redirect_uri", "https://app.example.com/oauth/callback",
    "scope", List.of("contacts:list")));
// Store auth.get("state") and auth.get("code_verifier") until callback.
```

Empty API key is allowed for OAuth bootstrap. Token endpoints are called without auth headers.

## Catalog resources (GET)

| Method | HTTP |
|--------|------|
| `labels().list` | `GET /labels` |
| `departments().list` | `GET /departments` |
| `agents().list` | `GET /agents` |
| `templates().list` / `retrieve` | `GET /templates`, `GET /templates/:id` |
| `whatsappTemplates().list` / `retrieve` | `GET /whatsapp-templates`, `GET /whatsapp-templates/:id` |

`campaigns.list` → `GET /campaigns` (`page`, `search`, `channel_id`, `status`, `is_active`).

`channels.list` / `connection` → `GET /channels`, `GET /channels/:id/connection`.

`appointments.availability` / `create` / `retrieve` / `cancel` → `GET /appointments/availability`, `POST /appointments`, `GET /appointments/:id`, `PATCH /appointments/:id`.

`calls.list` / `retrieve` / `dial` → `GET /calls`, `GET /calls/:id`, `POST /calls/dial`.

`messages.status` → `GET /messages/:id/status`.

`emails.list` / `find` / `messages` / `send` / `reply` / `status` → `GET /emails`, `GET /emails/find`, `GET /emails/:id/messages`, `POST /emails/send`, `POST /emails/:conversationId/reply`, `GET /emails/:id/status`.

`conversations.list` / `find` / `messages` / `send` / `assign` / `close` / `reopen` / `addLabel` / `removeLabel` → `GET /conversations`, `GET /conversations/find`, `GET /conversations/:id/messages`, `POST /conversations/send`, `PATCH /conversations/:id/assign`, `PATCH /conversations/:id/close`, `PATCH /conversations/:id/reopen`, `PUT /conversations/:id/labels/:labelId`, `DELETE /conversations/:id/labels/:labelId`.
