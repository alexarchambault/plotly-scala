package plotly.layout

import dataclass.data
import plotly.element.{Color, Element, Line}

@data(
  optionSetters = true,
  nullOptionBuilderMethodName = "from",
  nullOptionCopyMethodName = "updated",
  deprecatedSetters = true,
  deprecatedSettersMessage = "Use updated instead",
  deprecatedSettersSince = "0.8.6"
) final case class Shape(
    `type`: Option[String] = None,
    xref: Option[String] = None,
    yref: Option[String] = None,
    x0: Option[Element] = None,
    y0: Option[Element] = None,
    x1: Option[Element] = None,
    y1: Option[Element] = None,
    fillcolor: Option[Color] = None,
    opacity: Option[Double] = None,
    line: Option[Line] = None
)
