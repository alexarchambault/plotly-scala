package plotly
package element

import dataclass.data

/** The style of the leaves of sunburst and icicle traces (`leaf` in plotly.js) */
@data(
  optionSetters = true,
  nullOptionBuilderMethodName = "from",
  nullOptionCopyMethodName = "updated",
  deprecatedSetters = true,
  deprecatedSettersMessage = "Use updated instead",
  deprecatedSettersSince = "0.9.0"
) final case class Leaf(
    opacity: Option[Double] = None
)
