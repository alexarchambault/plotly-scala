package plotly
package layout

sealed abstract class TraceOrder(val label: String) extends Product with Serializable

object TraceOrder {
  case object Normal          extends TraceOrder("normal")
  case object Reversed        extends TraceOrder("reversed")
  case object Grouped         extends TraceOrder("grouped")
  case object GroupedReversed extends TraceOrder("grouped+reversed")
}
