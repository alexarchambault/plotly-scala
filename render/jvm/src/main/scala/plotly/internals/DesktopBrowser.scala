package plotly.internals

import java.awt.Desktop
import java.net.URI

private[plotly] object DesktopBrowser {

  /** Opens URIs in a browser with `java.awt.Desktop`, if it supports it */
  lazy val browse: Option[URI => Unit] =
    if (Desktop.isDesktopSupported)
      Some(Desktop.getDesktop)
        .filter(_.isSupported(Desktop.Action.BROWSE))
        .map(desktop => (uri: URI) => desktop.browse(uri))
    else None

}
