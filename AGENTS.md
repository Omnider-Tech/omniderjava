# Agent notes — omniderjava

## Amaç

Maven artifact **`com.omnider:omnider`**: Omnider REST API Java 17+ client (kurumsal / JVM servisleri).

## Bağımsızlık

- `omnider-kotlin` ayrı paket; bu JAR’a Kotlin zorunlu bağımlılık yok.
- Diğer dil SDK’larına referans yok.

## Kimlik

| | |
|--|--|
| Maven | `com.omnider:omnider` |
| Java | **17+** |
| HTTP | OkHttp |
| Base URI | `https://rest.omnider.com` |

## Superpowers

Orta/büyük işlerde brainstorm → plan → TDD. Küçük fix’te atlanabilir.

## Kaynak gerçek

- `omniderweb2` API reference
- `omniderrest/routes/`

## Hedef klasör yapısı

```
omniderjava/
  src/main/java/com/omnider/
    OmniderClient.java
    http/HttpClient.java
    error/OmniderException.java
    error/ApiException.java
    resource/Contacts.java
    resource/Conversations.java
    resource/Emails.java
    …
  src/test/java/com/omnider/
  pom.xml
  README.md
  AGENTS.md
```

## Responses (v1)

- JSON → **`Map<String, Object>` / `List<?>`** (Jackson veya OkHttp + basit parse).
- Tam entity POJO ağacı v1’de zorunlu değil; bilinen alanlar için hafif POJO opsiyonel.
- Hata: checked veya unchecked `ApiException` + status + body map.

```java
Map<String, Object> res = client.contacts().list(params);
```

## Resource sırası

Http/Auth/Errors → Contacts → Conversations (+ send) → Emails → kalanlar.

## Kurallar

- `mvn test` yeşil.
- Nullability: mümkünse açık null check; Optional aşırı kullanma.
- Secrets commit etme.

## Commit

Kullanıcı istemeden commit/push yok.

## Integration tests

- Secrets: gitignored `.env` (see `.env.example`). Never commit tokens.
- Vars: `OMNIDER_BASE_URI`, `OMNIDER_API_TOKEN`, `OMNIDER_REFRESH_TOKEN`.
- Live tests skip when those vars are unset.
