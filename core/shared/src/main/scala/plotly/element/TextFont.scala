package plotly
package element

import dataclass.{data, since}

@data(
  optionSetters = true,
  nullOptionBuilderMethodName = "from",
  nullOptionCopyMethodName = "updated",
  deprecatedSetters = true,
  deprecatedSettersMessage = "Use updated instead",
  deprecatedSettersSince = "0.9.0"
) final case class TextFont(
    family: Option[String] = None,
    @since("0.9.0")
    color: Option[OneOrSeq[Color]] = None,
    size: Option[OneOrSeq[Double]] = None,
    weight: Option[FontWeight] = None,
    style: Option[FontStyle] = None,
    variant: Option[FontVariant] = None,
    textcase: Option[TextCase] = None,
    lineposition: Option[String] = None,
    shadow: Option[String] = None
)

object TextFont {
  def apply(family: String): TextFont =
    TextFont(family = Some(family))
}
