package plotly
package doc

import java.io.{ByteArrayOutputStream, File, InputStream}
import java.lang.{Double => JDouble}
import java.nio.file.Files
import com.github.plokhotnyuk.jsoniter_scala.core.readFromString
import plotly.layout.Layout
import org.mozilla.javascript._
import plotly.element.HoverInfo
import plotly.element.HoverInfo.{X, Y, Z}
import plotly.element.ColorModel._

import scala.util.Try
import scala.util.matching.Regex

object DocumentationTests {

  import plotly.Codecs._

  private def readFully(is: InputStream): Array[Byte] = {
    val buffer = new ByteArrayOutputStream()
    val data   = Array.ofDim[Byte](16384)

    var nRead = is.read(data, 0, data.length)
    while (nRead != -1) {
      buffer.write(data, 0, nRead)
      nRead = is.read(data, 0, data.length)
    }

    buffer.flush()
    buffer.toByteArray
  }

  def load(path: String): String = {

    val cl      = getClass.getClassLoader // resources should be in the same JAR as this, so same loader
    val resPath = s"plotly/doc/$path"
    val is      = cl.getResourceAsStream(resPath)

    if (is == null)
      throw new NoSuchElementException(s"Resource $resPath")

    val res =
      try readFully(is)
      finally is.close()

    new String(res, "UTF-8")
  }

  def resourceTrace(res: String): Trace = {
    val dataStr = load(res)
    Try(readFromString[Trace](dataStr)).fold(err => throw new Exception(res, err), identity)
  }

  def resourceLayout(res: String): Layout = {
    val dataStr = load(res)
    Try(readFromString[Layout](dataStr)).fold(err => throw new Exception(res, err), identity)
  }

  private class Plotly extends plotly.doc.Plotly {

    var dataOpt   = Option.empty[Object]
    var layoutOpt = Option.empty[Object]

    def newPlot(div: String, data: Object, layout: Object, other: Object): Unit = {
      dataOpt = Option(data)
      layoutOpt = Option(layout)
    }

    def newPlot(div: String, data: Object, layout: Object): Unit = {
      dataOpt = Option(data)
      layoutOpt = Option(layout)
    }

    def newPlot(div: String, data: Object): Unit = {
      dataOpt = Option(data)
    }

    def plot(div: String, data: Object, layout: Object): Unit =
      newPlot(div, data, layout)
    def plot(div: String, data: Object): Unit =
      newPlot(div, data)

    def result(cx: Context, scope: ScriptableObject): (Seq[ujson.Value], Option[ujson.Value]) = {
      def stringify(obj: Object) =
        NativeJSON.stringify(cx, scope, obj, null, null).toString

      def jsonRepr(obj: Object): ujson.Value = {
        val jsonStr = stringify(obj)
        Try(ujson.read(jsonStr)).toEither.left.map { err =>
          throw new Exception(s"Cannot parse JSON: $err\n$jsonStr", err)
        }.merge
      }

      val data = dataOpt.map(jsonRepr) match {
        case None =>
          throw new NoSuchElementException("data not set")
        case Some(json) =>
          json.arrOpt.map(_.toVector).getOrElse {
            throw new Exception(s"data is not a JSON array\n${json.render(indent = 2)}")
          }
      }

      (data, layoutOpt.map(jsonRepr))
    }
  }

  private object Document extends plotly.doc.Document {
    // stub...
    def getElementById(id: String): String = id
  }

  private object Numeric {
    def linspace(from: Int, to: Int, count: Int) = {
      val step = (to - from).toDouble / (count - 1)
      new NativeArrayWithDefault((0 until count).map(n => from + n * step: JDouble).toArray[AnyRef], 0.0: JDouble)
    }
    def linspace(from: Double, to: Double, count: Int) = {
      val step = (to - from) / (count - 1)
      new NativeArrayWithDefault((0 until count).map(n => from + n * step: JDouble).toArray[AnyRef], 0.0: JDouble)
    }
  }

  def linspaceImpl(cx: Context, thisObj: Scriptable, args: Array[Object], funObj: Function): AnyRef =
    args.toSeq.map(x => x: Any) match {
      case Seq(from: Int, to: Int, step: Int) =>
        Numeric.linspace(from, to, step)
      case Seq(from: Double, to: Int, step: Int) =>
        Numeric.linspace(from, to.toDouble, step)
      case Seq(from: Double, to: Double, step: Int) =>
        Numeric.linspace(from, to, step)
      case other => throw new NoSuchElementException(s"linspace${other.mkString("(", ", ", ")")}")
    }

  def requireImpl(cx: Context, thisObj: Scriptable, args: Array[Object], funObj: Function): AnyRef =
    args match {
      case Array("linspace") => linspace(thisObj)
      case other             => throw new NoSuchElementException(s"require${other.mkString("(", ", ", ")")}")
    }

  private def linspace(scope: Scriptable) = new FunctionObject(
    "linspace",
    classOf[DocumentationTests].getMethods.find(_.getName == "linspaceImpl").get,
    scope
  )

  private def require(scope: Scriptable) = new FunctionObject(
    "require",
    classOf[DocumentationTests].getMethods.find(_.getName == "requireImpl").get,
    scope
  )

  def plotlyDemoElements(demo: String): (Seq[Trace], Option[Layout]) = {

    val plotly = new Plotly

    val cx = Context.enter()

    val (rawDataElems, rawLayoutOpt) =
      try {
        val scope = cx.initStandardObjects()
        ScriptableObject.putProperty(scope, "Plotly", plotly)
        ScriptableObject.putProperty(scope, "document", Document)
        ScriptableObject.putProperty(scope, "numeric", Numeric)
        ScriptableObject.putProperty(scope, "require", require(scope))
        ScriptableObject.putProperty(scope, "linspace", linspace(scope))
        cx.evaluateString(scope, demo, "<cmd>", 1, null)
        plotly.result(cx, scope)
      } catch {
        case e: org.mozilla.javascript.EvaluatorException =>
          println(s"Was running\n$demo\n\n")
          throw new Exception(s"Evaluation error at line ${e.lineNumber()} column ${e.columnNumber()}", e)
      } finally {
        Context.exit()
      }

    val decodeData0 = rawDataElems.map(json => json -> Try(readFromString[Trace](json.render())).toEither)

    val dataErrors = decodeData0.collect { case (json, Left(err)) =>
      (json, err)
    }

    if (dataErrors.nonEmpty) {
      for ((json, err) <- dataErrors)
        Console.err.println(s"Decoding data: ${err.getMessage}\n${json.render(indent = 2)}\n")

      throw new Exception("Error decoding data (see above messages)")
    }

    val data = decodeData0.collect { case (_, Right(data)) =>
      data
    }

    val decodeLayoutOpt = rawLayoutOpt.map(json => json -> Try(readFromString[Layout](json.render())).toEither)

    val layoutOpt = decodeLayoutOpt.map {
      case (json, Left(err)) =>
        Console.err.println(s"Decoding layout: ${err.getMessage}\n${json.render(indent = 2)}\n")
        throw new Exception("Error decoding layout (see above messages)")

      case (_, Right(layout)) => layout
    }

    (data, layoutOpt)
  }

  def stripFrontMatter(content: String): String = {
    val lines = content.linesIterator.toVector
    lines match {
      case Seq("---", remaining0 @ _*) =>
        val idx = remaining0.indexOf("---")
        if (idx >= 0)
          remaining0
            .drop(idx + 1)
            .mkString("\n")
            .replaceAll(Regex.quote("{%") + ".*" + Regex.quote("%}"), "")
            .replaceAll(Regex.quote("&lt;"), "<")
            .replaceAll(Regex.quote("&gt;"), ">")
        else
          throw new Exception(s"Unrecognized format:\n$content")
      case _ =>
        content
    }
  }

}

class DocumentationTests extends munit.FunSuite {

  import DocumentationTests._

  val dir         = new File("plotly-documentation/_posts/plotly_js")
  val subDirNames = Seq(
    "basic/line_and_scatter",
    "basic/line-plots",
    "basic/bar",
    "basic/horizontal-bar",
    "basic/pie",
    "basic/sunburst",
    "basic/sankey",
    "basic/treemap",
    "financial/time-series",
    "financial/candlestick-charts",
    "financial/ohlc",
    "financial/waterfall",
    "financial/funnel",
    "basic/bubble",
    "basic/area",
    "fundamentals/sizing",
    // TODO? Gauge charts
    // TODO Multiple chart types (needs contour)
    // TODO Shapes (need mock of d3)
    "subplot/subplots",
    "subplot/multiple-axes",
    "subplot/insets",
    // TODO Responsive demo (only a demo, no new chart type / attributes)
    "statistical/error-bar",
    // TODO Continuous error bars
    "statistical/box",
    // TODO 2D Density plots
    "statistical/histogram",
    "scientific/heatmap",
    "statistical/histogram2d",
    "statistical/histogram2dcontour",
    "scientific/wind-rose",
    "scientific/contour",
    // TODO Heatmaps
    // TODO Heatmap and contour colorscales
    "scientific/scatterpolar",
    "scientific/radar",
    "scientific/log",
    // TODO Financial charts
    // TODO Maps
    "3d/3d-surface",
    "3d/3d-scatter",
    "3d/3d-line"
  )

  val subDirs = subDirNames.map(new File(dir, _))

  // posts that can't be run or decoded, for reasons unrelated to plotly-scala
  val ignoredPosts = Map(
    "basic/pie/2020-01-14-inside-text-orientation.html"              -> "its layout is an array rather than an object",
    "financial/waterfall/2015-04-09-horizontal-waterfall-chart.html" ->
      "its connector line has dash: 0, that isn't a dash style (and plotly-scala doesn't support autorange: reversed yet)",
    "financial/waterfall/2015-04-09-style-waterfall.html"    -> "deep sky blue isn't a valid color",
    "statistical/box/2015-08-11-fully-styled-box-plots.html" -> "cls (likely a typo for colors[i]) isn't a valid color",
    "basic/horizontal-bar/2015-07-08-colored-bar-chart.html" ->
      "its markers have a width, that plotly.js doesn't have (likely meant for their line)",
    "scientific/heatmap/2015-08-10-annotated-heatmap.html" ->
      "its y axis has a width, height and autosize, that plotly.js only has at the top of the layout",
    "financial/funnel/2019-06-27-multi-funnelarea.html" -> "its layout has showlegend: 'true', a string",
    "financial/funnel/2019-06-27-stacked-funnel.html"   -> "its layout has showlegend: 'True', a string",
    "financial/funnel/2019-06-27-funnelarea.html"       -> "its layout has showlegend: 'True', a string"
  )

  for {
    subDir <- subDirs
    post   <- subDir.listFiles().sorted
    if !post.getName.startsWith(".")
    ignoreReason = ignoredPosts.get(dir.toPath.relativize(post.toPath).toString)
  } {
    test(post.getPath) {
      val rawContent = new String(Files.readAllBytes(post.toPath), "UTF-8")
      val content    = stripFrontMatter(rawContent)
        .replace("<br>", "\\n")
        .replace("</br>", "\\n")
        .replace("(...size)", "(size[0])") // rhino doesn't seem to support the spead (...) operator
        .replace("desired_maximum_marker_size**2", "desired_maximum_marker_size*desired_maximum_marker_size")
        // plotly.js 1 exposed d3 as Plotly.d3, the examples for plotly.js 2 load d3 separately
        .replace(
          """function linspace(a,b,n) {
  return Plotly.d3.range(n).map(function(i){return a+i*(b-a)/(n-1);});
}
""",
          ""
        )
        .replace(
          """function linspace(a,b,n) {
  return d3.range(n).map(function(i){return a+i*(b-a)/(n-1);});
}
""",
          ""
        )

      // the pages of the documentation (rather than its examples) have a permalink, like the index
      // pages of each chart type, that list their examples
      val isPage = rawContent.linesIterator
        .drop(1)
        .takeWhile(_ != "---")
        .exists(
          _.startsWith("permalink:")
        )
      if (ignoreReason.nonEmpty)
        println(s"Ignoring $post (${ignoreReason.get})")
      else if (isPage)
        println(s"Ignoring $post (documentation page)")
      else if (content.contains("d3.csv") || content.contains("d3.json"))
        println(s"Ignoring $post (d3.csv and d3.json not implemented)")
      else {

        val lines = content.linesIterator.toVector
          .map(_.trim)
          .filter(_.nonEmpty)

        if (lines.nonEmpty)
          plotlyDemoElements(content)
      }
    }
  }

  test("Image Trace demo") {
    val js =
      """
        |var data = [
        |  {
        |    type: "image",
        |    opacity: 0.1,
        |    x0: 0.05,
        |    y0: 0.05,
        |    colormodel: "rgb",
        |    hoverinfo: "x+y+z+color",
        |    z: [[[255, 0, 0], [0, 255, 0], [0, 0, 255]]]
        |  }
        |];
        |
        |var layout = {
        |    width: 400,
        |    height: 400,
        |    title: "image with opacity 0.1"
        |};
        |
        |Plotly.newPlot('myDiv', data, layout);
        |""".stripMargin
    val (data, maybeLayout) = plotlyDemoElements(js)
    assertEquals(
      maybeLayout,
      Some(
        Layout().updated(
          width = 400,
          height = 400,
          title = "image with opacity 0.1"
        )
      )
    )

    data.headOption match {
      case Some(image) =>
        val colors = Seq(
          Seq(Seq(255d, 0d, 0d), Seq(0d, 255, 0), Seq(0d, 0, 255))
        )
        val expected = Image(z = colors).updated(
          opacity = 0.1,
          x0 = 0.05,
          y0 = 0.05,
          hoverinfo = HoverInfo(X, Y, Z, HoverInfo.Color),
          colormodel = RGB
        )

        assertEquals(image, expected)
      case None =>
        fail("data must contain an image trace")
    }
  }

}
