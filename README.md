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
