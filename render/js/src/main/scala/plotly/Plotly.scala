package plotly

import com.github.plokhotnyuk.jsoniter_scala.core.{writeToString, JsonValueCodec}
import plotly.Codecs._
import plotly.internals.RawJson
import plotly.layout._

import scala.scalajs.js
import scala.scalajs.js.Dynamic.{global => g}
import scala.scalajs.js.JSON

object Plotly {

  // None fields aren't written by the codecs, so the resulting JS objects don't have null fields
  private def stripNulls[J: JsonValueCodec](value: J): js.Any = JSON.parse(writeToString(value))

  private def parseFigure(figure: String): js.Any = {
    RawJson.checkFigure(figure)
    JSON.parse(figure)
  }

  trait PlotlyDyn {

    /** A function of the Plotly object, like `Plotly.newPlot` */
    def plotFn: js.Dynamic

    // Calls plotFn with the Plotly object as this, like Plotly.newPlot(…) does
    private def call(args: js.Any*): Unit =
      plotFn.applyDynamic("call")((g.Plotly: js.Any) +: args: _*)

    def apply(div: String, data: Seq[Trace], layout: Layout, config: Config): Unit =
      call(
        div,
        stripNulls(data),
        stripNulls(layout),
        stripNulls(config)
      )

    def apply(div: String, data: Seq[Trace], layout: Layout): Unit =
      call(
        div,
        stripNulls(data),
        stripNulls(layout)
      )

    def apply(div: String, data: Seq[Trace]): Unit =
      call(div, stripNulls(data))

    // plotly.js expects an array of traces, not a single one
    def apply(div: String, data: Trace, layout: Layout): Unit =
      apply(div, Seq(data), layout)

    def apply(div: String, data: Trace): Unit =
      apply(div, Seq(data))

    /** Plots a "raw" plotly.js figure
      *
      * @param figure
      *   a plotly.js figure, as a JSON object (`{"data": […], "layout": {…}, "config": {…}}`),
      *   like what `fig.to_json()` returns in plotly-python. It's passed as is to plotly.js, so it
      *   can use any plotly.js feature, even those that plotly-scala doesn't support yet.
      */
    def fromJson(div: String, figure: String): Unit =
      call(div, parseFigure(figure))
  }

  // The functions are looked up when they're called (rather than when these objects are
  // initialized), so that these objects can be used before plotly.js is loaded

  object newPlot extends PlotlyDyn {
    def plotFn: js.Dynamic = g.Plotly.newPlot
  }

  object plot extends PlotlyDyn {
    def plotFn: js.Dynamic = g.Plotly.newPlot
  }

  object react extends PlotlyDyn {
    def plotFn: js.Dynamic = g.Plotly.react
  }

  def relayout(div: String, layout: Layout): Unit =
    g.Plotly.relayout(div, stripNulls(layout))

  /** Plots a "raw" plotly.js figure, passed as JSON (see [[PlotlyDyn.fromJson]]) */
  def plotJson(div: String, figure: String): Unit =
    newPlot.fromJson(div, figure)

  def purge(div: String): Unit =
    g.Plotly.purge(div)

  /** Validates traces and a layout with `Plotly.validate`
    *
    * @return
    *   the issues found by plotly.js, like attributes it doesn't support (empty if there are none)
    */
  def validate(data: Seq[Trace], layout: Layout): Seq[js.Dynamic] = {
    val res = g.Plotly.validate(stripNulls(data), stripNulls(layout))
    if (js.isUndefined(res) || res == null) Nil
    else res.asInstanceOf[js.Array[js.Dynamic]].toSeq
  }

  @deprecated("Use the overload without config, that returns the issues found by plotly.js", "0.8.6")
  def validate(data: Seq[Trace], layout: Layout, config: Config): Unit =
    validate(data, layout)

  implicit class TraceOps(val trace: Trace) extends AnyVal {
    def plot(div: String, layout: Layout): Unit =
      Plotly.plot(div, trace, layout)
  }

  implicit class TraceSeqOps(val traces: Seq[Trace]) extends AnyVal {
    def plot(div: String, layout: Layout): Unit =
      Plotly.plot(div, traces, layout)
  }

}
