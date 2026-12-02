package plotly.element

import dataclass.data

/** Bins of histograms
  *
  * Any of these can be left unset, for plotly.js to compute them. They can be numbers, or strings
  * for dates (like `"2020-01-01"` for `start` and `end`, or `"M1"`, one month, for `size`).
  */
@data(
  optionSetters = true,
  nullOptionBuilderMethodName = "from",
  nullOptionCopyMethodName = "updated",
  deprecatedSetters = true,
  deprecatedSettersMessage = "Use updated instead",
  deprecatedSettersSince = "0.8.6"
) final case class Bins(
    start: Option[Element] = None,
    end: Option[Element] = None,
    size: Option[Element] = None
)

object Bins {
  def apply(start: Double, end: Double, size: Double): Bins =
    Bins(Some(Element.fromDouble(start)), Some(Element.fromDouble(end)), Some(Element.fromDouble(size)))
}
