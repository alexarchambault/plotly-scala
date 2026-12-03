package plotly
package layout

sealed abstract class HoverMode(val label: String) extends Product with Serializable

object HoverMode {
  case object X        extends HoverMode("x")
  case object Y        extends HoverMode("y")
  case object Closest  extends HoverMode("closest")
  case object XUnified extends HoverMode("x unified")
  case object YUnified extends HoverMode("y unified")

  /** Disables hover interactions (written as `false` in JSON) */
  case object False extends HoverMode("false")
}
