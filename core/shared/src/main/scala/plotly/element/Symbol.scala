package plotly
package element
import dataclass.data

sealed abstract class Symbol(label0: String, idx0: Int) extends Product with Serializable {
  def idx: Int      = idx0 + (if (open) 100 else 0)
  def label: String = label0 + (if (open) "-open" else "")
  def open: Boolean
}

object Symbol {
  sealed abstract class DotSymbol(label0: String, idx0: Int) extends Symbol(label0, idx0) {
    override def idx: Int      = super.idx + (if (dot) 200 else 0)
    override def label: String = super.label + (if (dot) "-dot" else "")
    def dot: Boolean
  }

  @data(
    deprecatedSetters = true,
    deprecatedSettersMessage = "Use copy instead",
    deprecatedSettersSince = "0.9.0"
  ) final case class Circle(open: Boolean = false, dot: Boolean = false) extends DotSymbol("circle", 0)
  @data(
    deprecatedSetters = true,
    deprecatedSettersMessage = "Use copy instead",
    deprecatedSettersSince = "0.9.0"
  ) final case class Square(open: Boolean = false, dot: Boolean = false) extends DotSymbol("square", 1)
  @data(
    deprecatedSetters = true,
    deprecatedSettersMessage = "Use copy instead",
    deprecatedSettersSince = "0.9.0"
  ) final case class Diamond(open: Boolean = false, dot: Boolean = false) extends DotSymbol("diamond", 2)
  @data(
    deprecatedSetters = true,
    deprecatedSettersMessage = "Use copy instead",
    deprecatedSettersSince = "0.9.0"
  ) final case class Cross(open: Boolean = false, dot: Boolean = false) extends DotSymbol("cross", 3)

  // symbols added after the ones above, that don't have @data setters (deprecated anyway)
  final case class X(open: Boolean = false, dot: Boolean = false)              extends DotSymbol("x", 4)
  final case class TriangleUp(open: Boolean = false, dot: Boolean = false)     extends DotSymbol("triangle-up", 5)
  final case class TriangleDown(open: Boolean = false, dot: Boolean = false)   extends DotSymbol("triangle-down", 6)
  final case class TriangleLeft(open: Boolean = false, dot: Boolean = false)   extends DotSymbol("triangle-left", 7)
  final case class TriangleRight(open: Boolean = false, dot: Boolean = false)  extends DotSymbol("triangle-right", 8)
  final case class TriangleNe(open: Boolean = false, dot: Boolean = false)     extends DotSymbol("triangle-ne", 9)
  final case class TriangleSe(open: Boolean = false, dot: Boolean = false)     extends DotSymbol("triangle-se", 10)
  final case class TriangleSw(open: Boolean = false, dot: Boolean = false)     extends DotSymbol("triangle-sw", 11)
  final case class TriangleNw(open: Boolean = false, dot: Boolean = false)     extends DotSymbol("triangle-nw", 12)
  final case class Pentagon(open: Boolean = false, dot: Boolean = false)       extends DotSymbol("pentagon", 13)
  final case class Hexagon(open: Boolean = false, dot: Boolean = false)        extends DotSymbol("hexagon", 14)
  final case class Hexagon2(open: Boolean = false, dot: Boolean = false)       extends DotSymbol("hexagon2", 15)
  final case class Octagon(open: Boolean = false, dot: Boolean = false)        extends DotSymbol("octagon", 16)
  final case class Star(open: Boolean = false, dot: Boolean = false)           extends DotSymbol("star", 17)
  final case class Hexagram(open: Boolean = false, dot: Boolean = false)       extends DotSymbol("hexagram", 18)
  final case class StarTriangleUp(open: Boolean = false, dot: Boolean = false) extends DotSymbol("star-triangle-up", 19)
  final case class StarTriangleDown(open: Boolean = false, dot: Boolean = false)
      extends DotSymbol("star-triangle-down", 20)
  final case class StarSquare(open: Boolean = false, dot: Boolean = false)  extends DotSymbol("star-square", 21)
  final case class StarDiamond(open: Boolean = false, dot: Boolean = false) extends DotSymbol("star-diamond", 22)
  final case class DiamondTall(open: Boolean = false, dot: Boolean = false) extends DotSymbol("diamond-tall", 23)
  final case class DiamondWide(open: Boolean = false, dot: Boolean = false) extends DotSymbol("diamond-wide", 24)
  final case class Hourglass(open: Boolean = false)                         extends Symbol("hourglass", 25)
  final case class Bowtie(open: Boolean = false)                            extends Symbol("bowtie", 26)
  final case class CircleCross(open: Boolean = false)                       extends Symbol("circle-cross", 27)
  final case class CircleX(open: Boolean = false)                           extends Symbol("circle-x", 28)
  final case class SquareCross(open: Boolean = false)                       extends Symbol("square-cross", 29)
  final case class SquareX(open: Boolean = false)                           extends Symbol("square-x", 30)
  final case class DiamondCross(open: Boolean = false)                      extends Symbol("diamond-cross", 31)
  final case class DiamondX(open: Boolean = false)                          extends Symbol("diamond-x", 32)
  final case class CrossThin(open: Boolean = false)                         extends Symbol("cross-thin", 33)
  final case class XThin(open: Boolean = false)                             extends Symbol("x-thin", 34)
  final case class Asterisk(open: Boolean = false)                          extends Symbol("asterisk", 35)
  final case class Hash(open: Boolean = false, dot: Boolean = false)        extends DotSymbol("hash", 36)
  final case class YUp(open: Boolean = false)                               extends Symbol("y-up", 37)
  final case class YDown(open: Boolean = false)                             extends Symbol("y-down", 38)
  final case class YLeft(open: Boolean = false)                             extends Symbol("y-left", 39)
  final case class YRight(open: Boolean = false)                            extends Symbol("y-right", 40)
  final case class LineEw(open: Boolean = false)                            extends Symbol("line-ew", 41)
  final case class LineNs(open: Boolean = false)                            extends Symbol("line-ns", 42)
  final case class LineNe(open: Boolean = false)                            extends Symbol("line-ne", 43)
  final case class LineNw(open: Boolean = false)                            extends Symbol("line-nw", 44)
  final case class ArrowUp(open: Boolean = false)                           extends Symbol("arrow-up", 45)
  final case class ArrowDown(open: Boolean = false)                         extends Symbol("arrow-down", 46)
  final case class ArrowLeft(open: Boolean = false)                         extends Symbol("arrow-left", 47)
  final case class ArrowRight(open: Boolean = false)                        extends Symbol("arrow-right", 48)
  final case class ArrowBarUp(open: Boolean = false)                        extends Symbol("arrow-bar-up", 49)
  final case class ArrowBarDown(open: Boolean = false)                      extends Symbol("arrow-bar-down", 50)
  final case class ArrowBarLeft(open: Boolean = false)                      extends Symbol("arrow-bar-left", 51)
  final case class ArrowBarRight(open: Boolean = false)                     extends Symbol("arrow-bar-right", 52)
  final case class Arrow(open: Boolean = false)                             extends Symbol("arrow", 53)
  final case class ArrowWide(open: Boolean = false)                         extends Symbol("arrow-wide", 54)
}
