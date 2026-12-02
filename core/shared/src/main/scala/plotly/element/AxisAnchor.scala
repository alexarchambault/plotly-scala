package plotly
package element

import dataclass.data

sealed abstract class AxisAnchor(val label: String) extends Product with Serializable

object AxisAnchor {
  @data(
    deprecatedSetters = true,
    deprecatedSettersMessage = "Use copy instead",
    deprecatedSettersSince = "0.8.6"
  ) final case class Reference(axisReference: AxisReference) extends AxisAnchor(axisReference.label)
  case object Free                                           extends AxisAnchor("free")

  // Used to be a distinct case object, written as "y" like Reference(AxisReference.Y), and read
  // back as either of them
  val Y: AxisAnchor = Reference(AxisReference.Y)
}
