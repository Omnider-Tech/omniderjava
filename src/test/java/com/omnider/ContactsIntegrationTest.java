package com.omnider;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ContactsIntegrationTest {
  @BeforeAll
  static void loadEnv() throws IOException {
    Path env = Path.of(".env");
    if (!Files.isRegularFile(env)) {
      return;
    }
    for (String raw : Files.readAllLines(env)) {
      String line = raw.trim();
      if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
        continue;
      }
      int i = line.indexOf('=');
      String key = line.substring(0, i).trim();
      String value = line.substring(i + 1).trim();
      if ((value.startsWith("\"") && value.endsWith("\""))
          || (value.startsWith("'") && value.endsWith("'"))) {
        value = value.substring(1, value.length() - 1);
      }
      if (!key.isEmpty() && System.getenv(key) == null) {
        System.setProperty(key, value);
      }
    }
  }

  private static String env(String key) {
    String fromEnv = System.getenv(key);
    if (fromEnv != null && !fromEnv.isEmpty()) {
      return fromEnv;
    }
    return System.getProperty(key, "");
  }

  @Test
  void listContactsLive() {
    String token = env("OMNIDER_API_TOKEN");
    String base = env("OMNIDER_BASE_URI");
    assumeTrue(
        !token.isEmpty() && !base.isEmpty(),
        "Set OMNIDER_BASE_URI and OMNIDER_API_TOKEN in .env (see .env.example).");

    OmniderClient client = new OmniderClient(token, base);
    Map<String, Object> params = new HashMap<>();
    params.put("page", 1);
    Map<String, Object> response = client.contacts().list(params);
    assertTrue(Boolean.TRUE.equals(response.get("success")));
    assertInstanceOf(List.class, response.get("data"));
  }
}
