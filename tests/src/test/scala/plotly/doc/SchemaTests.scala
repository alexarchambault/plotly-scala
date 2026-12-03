package plotly
package doc

import java.io.File
import java.nio.file.Files

import plotly.element._

object SchemaTests {

  val schemaFile = new File("plotly-documentation/_data/plotschema.json")

  lazy val schema: ujson.Value =
    ujson.read(Files.readAllBytes(schemaFile.toPath))

  private def attribute(trace: String, name: String, valType: String): ujson.Value = {
    val attr = schema("traces")(trace)("attributes").obj
      .getOrElse(name, throw new NoSuchElementException(s"attribute $name"))
    val attrValType = attr.objOpt.flatMap(_.get("valType")).flatMap(_.strOpt)
    if (!attrValType.contains(valType))
      throw new Exception(s"Attribute $name not a $valType ($attr)")
    attr
  }

  def flagAttributeFlags(trace: String, name: String): Seq[String] =
    attribute(trace, name, "flaglist")("flags").arr.map(_.str).toSeq

  def traceAttributes(trace: String): Map[String, ujson.Value] =
    schema("traces")(trace)("attributes").obj.toMap

  def enumeratedAttributeValues0(trace: String, name: String): Seq[ujson.Value] =
    attribute(trace, name, "enumerated")("values").arr.toSeq

  def enumeratedAttributeValues(trace: String, name: String): Seq[String] =
    attribute(trace, name, "enumerated")("values").arr.map(_.str).toSeq

}

class SchemaTests extends munit.FunSuite {

  private def compareValues(fromSchema: Set[String], fromLib: Set[String])(implicit loc: munit.Location): Unit = {
    val onlySchema = (fromSchema -- fromLib).toVector.sorted
    val onlyLib    = (fromLib -- fromSchema).toVector.sorted

    assert(onlySchema.isEmpty, s"Only in schema: ${onlySchema.mkString(", ")}")
    assert(onlyLib.isEmpty, s"Only in lib: ${onlyLib.mkString(", ")}")
  }

  test("Scatter mode flags should be exhaustive") {
    val fromSchema = SchemaTests
      .flagAttributeFlags("scatter", "mode")
      .toSet

    val fromLib = ScatterMode.flags
      .map(_.label)
      .toSet

    compareValues(fromSchema, fromLib)
  }

  // the trace types, and their case class extending Trace
  private val traceClasses = Seq[(String, Class[_ <: Trace])](
    "bar"                -> classOf[Bar],
    "barpolar"           -> classOf[BarPolar],
    "box"                -> classOf[Box],
    "candlestick"        -> classOf[Candlestick],
    "contour"            -> classOf[Contour],
    "funnel"             -> classOf[Funnel],
    "funnelarea"         -> classOf[FunnelArea],
    "heatmap"            -> classOf[Heatmap],
    "histogram"          -> classOf[Histogram],
    "histogram2d"        -> classOf[Histogram2d],
    "histogram2dcontour" -> classOf[Histogram2dContour],
    "icicle"             -> classOf[Icicle],
    "image"              -> classOf[Image],
    "ohlc"               -> classOf[Ohlc],
    "pie"                -> classOf[Pie],
    "sankey"             -> classOf[Sankey],
    "scatter"            -> classOf[Scatter],
    "scatter3d"          -> classOf[Scatter3d],
    "scatterpolar"       -> classOf[ScatterPolar],
    "scatterpolargl"     -> classOf[ScatterPolarGl],
    "sunburst"           -> classOf[Sunburst],
    "surface"            -> classOf[Surface],
    "treemap"            -> classOf[Treemap],
    "violin"             -> classOf[Violin],
    "waterfall"          -> classOf[Waterfall]
  )
  private val traceTypes = traceClasses.map(_._1)

  test("Trace classes should only have fields that are attributes of their trace type") {
    for ((traceType, cls) <- traceClasses) {
      val attributes = SchemaTests.traceAttributes(traceType).keySet
      val fields     = cls.getDeclaredFields.toSeq
        .filter(f => !java.lang.reflect.Modifier.isStatic(f.getModifiers))
        .map(_.getName)
      assert(fields.nonEmpty, s"No fields found in $cls")
      val unknown = fields.filterNot(attributes).sorted
      assert(unknown.isEmpty, s"Not attributes of $traceType traces: ${unknown.mkString(", ")}")
    }
  }

  // All the objects of the schema under a key in keys, wherever they are
  private def schemaObjects(keys: Set[String]): Seq[ujson.Value] = {
    def helper(value: ujson.Value): Iterator[ujson.Value] =
      value match {
        case obj: ujson.Obj =>
          obj.value.iterator.flatMap {
            case (k, v: ujson.Obj) if keys(k) => Iterator.single(v) ++ helper(v)
            case (_, v)                       => helper(v)
          }
        case arr: ujson.Arr => arr.value.iterator.flatMap(helper)
        case _              => Iterator.empty
      }
    helper(SchemaTests.schema).toVector
  }

  // The names of the attributes of objects (their keys whose values are objects, rather than
  // things like their description or valType)
  private def attributeNames(objects: Seq[ujson.Value]): Set[String] =
    objects.iterator.flatMap(_.obj.iterator.collect { case (k, _: ujson.Obj) => k }).toSet

  private def fieldNames(cls: Class[_]): Seq[String] =
    cls.getDeclaredFields.toSeq
      .filter(f => !java.lang.reflect.Modifier.isStatic(f.getModifiers))
      .map(_.getName)

  test("Non-trace classes should only have fields that are attributes somewhere in plotly.js") {
    import plotly.layout._
    val layoutAttributes = attributeNames(
      Seq(SchemaTests.schema("layout")("layoutAttributes")) ++
        SchemaTests.schema("traces").obj.values.flatMap(_.obj.get("layoutAttributes"))
    )
    // the classes, and the keys of the objects of the schema they stand for
    val classes = Seq[(Class[_], Set[String])](
      classOf[Axis]                          -> Set("xaxis", "yaxis"),
      classOf[Marker]                        -> Set("marker"),
      classOf[HoverLabel]                    -> Set("hoverlabel"),
      classOf[HoverLabelFont]                -> Set("font"),
      classOf[Font]                          -> Set("font"),
      classOf[TextFont]                      -> Set("textfont"),
      classOf[Line]                          -> Set("line"),
      classOf[ColorBar]                      -> Set("colorbar"),
      classOf[Legend]                        -> Set("legend"),
      classOf[Annotation]                    -> Set("annotation"),
      classOf[Shape]                         -> Set("shape"),
      classOf[Title]                         -> Set("title"),
      classOf[Margin]                        -> Set("margin"),
      classOf[Domain]                        -> Set("domain"),
      classOf[Polar]                         -> Set("polar"),
      classOf[RadialAxis]                    -> Set("radialaxis"),
      classOf[AngularAxis]                   -> Set("angularaxis"),
      classOf[Grid]                          -> Set("grid"),
      classOf[Scene]                         -> Set("scene"),
      classOf[RangeSlider]                   -> Set("rangeslider"),
      classOf[ColorAxis]                     -> Set("coloraxis"),
      classOf[Bins]                          -> Set("xbins", "ybins"),
      classOf[Cumulative]                    -> Set("cumulative"),
      classOf[Contours]                      -> Set("contours"),
      classOf[Connector]                     -> Set("connector"),
      classOf[DirectionStyle]                -> Set("increasing", "decreasing"),
      classOf[BarStyle]                      -> Set("increasing", "decreasing", "totals"),
      classOf[Selection]                     -> Set("selected", "unselected"),
      classOf[SelectionMarker]               -> Set("marker"),
      classOf[SelectionTextFont]             -> Set("textfont"),
      classOf[MarkerGradient]                -> Set("gradient"),
      classOf[MeanLine]                      -> Set("meanline"),
      classOf[ViolinBox]                     -> Set("box"),
      classOf[FillPattern]                   -> Set("pattern"),
      classOf[FillGradient]                  -> Set("fillgradient"),
      classOf[Root]                          -> Set("root"),
      classOf[Leaf]                          -> Set("leaf"),
      classOf[Tiling]                        -> Set("tiling"),
      classOf[PathBar]                       -> Set("pathbar"),
      classOf[SankeyNode]                    -> Set("node"),
      classOf[SankeyLink]                    -> Set("link"),
      classOf[Lighting]                      -> Set("lighting"),
      classOf[LegendGroupTitle]              -> Set("legendgrouptitle"),
      classOf[SurfaceContours]               -> Set("contours"),
      classOf[plotly.element.Error.Data]     -> Set("error_x", "error_y"),
      classOf[plotly.element.Error.Percent]  -> Set("error_x", "error_y"),
      classOf[plotly.element.Error.Constant] -> Set("error_x", "error_y"),
      classOf[plotly.element.Error.Sqrt]     -> Set("error_x", "error_y")
    )
    // the barmode and bargap of polar subplots are layout attributes of barpolar traces
    val extraAttributes = Map[Class[_], Set[String]](
      classOf[Polar] -> SchemaTests.schema("traces")("barpolar")("layoutAttributes").obj.keySet.toSet
    )
    // subplots after the first one, like xaxis2 or polar3, are layout attributes like xaxis or polar
    val layoutFields =
      fieldNames(classOf[Layout]).filterNot(f => layoutAttributes(f.reverse.dropWhile(_.isDigit).reverse))
    val unknown =
      (classOf[Layout] -> layoutFields) +:
        classes.map { case (cls, keys) =>
          val objects = schemaObjects(keys)
          assert(objects.nonEmpty, s"No schema objects found for $cls (${keys.mkString(", ")})")
          val attributes = attributeNames(objects) ++ extraAttributes.getOrElse(cls, Set.empty)
          cls -> fieldNames(cls).filterNot(attributes)
        }
    val issues = unknown.collect {
      case (cls, fields) if fields.nonEmpty => s"${cls.getName}: ${fields.sorted.mkString(", ")}"
    }
    assert(issues.isEmpty, s"Fields that aren't plotly.js attributes:\n${issues.mkString("\n")}")
  }

  test("Hover info elements should include the hoverinfo flags of all trace types") {
    val fromSchema = traceTypes
      .flatMap(SchemaTests.traceAttributes(_).get("hoverinfo"))
      .flatMap(_("flags").arr.map(_.str))
      .toSet
    val fromLib = HoverInfo.elements.map(_.label).toSet
    val missing = (fromSchema -- fromLib).toVector.sorted
    assert(missing.isEmpty, s"Missing in lib: ${missing.mkString(", ")}")
  }

  test("Text info flags should include the textinfo flags of all trace types") {
    val fromSchema = traceTypes
      .flatMap(SchemaTests.traceAttributes(_).get("textinfo"))
      .flatMap(_("flags").arr.map(_.str))
      .toSet
    val fromLib = TextInfo.flags.map(_.label).toSet
    val missing = (fromSchema -- fromLib).toVector.sorted
    assert(missing.isEmpty, s"Missing in lib: ${missing.mkString(", ")}")
  }

  test("Inside text orientation should be exhaustive") {
    compareValues(
      SchemaTests.enumeratedAttributeValues("pie", "insidetextorientation").toSet,
      Enumerate[InsideTextOrientation].apply().map(_.label).toSet
    )
  }

  test("Rotation direction should be exhaustive") {
    compareValues(
      SchemaTests.enumeratedAttributeValues("pie", "direction").toSet,
      Enumerate[RotationDirection].apply().map(_.label).toSet
    )
  }

  test("Size units should be exhaustive") {
    val colorBar = SchemaTests.traceAttributes("contour")("colorbar")
    for (attr <- Seq("lenmode", "thicknessmode"))
      compareValues(
        colorBar(attr)("values").arr.map(_.str).toSet,
        Enumerate[SizeUnit].apply().map(_.label).toSet
      )
  }

  test("Contour coloring should be exhaustive") {
    compareValues(
      SchemaTests.traceAttributes("contour")("contours")("coloring")("values").arr.map(_.str).toSet,
      Enumerate[ContourColoring].apply().map(_.label).toSet
    )
  }

  test("Z smoothing should be exhaustive") {
    val fromSchema = SchemaTests.traceAttributes("heatmap")("zsmooth")("values").arr.map(_.render()).toSet
    // the labels, as JSON, and false
    val fromLib = Enumerate[ZSmooth.Labeled].apply().map(l => ujson.Str(l.label).render()).toSet + "false"
    compareValues(fromSchema, fromLib)
  }

  test("Box points should be exhaustive") {
    val fromSchema = SchemaTests.enumeratedAttributeValues0("box", "boxpoints").map(_.render()).toSet
    // the labels, as JSON, and false (true isn't accepted by plotly.js)
    val fromLib = Enumerate[BoxPoints.Labeled].apply().map(l => ujson.Str(l.label).render()).toSet + "false"
    compareValues(fromSchema, fromLib)
  }

  test("Histogram normalizations should be exhaustive") {
    for (traceType <- Seq("histogram", "histogram2d", "histogram2dcontour"))
      compareValues(
        SchemaTests.enumeratedAttributeValues(traceType, "histnorm").toSet,
        Enumerate[HistNorm].apply().map(_.label).toSet
      )
  }

  private def layoutAttribute(path: String*): ujson.Value =
    path.foldLeft(SchemaTests.schema("layout")("layoutAttributes"))(_(_))

  test("Layout enums should be exhaustive") {
    import plotly.layout._
    compareValues(
      layoutAttribute("hovermode", "values").arr.map(_.render()).toSet,
      Enumerate[HoverMode].apply().map(m => if (m == HoverMode.False) "false" else ujson.Str(m.label).render()).toSet
    )
    val traceOrderFlags = layoutAttribute("legend", "traceorder", "flags").arr.map(_.str)
    compareValues(
      layoutAttribute("legend", "traceorder", "extras").arr.map(_.str).toSet ++ traceOrderFlags ++
        traceOrderFlags.permutations.map(_.mkString("+")).toSet,
      Enumerate[TraceOrder].apply().map(_.label).toSet + "reversed+grouped"
    )
    for (attr <- Seq("xanchor", "yanchor"))
      assert(
        layoutAttribute("legend", attr, "values").arr
          .map(_.str)
          .toSet
          .subsetOf(Enumerate[Anchor].apply().map(_.label).toSet)
      )
    assert(
      layoutAttribute("legend", "yref", "values").arr
        .map(_.str)
        .toSet
        .subsetOf(Enumerate[Ref].apply().map(_.label).toSet)
    )
    compareValues(
      layoutAttribute("xaxis", "tickmode", "values").arr.map(_.str).toSet,
      Enumerate[TickMode].apply().map(_.mode).toSet
    )
    compareValues(
      SchemaTests.enumeratedAttributeValues("scatter", "groupnorm").toSet,
      Enumerate[GroupNorm].apply().map(_.label).toSet
    )
  }

  test("Marker symbols should be exhaustive") {
    val values     = SchemaTests.schema("traces")("scatter")("attributes")("marker")("symbol")("values").arr
    val fromSchema = values.collect { case ujson.Str(s) if !s.head.isDigit => s }.toSet
    val symbols    = Enumerate[Symbol].apply()
    compareValues(fromSchema, symbols.map(_.label).toSet)
    // the indices of the symbols come right before their names in the schema, as numbers and strings
    val indices = values.toSeq
      .sliding(3)
      .collect { case Seq(ujson.Num(idx), _, ujson.Str(name)) => name -> idx.toInt }
      .toMap
    for (symbol <- symbols)
      assertEquals(symbol.idx, indices(symbol.label), symbol.label)
  }

  test("Other enums should be exhaustive") {
    import plotly.layout._
    compareValues(
      SchemaTests.schema("traces")("bar")("layoutAttributes")("barmode")("values").arr.map(_.str).toSet,
      Enumerate[BarMode].apply().map(_.label).toSet
    )
    compareValues(
      SchemaTests.enumeratedAttributeValues("scatter", "fill").toSet,
      Enumerate[Fill].apply().map(_.label).toSet
    )
    // HoverOn has the flags of hoveron, and their combination
    val hoverOnFlags = SchemaTests.flagAttributeFlags("scatter", "hoveron")
    compareValues(
      hoverOnFlags.toSet + hoverOnFlags.mkString("+"),
      Enumerate[HoverOn].apply().map(_.label).toSet
    )
    compareValues(
      SchemaTests.traceAttributes("scatter")("marker")("sizemode")("values").arr.map(_.str).toSet,
      Enumerate[SizeMode].apply().map(_.label).toSet
    )
    compareValues(
      layoutAttribute("xaxis", "ticks", "values").arr.map(_.str).toSet,
      Enumerate[Ticks].apply().map(_.label).toSet
    )
    compareValues(
      layoutAttribute("xaxis", "side", "values").arr.map(_.str).toSet ++
        layoutAttribute("yaxis", "side", "values").arr.map(_.str),
      Enumerate[Side].apply().map(_.label).toSet
    )
  }

  test("Box mode should be exhaustive") {
    compareValues(
      SchemaTests.schema("traces")("box")("layoutAttributes")("boxmode")("values").arr.map(_.str).toSet,
      Enumerate[plotly.layout.BoxMode].apply().map(_.label).toSet
    )
  }

  test("Violin enums should be exhaustive") {
    compareValues(
      SchemaTests.enumeratedAttributeValues("violin", "side").toSet,
      Enumerate[ViolinSide].apply().map(_.label).toSet
    )
    compareValues(
      SchemaTests.enumeratedAttributeValues("violin", "spanmode").toSet,
      Enumerate[SpanMode].apply().map(_.label).toSet
    )
    compareValues(
      SchemaTests.enumeratedAttributeValues("violin", "scalemode").toSet,
      Enumerate[ViolinScaleMode].apply().map(_.label).toSet
    )
    compareValues(
      SchemaTests.schema("traces")("violin")("layoutAttributes")("violinmode")("values").arr.map(_.str).toSet,
      Enumerate[plotly.layout.BoxMode].apply().map(_.label).toSet
    )
  }

  test("Dash styles should include the named ones") {
    // plotly.js also accepts dash lengths, like "5px,10px,2px,2px", as dash styles
    compareValues(
      SchemaTests.schema("traces")("scatter")("attributes")("line")("dash")("values").arr.map(_.str).toSet,
      Enumerate[Dash].apply().map(_.label).toSet
    )
  }

  test("Axis types should be exhaustive") {
    compareValues(
      SchemaTests.schema("layout")("layoutAttributes")("xaxis")("type")("values").arr.map(_.str).toSet,
      Enumerate[AxisType].apply().map(_.label).toSet
    )
  }

  test("Waterfall enums should be exhaustive") {
    compareValues(
      SchemaTests.traceAttributes("waterfall")("connector")("mode")("values").arr.map(_.str).toSet,
      Enumerate[ConnectorMode].apply().map(_.label).toSet
    )
    compareValues(
      SchemaTests.schema("traces")("waterfall")("layoutAttributes")("waterfallmode")("values").arr.map(_.str).toSet,
      Enumerate[plotly.layout.BoxMode].apply().map(_.label).toSet
    )
  }

  test("Title positions should be exhaustive") {
    compareValues(
      SchemaTests.traceAttributes("pie")("title")("position")("values").arr.map(_.str).toSet,
      Enumerate[TitlePosition].apply().map(_.label).toSet
    )
  }

  test("Funnel modes should be exhaustive") {
    compareValues(
      SchemaTests.schema("traces")("funnel")("layoutAttributes")("funnelmode")("values").arr.map(_.str).toSet,
      Enumerate[plotly.layout.FunnelMode].apply().map(_.label).toSet
    )
  }

  test("Polar bar modes should be exhaustive") {
    compareValues(
      SchemaTests.schema("traces")("barpolar")("layoutAttributes")("barmode")("values").arr.map(_.str).toSet,
      Enumerate[plotly.layout.PolarBarMode].apply().map(_.label).toSet
    )
  }

  test("Polar enums should be exhaustive") {
    val polar = SchemaTests.schema("layout")("layoutAttributes")("polar")
    compareValues(
      polar("radialaxis")("categoryorder")("values").arr.map(_.str).toSet,
      Enumerate[CategoryOrder].apply().map(_.label).toSet
    )
    compareValues(
      polar("angularaxis")("thetaunit")("values").arr.map(_.str).toSet,
      Enumerate[ThetaUnit].apply().map(_.label).toSet
    )
    compareValues(
      polar("gridshape")("values").arr.map(_.str).toSet,
      Enumerate[PolarGridShape].apply().map(_.label).toSet
    )
    compareValues(
      polar("angularaxis")("direction")("values").arr.map(_.str).toSet,
      Enumerate[RotationDirection].apply().map(_.label).toSet
    )
  }

  test("Hierarchical trace enums should be exhaustive") {
    compareValues(
      SchemaTests.enumeratedAttributeValues("sunburst", "branchvalues").toSet,
      Enumerate[BranchValues].apply().map(_.label).toSet
    )
    compareValues(
      SchemaTests.traceAttributes("treemap")("tiling")("packing")("values").arr.map(_.str).toSet,
      Enumerate[TreemapPacking].apply().map(_.label).toSet
    )
  }

  test("Sankey enums should be exhaustive") {
    val sankey = SchemaTests.traceAttributes("sankey")
    compareValues(
      sankey("arrangement")("values").arr.map(_.str).toSet,
      Enumerate[SankeyArrangement].apply().map(_.label).toSet
    )
    compareValues(
      sankey("direction")("values").arr.map(_.str).toSet,
      Enumerate[SankeyDirection].apply().map(_.label).toSet
    )
    compareValues(
      sankey("node")("align")("values").arr.map(_.str).toSet,
      Enumerate[SankeyNodeAlign].apply().map(_.label).toSet
    )
    for (elem <- Seq("node", "link"))
      compareValues(
        sankey(elem)("sort")("values").arr.map(_.str).toSet,
        Enumerate[SankeySort].apply().map(_.label).toSet
      )
  }

  test("Calendars and period alignments should be exhaustive") {
    compareValues(
      SchemaTests.enumeratedAttributeValues("scatter", "xcalendar").toSet,
      Enumerate[Calendar].apply().map(_.label).toSet
    )
    compareValues(
      SchemaTests.enumeratedAttributeValues("scatter", "xperiodalignment").toSet,
      Enumerate[PeriodAlignment].apply().map(_.label).toSet
    )
  }

  test("Font enums should be exhaustive") {
    val font = SchemaTests.schema("layout")("layoutAttributes")("font")
    compareValues(font("style")("values").arr.map(_.str).toSet, Enumerate[FontStyle].apply().map(_.label).toSet)
    compareValues(font("variant")("values").arr.map(_.str).toSet, Enumerate[FontVariant].apply().map(_.label).toSet)
    compareValues(font("textcase")("values").arr.map(_.str).toSet, Enumerate[TextCase].apply().map(_.label).toSet)
  }

  test("Scatter fill and marker enums should be exhaustive") {
    val scatter                = SchemaTests.traceAttributes("scatter")
    def values(v: ujson.Value) = v("values").arr.map(_.str).toSet
    compareValues(values(scatter("fillpattern")("shape")), Enumerate[PatternShape].apply().map(_.label).toSet)
    compareValues(values(scatter("fillpattern")("fillmode")), Enumerate[PatternFillMode].apply().map(_.label).toSet)
    compareValues(values(scatter("fillgradient")("type")), Enumerate[GradientType].apply().map(_.label).toSet)
    compareValues(values(scatter("marker")("gradient")("type")), Enumerate[GradientType].apply().map(_.label).toSet)
    compareValues(values(scatter("stackgaps")), Enumerate[StackGaps].apply().map(_.label).toSet)
    compareValues(values(scatter("marker")("angleref")), Enumerate[MarkerAngleRef].apply().map(_.label).toSet)
  }

  test("Bar and histogram enums should be exhaustive") {
    val histogram              = SchemaTests.traceAttributes("histogram")
    def values(v: ujson.Value) = v("values").arr.map(_.str).toSet
    compareValues(values(histogram("constraintext")), Enumerate[ConstrainText].apply().map(_.label).toSet)
    compareValues(values(histogram("insidetextanchor")), Enumerate[InsideTextAnchor].apply().map(_.label).toSet)
    compareValues(
      values(histogram("cumulative")("direction")),
      Enumerate[CumulativeDirection].apply().map(_.label).toSet
    )
    compareValues(values(histogram("cumulative")("currentbin")), Enumerate[CurrentBin].apply().map(_.label).toSet)
  }

  test("Box enums should be exhaustive") {
    val box = SchemaTests.traceAttributes("box")
    compareValues(
      box("quartilemethod")("values").arr.map(_.str).toSet,
      Enumerate[QuartileMethod].apply().map(_.label).toSet
    )
    compareValues(box("sizemode")("values").arr.map(_.str).toSet, Enumerate[BoxSizeMode].apply().map(_.label).toSet)
    // the flags, and their combination
    val flags = box("hoveron")("flags").arr.map(_.str)
    compareValues((flags :+ flags.mkString("+")).toSet, Enumerate[BoxHoverOn].apply().map(_.label).toSet)
  }

  test("Coordinate types should be exhaustive") {
    compareValues(
      SchemaTests.enumeratedAttributeValues("heatmap", "xtype").toSet,
      Enumerate[CoordinateType].apply().map(_.label).toSet
    )
  }

  test("Text position should be exhaustive") {
    val fromSchema = SchemaTests
      .enumeratedAttributeValues("scatter", "textposition")
      .toSet

    val fromLib = Enumerate[TextPosition]
      .apply()
      .map(_.label)
      .toSet

    compareValues(fromSchema, fromLib)
  }

}
