package plotly.element

import plotly.element.LocalDateTime.UnsafeImplicitConversions._
import plotly.element.{LocalDateTime => PlotlyLocalDateTime}

class LocalDateTimeTests extends munit.FunSuite {

  test("JavaTime conversions should convert java.time.LocalDateTime to Plotly LocalDateTime") {
    val javaLocalDateTime   = java.time.LocalDateTime.parse("2020-04-18T14:52:52")
    val plotlyLocalDateTime = PlotlyLocalDateTime(2020, 4, 18, 14, 52, 52)

    assertEquals(javaLocalDateTime: PlotlyLocalDateTime, plotlyLocalDateTime)
  }

  test("JavaTime conversions should convert java.time.Instant to Plotly LocalDateTime using UTC") {
    val javaInstant         = java.time.Instant.parse("2020-04-18T14:52:52Z")
    val plotlyLocalDateTime = PlotlyLocalDateTime(2020, 4, 18, 14, 52, 52)

    assertEquals(javaInstant: PlotlyLocalDateTime, plotlyLocalDateTime)
  }

  test("JavaTime conversions should convert java.time.OffsetDateTime to Plotly LocalDateTime") {
    val javaOffsetDateTime  = java.time.OffsetDateTime.parse("2020-04-18T14:52:52+10:00")
    val plotlyLocalDateTime = PlotlyLocalDateTime(2020, 4, 18, 14, 52, 52)

    assertEquals(javaOffsetDateTime: PlotlyLocalDateTime, plotlyLocalDateTime)
  }

  test("JavaTime conversions should convert java.time.ZonedDateTime to Plotly LocalDateTime") {
    val javaOffsetDateTime  = java.time.ZonedDateTime.parse("2020-04-18T14:52:52+10:00[Australia/Melbourne]")
    val plotlyLocalDateTime = PlotlyLocalDateTime(2020, 4, 18, 14, 52, 52)

    assertEquals(javaOffsetDateTime: PlotlyLocalDateTime, plotlyLocalDateTime)
  }

  test("JavaTime conversions should convert java.time.LocalDate to Plotly LocalDateTime") {
    val javaLocalDate       = java.time.LocalDate.parse("2020-04-18")
    val plotlyLocalDateTime = PlotlyLocalDateTime(2020, 4, 18, 0, 0, 0)

    assertEquals(javaLocalDate: PlotlyLocalDateTime, plotlyLocalDateTime)
  }

  test("parse should accept the formats of plotly.js") {
    assertEquals(PlotlyLocalDateTime.parse("2020-01-02 03:04:05"), Some(PlotlyLocalDateTime(2020, 1, 2, 3, 4, 5)))
    assertEquals(PlotlyLocalDateTime.parse("2020-01-02T03:04:05"), Some(PlotlyLocalDateTime(2020, 1, 2, 3, 4, 5)))
    assertEquals(PlotlyLocalDateTime.parse("2020-01-02 03:04"), Some(PlotlyLocalDateTime(2020, 1, 2, 3, 4, 0)))
    assertEquals(PlotlyLocalDateTime.parse("2020-01-02"), Some(PlotlyLocalDateTime(2020, 1, 2, 0, 0, 0)))
    assertEquals(PlotlyLocalDateTime.parse("2020-02-29"), Some(PlotlyLocalDateTime(2020, 2, 29, 0, 0, 0)))
  }

  test("parse should reject malformed and out-of-range values") {
    for (
      s <- Seq(
             "",
             "2020",
             "2020-01",
             "2020-99-99 99:99:99",
             "2020-13-01",
             "2020-00-01",
             "2021-02-29",
             "2020-04-31",
             "2020-01-01 24:00:00",
             "2020-01-01 12:60",
             "2020-01-01 12:00:60",
             "2020-01-01 ",
             "2020--1-01",
             "2020-+1-01",
             "2020-01-01 12:00:00:00",
             "a-b-c"
           )
    )
      assertEquals(PlotlyLocalDateTime.parse(s), None, s)
  }

  test("toString should pad years to 4 digits") {
    assertEquals(PlotlyLocalDateTime(500, 1, 2, 3, 4, 5).toString, "0500-01-02 03:04:05")
    assertEquals(PlotlyLocalDateTime.parse("0500-01-02 03:04:05"), Some(PlotlyLocalDateTime(500, 1, 2, 3, 4, 5)))
  }

  test("fractions of seconds should be read, written, and converted from java.time") {
    val dt = PlotlyLocalDateTime(2020, 1, 2, 3, 4, 5, 250000000)
    assertEquals(dt.toString, "2020-01-02 03:04:05.25")
    assertEquals(PlotlyLocalDateTime.parse("2020-01-02 03:04:05.25"), Some(dt))
    assertEquals(PlotlyLocalDateTime.parse("2020-01-02T03:04:05.000000001").map(_.nano), Some(1))
    assertEquals(PlotlyLocalDateTime.parse("2020-01-02 03:04:05."), None)
    assertEquals(PlotlyLocalDateTime.parse("2020-01-02 03:04:05.1234567891"), None)
    assertEquals(java.time.Instant.parse("2020-01-02T03:04:05.25Z"): PlotlyLocalDateTime, dt)
    assertEquals(PlotlyLocalDateTime(2020, 1, 2, 3, 4, 5).toString, "2020-01-02 03:04:05")
  }

}
