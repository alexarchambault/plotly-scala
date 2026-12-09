package plotly

import java.io.{ByteArrayOutputStream, File, InputStream}
import java.util.Locale

import plotly.Codecs._
import plotly.layout._
import java.nio.charset.StandardCharsets
import java.nio.file.{FileAlreadyExistsException, Files, StandardOpenOption}

import com.github.plokhotnyuk.jsoniter_scala.core.{writeToString, JsonValueCodec}
import plotly.internals.{DesktopBrowser, Properties, RawJson}

import scala.annotation.tailrec

object Plotly {

  def jsonSnippet(data: Seq[Trace], layout: Layout, config: Config): String =
    s"""{"data":${writeToString(data)},"layout":${writeToString(layout)},"config":${writeToString(config)}}"""

  // JavaScript string literal for s, that can be put in an HTML script element as is
  private def jsString(s: String): String = {
    val b = new StringBuilder
    b += '\''
    s.foreach {
      case '\\' => b ++= "\\\\"
      case '\'' => b ++= "\\'"
      case '\n' => b ++= "\\n"
      case '\r' => b ++= "\\r"
      // prevents things like "</script>" from closing the script element
      case '<' => b ++= "\\u003c"
      // line terminators in JavaScript, before ES2019
      case c if c == 0x2028 || c == 0x2029 =>
        b ++= "\\u"
        b ++= Integer.toHexString(c)
      case c => b += c
    }
    b += '\''
    b.result()
  }

  // JSON of value, that can be put in an HTML script element as is
  private def scriptJson[T: JsonValueCodec](value: T): String =
    RawJson.escapeForScript(writeToString(value))

  def jsSnippet(div: String, data: Seq[Trace], layout: Layout, config: Config): String = {

    val b = new StringBuilder

    b ++= "(function () {\n"

    for ((d, idx) <- data.zipWithIndex) {
      b ++= s"  var data$idx = "
      b ++= scriptJson(d)
      b ++= ";\n"
    }

    b ++= "\n  "
    b ++= data.indices.map(idx => s"data$idx").mkString("var data = [", ", ", "];")
    b ++= "\n"
    b ++= "  var layout = "
    b ++= scriptJson(layout)
    b ++= ";\n  var config = "
    b ++= scriptJson(config)
    b ++= ";\n\n  Plotly.newPlot("
    b ++= jsString(div)
    b ++= ", data, layout, config);\n"

    b ++= "})();"

    b.result()
  }

  /** JavaScript snippet plotting a "raw" plotly.js figure in the div element with id `div`
    *
    * @param figure
    *   a plotly.js figure, as a JSON object (`{"data": […], "layout": {…}, "config": {…}}`), like
    *   what `fig.to_json()` returns in plotly-python. It's passed as is to plotly.js, so it can
    *   use any plotly.js feature, even those that plotly-scala doesn't support yet.
    */
  def jsSnippetFromJson(div: String, figure: String): String = {
    RawJson.checkFigure(figure)
    jsSnippetFromCheckedJson(div, figure)
  }

  // Like jsSnippetFromJson, for figures that RawJson.checkFigure already checked
  private[plotly] def jsSnippetFromCheckedJson(div: String, figure: String): String =
    s"""(function () {
       |  var figure = ${RawJson.escapeForScript(figure)};
       |
       |  Plotly.newPlot(${jsString(div)}, figure);
       |})();""".stripMargin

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

  def plotlyVersion: String =
    Properties.plotlyJsVersion

  /** The content of plotly.min.js, read from the resources, where the `org.webjars.npm:plotly.js-dist-min`
    * webjar puts it
    *
    * On Scala Native, this webjar isn't a dependency of plotly-scala, and resources are only
    * available if they're embedded in the binary, which never embeds those under `META-INF/` (where
    * the webjar puts plotly.min.js) with the default settings: this fails unless plotly.min.js is
    * embedded at the path the webjar puts it.
    */
  def plotlyMinJs: String = {
    var is: InputStream = null
    try {
      is = getClass.getClassLoader.getResourceAsStream(
        s"META-INF/resources/webjars/plotly.js-dist-min/$plotlyVersion/plotly.min.js"
      )
      if (is == null)
        throw new Exception(
          "plotly.min.js resource not found (on Scala Native, it has to be embedded in the binary, " +
            "or plotly.js can be loaded from its CDN, with useCdn = true)"
        )

      new String(readFully(is), "UTF-8")
    } finally {
      if (is != null)
        is.close()
    }
  }

  def plot(
      path: String,
      traces: Seq[Trace],
      layout: Layout,
      config: Config = Config(),
      useCdn: Boolean = true,
      openInBrowser: Boolean = true,
      addSuffixIfExists: Boolean = true
  ): File =
    writeHtml(
      path,
      layout.title.flatMap(_.text).getOrElse("plotly chart"),
      jsSnippet(_, traces, layout, config),
      useCdn = useCdn,
      openInBrowser = openInBrowser,
      addSuffixIfExists = addSuffixIfExists
    )

  /** Writes an HTML file plotting a "raw" plotly.js figure, and optionally opens it in a browser
    *
    * @param figure
    *   a plotly.js figure, as a JSON object (`{"data": […], "layout": {…}, "config": {…}}`), like
    *   what `fig.to_json()` returns in plotly-python
    * @param title
    *   title of the HTML page
    */
  def plotJson(
      path: String,
      figure: String,
      title: String = "plotly chart",
      useCdn: Boolean = true,
      openInBrowser: Boolean = true,
      addSuffixIfExists: Boolean = true
  ): File =
    writeHtml(
      path,
      title,
      jsSnippetFromJson(_, figure),
      useCdn = useCdn,
      openInBrowser = openInBrowser,
      addSuffixIfExists = addSuffixIfExists
    )

  private def htmlEscape(s: String): String =
    s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

  private def writeHtml(
      path: String,
      title: String,
      jsSnippet: String => String,
      useCdn: Boolean,
      openInBrowser: Boolean,
      addSuffixIfExists: Boolean
  ): File = {

    val f0 = new File(path)

    lazy val name = f0.getName
    lazy val idx  = name.lastIndexOf('.')

    lazy val (prefix, suffixOpt) =
      if (idx < 0)
        (name, None)
      else
        (name.take(idx), Some(name.drop(idx + 1)))

    def nameWithIndex(idx: Int) =
      s"$prefix-$idx${suffixOpt.fold("")("." + _)}"

    // the files we try to write, in order
    def candidates: Iterator[File] =
      if (addSuffixIfExists)
        Iterator.single(f0) ++ Iterator.from(1).map(n => new File(f0.getParentFile, nameWithIndex(n)))
      else
        Iterator.single(f0)

    val plotlyHeader =
      if (useCdn)
        s"""<script src="https://cdn.plot.ly/plotly-$plotlyVersion.min.js"></script>"""
      else
        s"<script>$plotlyMinJs</script>"

    val divId = "chart"

    val html =
      s"""<!DOCTYPE html>
         |<html>
         |<head>
         |<meta charset="UTF-8">
         |<title>${htmlEscape(title)}</title>
         |$plotlyHeader
         |</head>
         |<body>
         |<div id="$divId"></div>
         |<script>
         |${jsSnippet(divId)}
         |</script>
         |</body>
         |</html>
       """.stripMargin

    val content = html.getBytes(StandardCharsets.UTF_8)

    for (dir <- Option(f0.getAbsoluteFile.getParentFile))
      Files.createDirectories(dir.toPath)

    // CREATE_NEW, so that we never overwrite a file, even one created concurrently
    // after we checked if it existed
    @tailrec
    def write(it: Iterator[File]): File = {
      val f       = it.next()
      val written =
        try {
          Files.write(f.toPath, content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)
          true
        } catch {
          case _: FileAlreadyExistsException if it.hasNext =>
            false
          case _: FileAlreadyExistsException =>
            throw new Exception(s"$f already exists")
        }
      if (written) f
      else write(it)
    }

    val f = write(candidates)

    if (openInBrowser)
      openFileInBrowser(f)

    f
  }

  private def openFileInBrowser(f: File): Unit = {
    val path = f.getAbsolutePath

    def run(cmd: Seq[String]): Unit = {
      val exitCode = sys.process.Process(cmd).!
      if (exitCode != 0)
        Console.err.println(s"Opening $path failed (${cmd.mkString(" ")} exited with code $exitCode)")
    }

    // Locale.ROOT, so that "LINUX" doesn't become "lınux" with a Turkish locale, for example
    sys.props.get("os.name").map(_.toLowerCase(Locale.ROOT)) match {
      case Some(mac) if mac.startsWith("mac") =>
        run(Seq("open", path))
      case Some(win) if win.startsWith("windows") =>
        DesktopBrowser.browse match {
          // cmd is only a fallback, as it interprets characters like & or ^ in paths
          case Some(browse) =>
            browse(f.toURI)
          case None =>
            // the empty argument is the title of the window, that start expects before
            // the (quoted, if it contains spaces) path
            run(Seq("cmd", "/c", "start", "\"\"", path))
        }
      case Some(lin) if lin.contains("linux") || lin.contains("bsd") =>
        run(Seq("xdg-open", path))
      case _ =>
        DesktopBrowser.browse match {
          case Some(browse) =>
            browse(f.toURI)
          case None =>
            Console.err.println(s"Don't know how to open $path")
        }
    }
  }

  implicit class TraceOps(val trace: Trace) extends AnyVal {

    /** Writes an HTML file plotting this, and optionally opens it in a browser
      *
      * @return
      *   the file that was written
      */
    def plot(
        path: String,
        layout: Layout,
        config: Config,
        useCdn: Boolean,
        openInBrowser: Boolean,
        addSuffixIfExists: Boolean
    ): File =
      Plotly.plot(
        path,
        Seq(trace),
        layout,
        config = config,
        useCdn = useCdn,
        openInBrowser = openInBrowser,
        addSuffixIfExists = addSuffixIfExists
      )

    def plot(
        path: String,
        layout: Layout,
        useCdn: Boolean,
        openInBrowser: Boolean,
        addSuffixIfExists: Boolean
    ): Unit =
      Plotly.plot(
        path,
        Seq(trace),
        layout,
        useCdn = useCdn,
        openInBrowser = openInBrowser,
        addSuffixIfExists = addSuffixIfExists
      )

    def plot(
        path: String,
        layout: Layout
    ): Unit =
      plot(
        path,
        layout,
        useCdn = true,
        openInBrowser = true,
        addSuffixIfExists = true
      )
  }

  implicit class TraceSeqOps(val traces: Seq[Trace]) extends AnyVal {

    /** Writes an HTML file plotting this, and optionally opens it in a browser
      *
      * @return
      *   the file that was written
      */
    def plot(
        path: String,
        layout: Layout,
        config: Config,
        useCdn: Boolean,
        openInBrowser: Boolean,
        addSuffixIfExists: Boolean
    ): File =
      Plotly.plot(
        path,
        traces,
        layout,
        config = config,
        useCdn = useCdn,
        openInBrowser = openInBrowser,
        addSuffixIfExists = addSuffixIfExists
      )

    def plot(
        path: String,
        layout: Layout,
        useCdn: Boolean,
        openInBrowser: Boolean,
        addSuffixIfExists: Boolean
    ): Unit =
      Plotly.plot(
        path,
        traces,
        layout,
        useCdn = useCdn,
        openInBrowser = openInBrowser,
        addSuffixIfExists = addSuffixIfExists
      )

    def plot(
        path: String,
        layout: Layout
    ): Unit =
      plot(
        path,
        layout,
        useCdn = true,
        openInBrowser = true,
        addSuffixIfExists = true
      )
  }

}
