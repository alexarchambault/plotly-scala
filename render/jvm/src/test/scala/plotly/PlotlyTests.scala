package plotly

import plotly.layout._

class PlotlyTests extends munit.FunSuite {

  test("jsSnippet escapes things that would close the script element") {
    val trace = Scatter(Seq(1.0)).updated(name = "</script><script>alert(1)</script>")
    val js    = Plotly.jsSnippet(
      "div\n</script>",
      Seq(trace),
      Layout().updated(title = "</script>"),
      Config()
    )
    assert(!js.contains("</script>"))
    assert(!js.contains("div\n"))
    // not using triple-quoted strings, as Scala 2.12 processes the unicode escapes in those
    assert(js.contains("Plotly.newPlot('div\\n\\u003c/script>', data, layout, config);"))
    assert(js.contains("\"name\":\"\\u003c/script>\\u003cscript>alert(1)\\u003c/script>\""))
  }

}
