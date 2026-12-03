package plotly.element

sealed abstract class GroupNorm(val label: String) extends Product with Serializable

object GroupNorm {
  // no normalization, the default of plotly.js
  case object Disabled extends GroupNorm("")
  case object Fraction extends GroupNorm("fraction")
  case object Percent  extends GroupNorm("percent")
}
