package plotly.element

import dataclass.{data, since}

@data(
  deprecatedSetters = true,
  deprecatedSettersMessage = "Use copy instead",
  deprecatedSettersSince = "0.9.0"
) final case class LocalDateTime(
    year: Int,
    month: Int,
    dayOfMonth: Int,
    hour: Int,
    minute: Int,
    second: Int,
    // fraction of second, in nanoseconds
    @since("0.9.0")
    nano: Int = 0
) {
  // years are written with at least 4 digits, like plotly.js expects, and fractions of seconds
  // only if there are some
  override def toString: String = {
    val base = f"$year%04d-$month%02d-$dayOfMonth%02d $hour%02d:$minute%02d:$second%02d"
    if (nano == 0) base
    else base + "." + f"$nano%09d".reverse.dropWhile(_ == '0').reverse
  }
}

object LocalDateTime extends PlotlyJavaTimeConversions {

  // only accepts digits (no sign, no spaces)
  private object IntStr {
    def unapply(s: String): Option[Int] =
      if (s.nonEmpty && s.length <= 9 && s.forall(c => c >= '0' && c <= '9')) Some(s.toInt)
      else None
  }

  // seconds, with an optional fraction of up to 9 digits, like 5 or 5.25 (5 s and 250000000 ns)
  private object SecondStr {
    def unapply(s: String): Option[(Int, Int)] =
      s.indexOf('.') match {
        case -1  => IntStr.unapply(s).map((_, 0))
        case idx =>
          val fraction = s.substring(idx + 1)
          for {
            sec  <- IntStr.unapply(s.substring(0, idx))
            nano <- IntStr.unapply(fraction) if fraction.length <= 9
          } yield (sec, nano * math.pow(10, 9 - fraction.length).toInt)
      }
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
      dt.second >= 0 && dt.second <= 59 &&
      dt.nano >= 0 && dt.nano <= 999999999

  /** Parses date-times like plotly.js writes them, like `2020-01-02 03:04:05`
    *
    * Also accepts `T` rather than a space between the date and the time (ISO 8601), fractions of
    * seconds (`2020-01-02 03:04:05.25`, up to nanoseconds), a time without seconds
    * (`2020-01-02 03:04`), and dates without time (`2020-01-02`, the time being midnight then). Returns `None` for malformed or out-of-range values (like a 13th month).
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
      case None    => Some((0, 0, 0, 0))
      case Some(t) =>
        t.split(":", -1) match {
          case Array(IntStr(h), IntStr(min), SecondStr(sec, nano)) => Some((h, min, sec, nano))
          case Array(IntStr(h), IntStr(min))                       => Some((h, min, 0, 0))
          case _                                                   => None
        }
    }
    for {
      (y, m, d)              <- dateOpt
      (h, min, second, nano) <- timeOpt
      dt = LocalDateTime(y, m, d, h, min, second, nano)
      if isValid(dt)
    } yield dt
  }
}
