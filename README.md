# plotly-scala

Scala bindings for [plotly.js](https://plotly.com/javascript/)

[![Build Status](https://github.com/alexarchambault/plotly-scala/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/alexarchambault/plotly-scala/actions/workflows/ci.yml?query=branch%3Amain)
[![Maven Central](https://img.shields.io/maven-central/v/org.plotly-scala/plotly-render_2.13.svg)](https://central.sonatype.com/artifact/org.plotly-scala/plotly-render_2.13)
[![Scaladoc](https://javadoc.io/badge2/org.plotly-scala/plotly-render_2.13/scaladoc.svg)](https://javadoc.io/doc/org.plotly-scala/plotly-render_2.13)

[Demo](https://alexarchambault.github.io/plotly-scala/) ([`main`](https://alexarchambault.github.io/plotly-scala/main/)) · [Almond demo notebook](https://alexarchambault.github.io/plotly-scala/notebooks/plotly-scala.html) ([`main`](https://alexarchambault.github.io/plotly-scala/main/notebooks/plotly-scala.html) · [nbviewer](https://nbviewer.org/github/alexarchambault/plotly-scala/blob/main/demo/notebooks/plotly-scala.ipynb) · [GitHub](demo/notebooks/plotly-scala.ipynb))

*plotly-scala* is a Scala library able to output JSON that can be passed to [plotly.js](https://plotly.com/javascript/) (it currently targets plotly.js 4.x). Its classes closely follow the API of plotly.js, so that one can use plotly-scala by following the [documentation](https://plotly.com/javascript/) of plotly.js. These classes can be converted to JSON, that can be fed directly to plotly.js.

It can be used from [Almond](https://almond.sh) Jupyter notebooks, from [Scala CLI](https://scala-cli.virtuslab.org/) or [Mill](https://mill-build.org/) (on the JVM, Scala.js, and [Scala Native](https://scala-native.org)), or from other Scala build tools and REPLs, to plot things straightaway in a notebook or in the browser.

It runs demos of the plotly.js documentation and validates its classes and enums against the plotly.js schema during its tests, to ensure that it is fine with all their features. That allows it to reliably cover a wide range of the plotly.js features - namely, all the examples of the supported sections of the plotly.js documentation are guaranteed to be fine.

It is published for Scala 2.12, 2.13, and 3 (built with the Scala 3 LTS, so that it can be used from any later Scala 3 version), for the JVM, and for Scala.js 1.x and Scala Native 0.5.x on Scala 3 only. On the JVM, it requires Java 8 or later on Scala 2, and Java 11 or later on Scala 3.

## Table of contents

1. [Modules](#modules)
2. [Quick start](#quick-start)
   - [From Almond (Jupyter notebooks)](#from-almond-jupyter-notebooks)
   - [From Scala CLI](#from-scala-cli)
   - [From Mill](#from-mill)
   - [From sbt or Ammonite](#from-sbt-or-ammonite)
   - [From Scala Native](#from-scala-native)
   - [Constructing and updating plots](#constructing-and-updating-plots)
   - [Raw plotly.js figures](#raw-plotlyjs-figures)
3. [Rationale](#rationale)
4. [Internals](#internals)
5. [Supported features](#supported-features)
6. [Adding support for extra plotly.js features](#adding-support-for-extra-plotlyjs-features)
7. [About](#about)

## Modules

Latest version: [![Maven Central](https://img.shields.io/maven-central/v/org.plotly-scala/plotly-render_2.13.svg)](https://central.sonatype.com/artifact/org.plotly-scala/plotly-render_2.13)

| Module | Platforms | Purpose |
| --- | --- | --- |
| `plotly-almond` | JVM | Display interactive plots in [Almond](https://almond.sh) Jupyter notebooks (depends on `plotly-render` and `plotly-core`) |
| `plotly-render` | JVM; Scala.js and Scala Native on Scala 3 only | Render plots to HTML / open them in a browser (JVM, Scala Native) or plot into DOM elements (Scala.js), plus [jsoniter-scala](https://github.com/plokhotnyuk/jsoniter-scala) JSON codecs in `plotly.Codecs` (depends on `plotly-core`) |
| `plotly-core` | JVM; Scala.js and Scala Native on Scala 3 only | Core data model (`Trace`, `Layout`, `Config`, `plotly.element.*`), with no JSON or rendering dependencies |

## Quick start

### From Almond (Jupyter notebooks)

Add the `org.plotly-scala::plotly-almond:0.9.0` dependency to your notebook, import `plotly.Almond._`, and call `.plot(...)` on a trace or sequence of traces:
```scala
//> using dep org.plotly-scala::plotly-almond:0.9.0

import plotly._
import plotly.element._
import plotly.layout._
import plotly.Almond._

val (x, y) = Seq(
  "Banana" -> 10,
  "Apple" -> 8,
  "Grapefruit" -> 5
).unzip

Bar(x, y).plot(Layout().updated(title = "Fruit"))
```
(`//> using` directives need Almond 0.14.0 or later. With earlier versions, load the dependency with ``import $ivy.`org.plotly-scala::plotly-almond:0.9.0` `` instead.)

#### Offline mode
By default, `plot` initializes plotly.js from the CDN on the first plot. To embed the bundled `plotly.min.js` directly in the notebook so that charts render without an internet connection, call `init(offline = true)` after `import plotly.Almond._`:
```scala
import plotly._, plotly.element._, plotly.layout._, plotly.Almond._

init(offline = true)
```

#### Other JVM modules in Almond
`plotly-almond` depends on `plotly-render` and `plotly-core`, so you can also use `plotly.Plotly` (for example `Plotly.plot("plot.html", ...)` to export a standalone HTML file, or `Plotly.jsonSnippet`) and `plotly.Codecs` in the same notebook. If you only need HTML export or the data model without Almond display integration, depend on `org.plotly-scala::plotly-render:0.9.0` or `org.plotly-scala::plotly-core:0.9.0` directly.

#### JupyterLab
If you're using [JupyterLab](https://jupyterlab.readthedocs.io/en/stable/), install [jupyterlab-plotly](https://plotly.com/python/getting-started/#jupyterlab-support) to enable support for rendering Plotly outputs (`application/vnd.plotly.v1+json`). It comes with the `plotly` Python package, and renders charts with its own plotly.js, which should be a 4.x one, like that of `plotly` 7.1 or later:
```bash
pip install "plotly>=7.1"
```

See the full Almond demo notebook rendered on [GitHub Pages](https://alexarchambault.github.io/plotly-scala/notebooks/plotly-scala.html) ([`main`](https://alexarchambault.github.io/plotly-scala/main/notebooks/plotly-scala.html)) or [nbviewer](https://nbviewer.org/github/alexarchambault/plotly-scala/blob/main/demo/notebooks/plotly-scala.ipynb), or open [demo/notebooks/plotly-scala.ipynb](demo/notebooks/plotly-scala.ipynb) on GitHub.

### From Scala CLI

All modules can be used directly from [Scala CLI](https://scala-cli.virtuslab.org/) with `//> using dep` directives. Using `::` before the version resolves the right artifact on both the JVM and Scala.js (`plotly-almond` is JVM-only):
```scala
//> using dep org.plotly-scala::plotly-render::0.9.0 // JVM & Scala.js (HTML/browser rendering & JSON codecs)
//> using dep org.plotly-scala::plotly-core::0.9.0   // JVM & Scala.js (data model only)
//> using dep org.plotly-scala::plotly-almond:0.9.0  // JVM only (Almond Jupyter integration)
```

#### JVM script or REPL
Save the following as `plot.sc` and run it with `scala-cli run plot.sc` to write an HTML file and open it in your browser:
```scala
//> using dep org.plotly-scala::plotly-render:0.9.0

import plotly._
import plotly.element._
import plotly.layout._
import plotly.Plotly._

val labels = Seq("Banana", "Apple", "Grapefruit")
val valuesA = labels.map(_ => util.Random.nextGaussian())
val valuesB = labels.map(_ => 0.5 + util.Random.nextGaussian())

val traces = Seq(
  Bar(labels, valuesA).updated(name = "A"),
  Bar(labels, valuesB).updated(name = "B")
)
val layout = Layout().updated(title = "Level")

traces.plot("plot.html", layout)
```
You can also start a REPL with plotly-scala preloaded:
```bash
scala-cli repl --dep org.plotly-scala::plotly-render:0.9.0
```
To embed `plotly.min.js` offline instead of loading it from the CDN, or to write the HTML file without opening a browser, call `Plotly.plot` with `useCdn = false` or `openInBrowser = false`:
```scala
Plotly.plot("plot.html", traces, layout, useCdn = false, openInBrowser = false)
```
`Plotly.jsSnippet` and `Plotly.jsonSnippet` are also available on the JVM to embed plots into your own HTML pages or serialize them to JSON.

#### Scala.js
Scala.js is only supported on Scala 3. Enable Scala.js with `//> using platform scala-js` and use `::` before the version (for example in `plot.sc`, linked with `scala-cli --power package --js plot.sc -o main.js`):
```scala
//> using platform scala-js
//> using dep org.plotly-scala::plotly-render::0.9.0

import plotly._
import plotly.element._
import plotly.layout._
import plotly.Plotly._

val x = (0 to 100).map(_ * 0.1)
val y1 = x.map(d => 2.0 * d + util.Random.nextGaussian())
val y2 = x.map(math.exp)

val plot = Seq(
  Scatter(x, y1).updated(name = "Approx twice"),
  Scatter(x, y2).updated(name = "Exp")
)

val lay = Layout().updated(title = "Curves")
plot.plot("plot", lay) // attaches to div element with id 'plot'
```
On Scala.js, `plotly.js` (4.x) must be loaded in the HTML page (for example via `<script src="https://cdn.plot.ly/plotly-4.1.0.min.js"></script>`). Alongside `.plot`, `plotly.Plotly` exposes `newPlot`, `react`, `relayout`, `purge`, and `validate`.

### From Mill

In a [Mill](https://mill-build.org/) build (`build.mill`), add the dependency in `mvnDeps`. Using `::` before the version works for both JVM (`ScalaModule`) and Scala.js (`ScalaJSModule`) modules:
```scala
package build
import mill.*, scalalib.*, scalajslib.*

// JVM module
object app extends ScalaModule {
  def scalaVersion = "3.3.9"
  def mvnDeps = Seq(
    mvn"org.plotly-scala::plotly-render::0.9.0"
    // or mvn"org.plotly-scala::plotly-core::0.9.0" (data model only)
    // or mvn"org.plotly-scala::plotly-almond:0.9.0" (Almond notebook integration, JVM only)
  )
}

// Scala.js module
object web extends ScalaJSModule {
  def scalaVersion = "3.3.9"
  def scalaJSVersion = "1.23.0"
  def mvnDeps = Seq(
    mvn"org.plotly-scala::plotly-render::0.9.0"
    // or mvn"org.plotly-scala::plotly-core::0.9.0"
  )
}
```
(On Mill 0.12 and earlier, use `ivyDeps` and `ivy"..."` instead of `mvnDeps` and `mvn"..."`.)

Inside your JVM and Scala.js modules, use the same `plotly.Plotly` API shown in the [Scala CLI](#from-scala-cli) examples above.

### From sbt or Ammonite

In [sbt](https://www.scala-sbt.org/):
```scala
// JVM
libraryDependencies += "org.plotly-scala" %% "plotly-render" % "0.9.0" // or "plotly-core", "plotly-almond"

// Scala.js (or crossProject), Scala 3 only
libraryDependencies += "org.plotly-scala" %%% "plotly-render" % "0.9.0" // or "plotly-core"
```

In [Ammonite](https://ammonite.io/):
```scala
import $ivy.`org.plotly-scala::plotly-render:0.9.0`
import plotly._, element._, layout._, Plotly._
```
Then plot to an HTML file as in the JVM [Scala CLI](#jvm-script-or-repl) example.

### From Scala Native

Scala Native is only supported on Scala 3. Add the corresponding dependency to your project, like
```scala
libraryDependencies += "org.plotly-scala" %%% "plotly-render" % "0.9.0"
```
(or `mvn"org.plotly-scala::plotly-render::0.9.0"` with Mill, `//> using dep org.plotly-scala::plotly-render::0.9.0` with Scala CLI).

The `plotly.Plotly` methods are the same as on the JVM: plots can be written to HTML files, opened in a browser (with `open` on macOS, `xdg-open` on Linux, `start` on Windows), and turned into JavaScript snippets, like
```scala
import plotly._, element._, layout._, Plotly._

Seq(Scatter(Seq(1, 2, 3), Seq(4, 1, 3))).plot("plot.html", Layout().updated(title = "Curve"))
```

On Scala Native, the HTML files load plotly.js from its CDN. Unlike on the JVM, plotly.js isn't bundled with the library, so `useCdn = false` and `Plotly.plotlyMinJs` fail, unless the binary embeds plotly.min.js as a resource, at `META-INF/resources/webjars/plotly.js-dist-min/<version>/plotly.min.js` (where the `org.webjars.npm:plotly.js-dist-min` webjar puts it). The conversions from `java.time` values aren't available either, as Scala Native doesn't have `java.time` (like Scala.js).

### Constructing and updating plots

`updated`, available on Scala 2 and Scala 3, returns a copy of a trace or layout element with the fields passed to it updated, and the other ones left unchanged. Unlike `copy`, it takes the values of optional fields as is, without wrapping them in `Some(…)`, and several fields can be set at once, like
```scala
Layout().updated(title = "Curves", width = 600, height = 400)
```
The same classes also provide a `from` builder on their companion object:
```scala
Layout.from(title = "Curves", width = 600, height = 400)
```

Titles (`title` of `Layout`, `Axis`, `ColorBar`, …) are `Title` objects, written as `{"text": …}`, as plotly.js >= 3 expects them. A `String` gets converted to a `Title` with that text, like above. Their font or position can be set via `Title.from`, like `Axis().updated(title = Title.from(text = "Count", font = Font(18)))`.

On the JVM, sequences of `java.time.LocalDate`, `java.time.LocalDateTime`, and `java.time.Instant` are implicitly converted to date-time `Sequence`s.

The `with*` setters (`withName`, `withTitle`, …) are deprecated, and only available on Scala 2. Use `updated` or `from` instead. The few classes with no `updated` method (colors, `Bins`, …) can be updated with `copy`.

### Raw plotly.js figures

Figures can also be passed as "raw" plotly.js JSON, like what `fig.to_json()` returns in plotly-python, or a figure from the plotly.js documentation. This JSON is passed to plotly.js as is, so it can use any plotly.js feature, even those that plotly-scala doesn't support yet. It must be a JSON object, with `data`, and optionally `layout`, `config`, or `frames`, fields:
```scala
val figure =
  """{
    "data": [{"type": "sankey", "node": {"label": ["A", "B", "C"]},
              "link": {"source": [0, 0], "target": [1, 2], "value": [8, 4]}}],
    "layout": {"title": {"text": "Flows"}}
  }"""
```
Plot it with
```scala
// from Almond
plotly.Almond.plotJson(figure)

// from Scala.js, attaching it to the div element with id 'plot'
plotly.Plotly.plotJson("plot", figure)
// or via Plotly.newPlot / Plotly.react
plotly.Plotly.react.fromJson("plot", figure)

// on the JVM or Scala Native, writing an HTML file and opening it in a browser
plotly.Plotly.plotJson("plot.html", figure, title = "Flows")
// or get the JavaScript plotting it in a div element with id 'plot'
plotly.Plotly.jsSnippetFromJson("plot", figure)
```
These methods throw an `IllegalArgumentException` if `figure` isn't a valid JSON object.

## Rationale

Most high-level JavaScript libraries for plotting have well designed APIs, enforcing immutability and almost relying on typed objects, although not explicitly. Yet, the few existing Scala libraries for plotting still try to mimic [matplotlib](https://matplotlib.org/) or Matlab, and have APIs requiring users to mutate things, in order to do plots. They also tend to lack a lot of features, especially compared to the current high-end JavaScript plotting libraries. *plotly-scala* aims at filling this gap, by providing a reliable bridge from Scala towards the renowned [plotly.js](https://plotly.com/javascript/).

## Internals

*plotly-scala* consists in a bunch of definitions, mostly case classes and sealed class hierarchies, closely following the API of plotly.js. It also contains JSON codecs for those, based on [jsoniter-scala](https://github.com/plokhotnyuk/jsoniter-scala), allowing to convert them to JSON that can be passed straightaway to plotly.js.

Having the ability to convert these classes to JSON, the codecs can also go the other way around: from plotly.js-compatible JSON to plotly-scala Scala classes. This way of going is used by the tests of plotly-scala, to ensure that the examples of the plotly.js documentation, illustrating a wide range of the features of plotly.js, can be represented via the classes of plotly-scala. Namely, the JavaScript examples of the documentation of plotly.js are run inside a [Rhino](https://github.com/mozilla/rhino) VM, with mocks of the plotly API. These mocks allow to keep the JavaScript objects passed to the plotly.js API, and convert them to JSON. These JSON objects are then validated against the codecs of plotly-scala, to ensure that all their fields can be decoded by them. If these are fine, this gives a proof that all the features of the examples have a counterpart in plotly-scala.

In addition, [`SchemaTests`](https://github.com/alexarchambault/plotly-scala/blob/main/tests/src/test/scala/plotly/doc/SchemaTests.scala) checks trace classes, non-trace element/layout classes, and enums directly against the plotly.js plot schema (`plotschema.json`).

## Supported features

plotly-scala supports the features illustrated in the following sections of the plotly.js documentation:
- [Scatter Plots](https://plotly.com/javascript/line-and-scatter/),
- [Bubble Charts](https://plotly.com/javascript/bubble-charts/),
- [Line Charts](https://plotly.com/javascript/line-charts/),
- [Bar Charts](https://plotly.com/javascript/bar-charts/),
- [Horizontal Bar Charts](https://plotly.com/javascript/horizontal-bar-charts/),
- [Filled Area Plots](https://plotly.com/javascript/filled-area-plots/),
- [Time Series](https://plotly.com/javascript/time-series/),
- [Subplots](https://plotly.com/javascript/subplots/), [Multiple Axes](https://plotly.com/javascript/multiple-axes/), and [Inset Plots](https://plotly.com/javascript/insets/),
- [Error Bars](https://plotly.com/javascript/error-bars/),
- [Box Plots](https://plotly.com/javascript/box-plots/),
- [Histograms](https://plotly.com/javascript/histograms/), [2D Histograms](https://plotly.com/javascript/2D-Histogram/), and [2D Histogram Contour Plots](https://plotly.com/javascript/2d-histogram-contour/),
- [Heatmaps](https://plotly.com/javascript/heatmaps/),
- [Contour Plots](https://plotly.com/javascript/contour-plots/),
- [Log Plots](https://plotly.com/javascript/log-plot/),
- [Image](https://plotly.com/javascript/reference/image/),
- [Pie Charts](https://plotly.com/javascript/pie-charts/),
- [Sunburst Charts](https://plotly.com/javascript/sunburst-charts/),
- [Treemaps](https://plotly.com/javascript/treemaps/),
- [Sankey Diagrams](https://plotly.com/javascript/sankey-diagram/),
- [Waterfall Charts](https://plotly.com/javascript/waterfall-charts/),
- [Funnel Charts](https://plotly.com/javascript/funnel-charts/),
- [Candlestick Charts](https://plotly.com/javascript/candlestick-charts/),
- [OHLC Charts](https://plotly.com/javascript/ohlc-charts/),
- [Polar Charts](https://plotly.com/javascript/polar-chart/), [Radar Charts](https://plotly.com/javascript/radar-chart/), and [Wind Rose Charts](https://plotly.com/javascript/wind-rose-charts/),
- [3D Surface Plots](https://plotly.com/javascript/3d-surface-plots/), [3D Scatter Plots](https://plotly.com/javascript/3d-scatter-plots/), and [3D Line Plots](https://plotly.com/javascript/3d-line-plots/).

It also supports [violin](https://plotly.com/javascript/violin/) and [icicle](https://plotly.com/javascript/icicle-charts/) traces, whose examples in the plotly.js documentation load their data from external files, so that the tests can't run them.

Many of these are illustrated on the [demo](https://alexarchambault.github.io/plotly-scala/) page ([`main`](https://alexarchambault.github.io/plotly-scala/main/)) and in the Almond demo notebook ([GitHub Pages](https://alexarchambault.github.io/plotly-scala/notebooks/plotly-scala.html) · [`main`](https://alexarchambault.github.io/plotly-scala/main/notebooks/plotly-scala.html) · [nbviewer](https://nbviewer.org/github/alexarchambault/plotly-scala/blob/main/demo/notebooks/plotly-scala.ipynb) · [source](demo/notebooks/plotly-scala.ipynb)).

## Adding support for extra plotly.js features

The following workflow can be followed to add support for extra sections of the plotly.js documentation:
- find the corresponding directory in the [source](https://github.com/plotly/graphing-library-docs/tree/fbb3950a44b6461ab1e2d7e11b9b94ed5d85e62f/_posts/plotly_js) of the plotly.js documentation. These directories can also be found in the sources of plotly-scala, under `plotly-documentation/_posts/plotly_js` (cloned with `--recursive`, or fetched automatically when running tests via Mill),
- enable testing of the corresponding documentation section examples in the [`DocumentationTests`](https://github.com/alexarchambault/plotly-scala/blob/main/tests/src/test/scala/plotly/doc/DocumentationTests.scala) class, by adding the section directory to `subDirNames`,
- run the tests with `./mill -w "tests[2.13.18].test"`,
- fix any JavaScript typos in the `plotly-documentation` submodule in the plotly-scala sources, so that the enabled JS snippets run fine with Rhino from the tests, then submit these fixes to [`plotly/graphing-library-docs`](https://github.com/plotly/graphing-library-docs),
- add the required fields / class definitions, and possibly codecs, to have the added tests (and [`SchemaTests`](https://github.com/alexarchambault/plotly-scala/blob/main/tests/src/test/scala/plotly/doc/SchemaTests.scala)) pass,
- format Scala sources with `./mill mill.scalalib.scalafmt/reformatAll`.

To try local changes interactively, Mill also provides helper commands in `build.mill`:
- JupyterLab with Almond kernels pointing at locally built artifacts: `eval "$(./mill show dev.jupyterCmd | jq -r .)"`
- Local interactive demo page: `eval "$(./mill show dev.demoCmd | jq -r .)"`

The classes of plotly-scala are defined with the `@data` annotation of [data-class](https://github.com/alexarchambault/data-class), like
```scala
@data(
  optionSetters = true,
  nullOptionBuilderMethodName = "from",
  nullOptionCopyMethodName = "updated",
  deprecatedSetters = true,
  deprecatedSettersMessage = "Use updated instead",
  deprecatedSettersSince = "0.9.0"
) final case class Foo(
    a: Option[Int] = None,
    @since("0.9.0")
    b: Option[String] = None
)
```
When adding fields to an existing class, put them at the end, with default values, and annotate the first one added in a given version with `@since`, so that binary compatibility is maintained. On Scala 2, data-class generates the binary-compatible overloads and the deprecated `with*` setters (`withA`, `withB`) of these classes. On Scala 3, the data-class compiler plugin generates the binary-compatible overloads, but no setters. On both, the classes with `nullOptionBuilderMethodName = "from"` and `nullOptionCopyMethodName = "updated"` in their `@data` annotation get a `from` builder on their companion object and an `updated` method on instances. So code shared by Scala 2 and Scala 3 (in `src/main/scala`, or in the tests) shouldn't use the `with*` setters, but `updated` / `from`, or `copy` on the classes that don't have them.

## About

Battlefield tested since early 2016 at [Teads.tv](http://teads.tv)

Released under the LGPL v3 license, copyright 2016-2019 Alexandre Archambault and contributors.

Parts based on the original plotly.js API, which is copyright 2016 Plotly, Inc.
