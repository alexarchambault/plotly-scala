package plotly.internals

import java.net.URI

private[plotly] object DesktopBrowser {

  /** Opens URIs in a browser with `java.awt.Desktop` on the JVM, which Scala Native doesn't have */
  def browse: Option[URI => Unit] = None

}
