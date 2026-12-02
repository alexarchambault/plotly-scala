package plotly.element

import dataclass.data

@data(
  deprecatedSetters = true,
  deprecatedSettersMessage = "Use copy instead",
  deprecatedSettersSince = "0.8.6"
) final case class LocalDateTime(
    year: Int,
    month: Int,
    dayOfMonth: Int,
    hour: Int,
    minute: Int,
    second: Int
) {
  // years are written with at least 4 digits, like plotly.js expects
  override def toString: String =
    f"$year%04d-$month%02d-$dayOfMonth%02d $hour%02d:$minute%02d:$second%02d"
}

object LocalDateTime extends PlotlyJavaTimeConversions {

  // only accepts digits (no sign, no spaces)
  private object IntStr {
    def unapply(s: String): Option[Int] =
      if (s.nonEmpty && s.length <= 9 && s.forall(c => c >= '0' && c <= '9')) Some(s.toInt)
      else None
  }

  private def isLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || year % 400 == 0

  private def daysInMonth(year: Int, month: Int): Int =
    month match {
      case 2              => if (isLeapYear(year)) 29 else 28
      case 4 | 6 | 9 | 11 => 30
      case _              => 31
    }

  private def isValid(dt: LocalDateTime): Boolean =
    dt.year >= 0 && dt.year <= 9999 &&
      dt.month >= 1 && dt.month <= 12 &&
      dt.dayOfMonth >= 1 && dt.dayOfMonth <= daysInMonth(dt.year, dt.month) &&
      dt.hour >= 0 && dt.hour <= 23 &&
      dt.minute >= 0 && dt.minute <= 59 &&
      dt.second >= 0 && dt.second <= 59

  /** Parses date-times like plotly.js writes them, like `2020-01-02 03:04:05`
    *
    * Also accepts `T` rather than a space between the date and the time (ISO 8601), a time without
    * seconds (`2020-01-02 03:04`), and dates without time (`2020-01-02`, the time being midnight
    * then). Returns `None` for malformed or out-of-range values (like a 13th month).
    */
  def parse(s: String): Option[LocalDateTime] = {
    val (datePart, timePartOpt) = s.indexWhere(c => c == ' ' || c == 'T') match {
      case -1  => (s, None)
      case idx => (s.substring(0, idx), Some(s.substring(idx + 1)))
    }
    val dateOpt = datePart.split("-", -1) match {
      case Array(IntStr(y), IntStr(m), IntStr(d)) => Some((y, m, d))
      case _                                      => None
    }
    val timeOpt = timePartOpt match {
      case None    => Some((0, 0, 0))
      case Some(t) =>
        t.split(":", -1) match {
          case Array(IntStr(h), IntStr(min), IntStr(sec)) => Some((h, min, sec))
          case Array(IntStr(h), IntStr(min))              => Some((h, min, 0))
          case _                                          => None
        }
    }
    for {
      (y, m, d)        <- dateOpt
      (h, min, second) <- timeOpt
      dt = LocalDateTime(y, m, d, h, min, second)
      if isValid(dt)
    } yield dt
  }
}
