package plotly.internals

import java.util.{Properties => JProperties}

object Properties {

  private def resourcePath = "plotly/plotly-scala.properties"

  private lazy val props = {
    val p  = new JProperties
    val is = getClass.getClassLoader.getResourceAsStream(resourcePath)
    if (is != null)
      try p.load(is)
      finally is.close()
    p
  }

  // fails right away if it's missing, rather than getting things like
  // https://cdn.plot.ly/plotly-null.min.js later on
  lazy val plotlyJsVersion: String =
    Option(props.getProperty("plotly-js-version")).getOrElse {
      throw new IllegalStateException(s"plotly-js-version not found in resource $resourcePath")
    }
  lazy val version: String    = props.getProperty("version")
  lazy val commitHash: String = props.getProperty("commit-hash")

}
