package plotly
package element

import dataclass.data

/** The style of the increasing or decreasing items of financial traces (`increasing` and
  * `decreasing` of ohlc and candlestick traces in plotly.js)
  *
  * @param fillcolor
  *   the fill color of the boxes of candlestick traces (ohlc traces don't accept it)
  */
@data(
  optionSetters = true,
  nullOptionBuilderMethodName = "from",
  nullOptionCopyMethodName = "updated",
  deprecatedSetters = true,
  deprecatedSettersMessage = "Use updated instead",
  deprecatedSettersSince = "0.8.6"
) final case class DirectionStyle(
    line: Option[Line] = None,
    fillcolor: Option[Color] = None
)
