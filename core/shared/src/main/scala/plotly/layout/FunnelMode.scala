package plotly
package layout

/** How the bars of funnel traces at the same location are displayed (`funnelmode` in plotly.js)
  *
  * Like [[BarMode]], without `relative` that funnels don't accept
  */
sealed abstract class FunnelMode(val label: String) extends Product with Serializable

object FunnelMode {
  case object Stack   extends FunnelMode("stack")
  case object Group   extends FunnelMode("group")
  case object Overlay extends FunnelMode("overlay")
}
