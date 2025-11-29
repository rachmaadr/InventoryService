package service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * NOTE:
 * ! Uses Threadlocal cache to avoid repeated NumberFormat Creations
 * (NumberFormat is not thread-safe).
 * * Supports ID Locale, generic currency, accounting format, and compact style
 */
public class MoneyFormatter {
  private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");

  // ! cache key -> ThreadLocal<NumberFormat>
  private final Map<String, ThreadLocal<NumberFormat>> cache = new ConcurrentHashMap<>();

  private NumberFormat getFormatter(String key, Locale locale, boolean currency) {
    return cache
        .computeIfAbsent(key, k -> ThreadLocal
            .withInitial(() -> currency ? NumberFormat.getCurrencyInstance(locale) : NumberFormat.getInstance(locale)))
        .get();
  }

  /**
   * !NOTE:
   * *The code below is the BigDecimal format as Indonesian currency without a
   * fractional digits(e.g, Rp 5.000.000)
   * 
   * @param amount
   * @return
   */
  public String idCurrencyNoFraction(BigDecimal amount) {
    NumberFormat formatter = getFormatter("ID_CUR_NO_FRAC", ID_LOCALE, true);
    formatter.setMaximumFractionDigits(0);
    formatter.setMinimumFractionDigits(0);
    return formatter.format(amount);
  }

  /**
   * !NOTE:
   * *The code below is BigInteger format as Indonesian number without currency
   * symbol(e.g, "5.000.000")
   * 
   * @param amount
   * @return
   */
  public String idNumber(BigDecimal amount) {
    NumberFormat formatter = getFormatter("ID_NUM", ID_LOCALE, false);
    formatter.setMaximumFractionDigits(0);
    formatter.setMinimumFractionDigits(0);
    return formatter.format(amount);
  }

  /**
   * !NOTES:
   * *The code below is in Accounting format, meaning negative value are displayed
   * in brackets.
   * 
   * @param amount
   * @return
   */
  public String accounting(BigDecimal amount) {
    String formatted = idNumber(amount.abs());
    return amount.signum() < 0 ? "(" + formatted + ")" : formatted;
  }

  /**
   * !NOTE:
   * *The code below is a condensed format used for UI (e.g, 1.2juta, 500rb)
   * 
   * @param amount
   * @return
   */
  public String compactID(BigDecimal amount) {
    BigDecimal abs = amount.abs();
    BigDecimal billion = new BigDecimal("1000000000");
    BigDecimal million = new BigDecimal("1000000");
    BigDecimal thousand = new BigDecimal("1000");
    DecimalFormat oneDecimal = new DecimalFormat("#.#");
    if (abs.compareTo(billion) >= 0) {
      return oneDecimal.format(amount.divide(billion) + "M");
    } else if (abs.compareTo(million) >= 0) {
      return oneDecimal.format(amount.divide(million) + "jt");
    } else if (abs.compareTo(thousand) >= 0) {
      return oneDecimal.format(amount.divide(thousand) + "rb");
    } else {
      return idNumber(amount);
    }
  }
}