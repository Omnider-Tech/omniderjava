package com.omnider;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

class OmniderClientTest {
  @Test
  void constructsWithApiKey() {
    OmniderClient client = new OmniderClient("od_test_key");
    assertEquals("od_test_key", client.getApiKey());
    assertEquals(OmniderClient.DEFAULT_BASE_URI, client.getBaseUri());
    assertNotNull(client.contacts());
  }

  @Test
  void allowsEmptyApiKeyForOAuthBootstrap() {
    OmniderClient client = new OmniderClient("");
    assertEquals("", client.getApiKey());
    assertNotNull(client.oauth());
  }
}
