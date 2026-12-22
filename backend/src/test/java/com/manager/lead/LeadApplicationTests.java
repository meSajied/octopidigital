package com.manager.lead;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.net.URI;
import java.net.http.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
 "spring.datasource.url=jdbc:h2:mem:testleads;DB_CLOSE_DELAY=-1",
 "spring.ai.openai.api-key=unused-local-key", "resend.api-key="
})
class LeadApplicationTests {
 @LocalServerPort int port;
 private final HttpClient client = HttpClient.newHttpClient();
 private HttpResponse<String> call(String method, String path, String body) throws Exception {
  var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
  if (body != null) builder.header("Content-Type", "application/json");
  return client.send(builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody() :
    HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
 }
 @Test void lifecycle() throws Exception {
  String json = "{\\"name\\":\\"Test Lead\\",\\"email\\":\\"test@example.com\\",\\"message\\":\\"Please schedule a demo\\"}";
  var created = call("POST", "/api/leads", json);
  assertEquals(201, created.statusCode());
  var node = new com.fasterxml.jackson.databind.ObjectMapper().readTree(created.body());
  long id = node.path("id").asLong();
  assertTrue(id > 0);
  assertEquals("HOT", node.path("aiCategory").asText());
  assertEquals(200, call("GET", "/api/leads/" + id, null).statusCode());
  assertTrue(call("GET", "/api/leads", null).body().contains("Test Lead"));
  assertEquals(400, call("POST", "/api/leads", "{\\"name\\":\\"\\",\\"email\\":\\"bad\\"}").statusCode());
  assertEquals(200, call("PUT", "/api/leads/" + id, json.replace("Test Lead", "Updated Lead")).statusCode());
  assertEquals(200, call("PATCH", "/api/leads/" + id + "/status", "{\\"status\\":\\"QUALIFIED\\"}").statusCode());
  assertEquals(400, call("PATCH", "/api/leads/" + id + "/status", "{\\"status\\":\\"INVALID\\"}").statusCode());
  assertEquals(204, call("DELETE", "/api/leads/" + id, null).statusCode());
  assertEquals(404, call("GET", "/api/leads/" + id, null).statusCode());
  assertEquals(404, call("DELETE", "/api/leads/" + id, null).statusCode());
 }
 @Test void cors() throws Exception {
  for (String origin : new String[]{"http://localhost:5173", "http://example.com"}) {
   var req = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/leads"))
    .header("Origin", origin).header("Access-Control-Request-Method", "POST")
    .method("OPTIONS", HttpRequest.BodyPublishers.noBody()).build();
   var response = client.send(req, HttpResponse.BodyHandlers.ofString());
   if (origin.contains("localhost")) {
    assertEquals(200, response.statusCode());
    assertEquals(origin, response.headers().firstValue("Access-Control-Allow-Origin").orElse(""));
   } else assertFalse(response.headers().firstValue("Access-Control-Allow-Origin").isPresent());
  }
 }
}
