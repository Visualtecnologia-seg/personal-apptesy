package br.com.personalfighters.util;

import java.util.Map;

/** Moeda de cada país (cada profissional cobra na moeda do país dele). */
public final class Currencies {
  private Currencies() { }

  private static final String EUR = "EUR";
  private static final Map<String, String> BY_COUNTRY = Map.ofEntries(
      Map.entry("BR", "BRL"), Map.entry("US", "USD"), Map.entry("CA", "CAD"), Map.entry("GB", "GBP"), Map.entry("MX", "MXN"),
      Map.entry("AR", "ARS"), Map.entry("BO", "BOB"), Map.entry("CL", "CLP"), Map.entry("CO", "COP"), Map.entry("CR", "CRC"),
      Map.entry("CU", "CUP"), Map.entry("EC", "USD"), Map.entry("SV", "USD"), Map.entry("GT", "GTQ"), Map.entry("HN", "HNL"),
      Map.entry("NI", "NIO"), Map.entry("PA", "PAB"), Map.entry("PY", "PYG"), Map.entry("PE", "PEN"), Map.entry("PR", "USD"),
      Map.entry("DO", "DOP"), Map.entry("UY", "UYU"), Map.entry("VE", "VES"), Map.entry("CH", "CHF"), Map.entry("PL", "PLN"),
      Map.entry("RO", "RON"), Map.entry("CZ", "CZK"), Map.entry("HU", "HUF"), Map.entry("SE", "SEK"), Map.entry("DK", "DKK"),
      Map.entry("NO", "NOK"), Map.entry("IS", "ISK"), Map.entry("BG", "BGN"), Map.entry("UA", "UAH"),
      Map.entry("PT", EUR), Map.entry("ES", EUR), Map.entry("FR", EUR), Map.entry("DE", EUR), Map.entry("AT", EUR), Map.entry("IT", EUR),
      Map.entry("NL", EUR), Map.entry("BE", EUR), Map.entry("LU", EUR), Map.entry("IE", EUR), Map.entry("GR", EUR), Map.entry("CY", EUR),
      Map.entry("SK", EUR), Map.entry("FI", EUR), Map.entry("EE", EUR), Map.entry("LV", EUR), Map.entry("LT", EUR), Map.entry("HR", EUR),
      Map.entry("SI", EUR), Map.entry("MT", EUR));

  public static String of(String country) {
    return country == null ? "BRL" : BY_COUNTRY.getOrDefault(country.toUpperCase(), "USD");
  }
}
