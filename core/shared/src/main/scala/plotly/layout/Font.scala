package plotly
package layout

import dataclass.{data, since}
import plotly.element._

@data(
  optionSetters = true,
  nullOptionBuilderMethodName = "from",
  nullOptionCopyMethodName = "updated",
  deprecatedSetters = true,
  deprecatedSettersMessage = "Use updated instead",
  deprecatedSettersSince = "0.8.6"
) final case class Font(
    size: Option[Double] = None,
    family: Option[String] = None,
    color: Option[Color] = None,
    @since("0.8.6")
    weight: Option[FontWeight] = None,
    style: Option[FontStyle] = None,
    variant: Option[FontVariant] = None,
    textcase: Option[TextCase] = None,
    lineposition: Option[String] = None,
    shadow: Option[String] = None
)

object Font {

  def apply(size: Double, family: String, color: Color): Font =
    Font(Some(size), Some(family), Some(color))

  def apply(size: Double, family: String): Font =
    Font(Some(size), Some(family), None)

  def apply(size: Double): Font =
    Font(Some(size), None, None)

  def apply(color: Color): Font =
    Font(None, None, Some(color))
}
