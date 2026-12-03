package plotly
package layout

/** How the bars of barpolar traces at the same location are displayed (`barmode` of polar subplots
  * in plotly.js)
  *
  * Like [[BarMode]], with only the values polar subplots accept
  */
sealed abstract class PolarBarMode(val label: String) extends Product with Serializable

object PolarBarMode {
  case object Stack   extends PolarBarMode("stack")
  case object Overlay extends PolarBarMode("overlay")
}
