package br.com.personalfighters.service;

import br.com.personalfighters.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.sql.Date;
import java.util.*;

/**
 * Cada país tem o seu OPUS: a busca, o mapa e o ranking mostram só os profissionais do país que a pessoa está vendo.
 * Um profissional de outro país só aparece quando está em viagem (modo viagem) para este país,
 * ou quando atende por vídeo e ligou "atendo online em outros países".
 */
@Service
@RequiredArgsConstructor
public class MarketCountry {

  private final JdbcTemplate jdbc;

  /** "es" → "ES"; qualquer coisa que não seja um código de 2 letras → null. */
  public static String valid(String c) {
    return c != null && c.trim().matches("[A-Za-z]{2}") ? c.trim().toUpperCase(Locale.ROOT) : null;
  }

  /** País enviado pelo app no cabeçalho X-Country (o escolhido no cartão "Idioma · País · Moeda"). */
  public static String fromHeader() {
    try {
      ServletRequestAttributes a = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
      return a == null ? null : valid(a.getRequest().getHeader("X-Country"));
    } catch (Exception e) {
      return null;
    }
  }

  /** País da conta (o escolhido no cadastro). Contas antigas: Brasil. */
  public String ofUser(Long id) {
    if (id == null) return "BR";
    try {
      String c = jdbc.queryForObject("SELECT COALESCE(country, 'BR') FROM user_ WHERE id = ?", String.class, id);
      return c == null ? "BR" : c;
    } catch (Exception e) {
      return "BR";
    }
  }

  /** País do OPUS que a pessoa está vendo agora: o escolhido no app; sem ele, o da conta. */
  public String current(User me) {
    String h = fromHeader();
    return h != null ? h : ofUser(me == null ? null : me.getId());
  }

  /** Viagem de hoje: onde o profissional está atendendo. */
  public static final class Trip {
    public final double lat, lng, radiusKm;
    public final String country;
    public final boolean hideHome;
    public final Double rate;
    Trip(double lat, double lng, double radiusKm, String country, boolean hideHome, Double rate) {
      this.lat = lat; this.lng = lng; this.radiusKm = radiusKm; this.country = country; this.hideHome = hideHome; this.rate = rate;
    }
  }

  /** Profissionais em viagem hoje (um por profissional). */
  public Map<Long, Trip> tripsToday() {
    Map<Long, Trip> out = new HashMap<>();
    for (Map<String, Object> t : jdbc.queryForList(
        "SELECT professional_id, lat, lng, radius_km, country, hide_home, hourly_rate FROM professional_trip_ WHERE ? BETWEEN start_date AND end_date AND lat IS NOT NULL",
        Date.valueOf(AreaService.today()))) {
      long id = ((Number) t.get("professional_id")).longValue();
      out.put(id, new Trip(n(t.get("lat")), n(t.get("lng")), t.get("radius_km") == null ? 25 : n(t.get("radius_km")),
          valid(Objects.toString(t.get("country"), null)), Boolean.TRUE.equals(t.get("hide_home")),
          t.get("hourly_rate") == null ? null : n(t.get("hourly_rate"))));
    }
    return out;
  }

  /** País de cada profissional da lista, numa consulta só. */
  public Map<Long, String> countries(Collection<Long> ids) {
    Map<Long, String> out = new HashMap<>();
    if (ids.isEmpty()) return out;
    String in = String.join(",", ids.stream().map(String::valueOf).toArray(String[]::new));
    for (Map<String, Object> r : jdbc.queryForList("SELECT id, COALESCE(country, 'BR') AS c FROM user_ WHERE id IN (" + in + ")"))
      out.put(((Number) r.get("id")).longValue(), Objects.toString(r.get("c"), "BR"));
    return out;
  }

  /** Quem atende por vídeo e aceita clientes de outros países. */
  public Set<Long> onlineAbroad(Collection<Long> ids) {
    if (ids.isEmpty()) return Set.of();
    String in = String.join(",", ids.stream().map(String::valueOf).toArray(String[]::new));
    return new HashSet<>(jdbc.queryForList(
        "SELECT professional_id FROM professional_area_ WHERE professional_id IN (" + in + ") AND COALESCE(online_abroad, FALSE) = TRUE AND service_modes LIKE '%ONLINE%'",
        Long.class));
  }

  private static double n(Object o) { return o instanceof Number ? ((Number) o).doubleValue() : 0; }
}
