package plotly

import scala.collection.mutable.ArrayBuffer

class SequenceTests extends munit.FunSuite {

  test("The implicit sequence conversion should convert a List to a Sequence") {
    assertEquals(List(1, 2, 3): Sequence, Sequence.Doubles(List(1d, 2d, 3d)))
  }

  test("The implicit sequence conversion should convert a mutable ArrayBuffer to a Sequence") {
    assertEquals(ArrayBuffer(1, 2, 3): Sequence, Sequence.Doubles(List(1d, 2d, 3d)))
  }

  test("The implicit sequence conversion should convert a nested mutable ArrayBuffer to a Sequence") {
    val mutableNestedDoubles: ArrayBuffer[ArrayBuffer[Double]] = ArrayBuffer(
      ArrayBuffer(1d, 2d),
      ArrayBuffer(3d, 4d)
    )

    val nestedDoublesList: List[List[Double]] = List(
      List(1d, 2d),
      List(3d, 4d)
    )

    assertEquals(mutableNestedDoubles: Sequence, Sequence.NestedDoubles(nestedDoublesList))
  }

  test("The implicit sequence conversion should convert nested strings to a Sequence") {
    assertEquals(
      Seq(Seq("2024", "2025"), Seq("Q1", "Q1")): Sequence,
      Sequence.NestedStrings(Seq(Seq("2024", "2025"), Seq("Q1", "Q1")))
    )
  }

  test("sequences of java.time values should convert to date-time sequences") {
    val expected = Sequence.DateTimes(Seq(element.LocalDateTime(2020, 4, 18, 14, 52, 52)))
    assertEquals(Seq(java.time.LocalDateTime.parse("2020-04-18T14:52:52")): Sequence, expected)
    assertEquals(Seq(java.time.Instant.parse("2020-04-18T14:52:52Z")): Sequence, expected)
    assertEquals(
      Seq(java.time.LocalDate.parse("2020-04-18")): Sequence,
      Sequence.DateTimes(Seq(element.LocalDateTime(2020, 4, 18, 0, 0, 0)))
    )
  }

}
