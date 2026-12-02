package plotly.element

sealed abstract class HistNorm(val label: String) extends Product with Serializable

object HistNorm {
  // no normalization: the bin heights are the number of occurrences, the default of plotly.js
  case object Count              extends HistNorm("")
  case object Percent            extends HistNorm("percent")
  case object Probability        extends HistNorm("probability")
  case object Density            extends HistNorm("density")
  case object ProbabilityDensity extends HistNorm("probability density")
}
