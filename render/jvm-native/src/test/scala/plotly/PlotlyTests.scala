package plotly

import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path}

import plotly.Plotly._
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

  test("plotlyVersion is the plotly.js version, used in the CDN URL") {
    assert(Plotly.plotlyVersion.matches("[0-9]+\\.[0-9]+\\.[0-9]+.*"), Plotly.plotlyVersion)
    withTempDir { dir =>
      val f    = Plotly.plot(dir.resolve("plot.html").toString, Seq(Scatter(Seq(1.0))), Layout(), openInBrowser = false)
      val html = new String(Files.readAllBytes(f.toPath), StandardCharsets.UTF_8)
      assert(html.contains(s"https://cdn.plot.ly/plotly-${Plotly.plotlyVersion}.min.js"))
    }
  }

  private def withTempDir[T](f: Path => T): T = {
    val dir = Files.createTempDirectory("plotly-scala-tests")
    try f(dir)
    finally {
      def delete(f: java.io.File): Unit = {
        Option(f.listFiles()).toSeq.flatten.foreach(delete)
        Files.delete(f.toPath)
      }
      delete(dir.toFile)
    }
  }

  test("plot creates parent directories, and adds suffixes to file names if needed") {
    withTempDir { dir =>
      val path   = dir.resolve("a/b/plot.html").toString
      val traces = Seq(Scatter(Seq(1.0, 2.0)))
      val f1     = traces.plot(path, Layout(), Config(), useCdn = true, openInBrowser = false, addSuffixIfExists = true)
      val f2     = traces.plot(path, Layout(), Config(), useCdn = true, openInBrowser = false, addSuffixIfExists = true)
      assertEquals(f1.toPath, dir.resolve("a/b/plot.html"))
      assertEquals(f2.toPath, dir.resolve("a/b/plot-1.html"))
      val html = new String(Files.readAllBytes(f2.toPath), StandardCharsets.UTF_8)
      assert(html.contains("Plotly.newPlot('chart', data, layout, config);"))
      val res = scala.util.Try(
        Plotly.plot(path, traces, Layout(), openInBrowser = false, addSuffixIfExists = false)
      )
      assert(res.failed.toOption.exists(_.getMessage.contains("already exists")))
    }
  }

}
