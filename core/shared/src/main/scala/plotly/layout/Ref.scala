package plotly
package layout

import plotly.element._

sealed abstract class Ref(val label: String) extends Product with Serializable

object Ref {
  case object Paper extends Ref("paper")
  // the whole container, margins included (accepted by the yref of legends and the refs of titles)
  case object Container                      extends Ref("container")
  case class Axis(underlying: AxisReference) extends Ref(underlying.label)
}
