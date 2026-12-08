package br.com.personalfighters.config;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Mantém o servidor acordado no plano gratuito do Render.
 * O Render desliga o servidor depois de 15 minutos sem acesso; a cada 10 minutos
 * o próprio servidor acessa o seu endereço público, que conta como acesso.
 * Só funciona quando a variável RENDER_EXTERNAL_URL existe (o Render cria sozinho).
 */
@Component
public class KeepAwake {

  private static final Logger log = LoggerFactory.getLogger(KeepAwake.class);

  private final String url;
  private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();

  public KeepAwake() {
    String base = System.getenv("RENDER_EXTERNAL_URL");
    String off = System.getenv("KEEP_AWAKE");
    this.url = base == null || base.isBlank() || "false".equalsIgnoreCase(off)
        ? null
        : base.replaceAll("/+$", "") + "/actuator/health";
  }

  @Scheduled(initialDelay = 120_000, fixedDelay = 600_000)
  public void ping() {
    if (url == null) return;
    try {
      HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(30)).GET().build();
      client.send(req, HttpResponse.BodyHandlers.discarding());
    } catch (Exception e) {
      log.debug("Acesso para manter o servidor acordado falhou: {}", e.getMessage());
    }
  }
}
