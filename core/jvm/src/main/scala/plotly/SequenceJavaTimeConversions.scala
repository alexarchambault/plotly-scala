package plotly

import java.time.{Instant, LocalDate, LocalDateTime => JavaLocalDateTime}

import plotly.element.LocalDateTime

import scala.language.implicitConversions

/** Conversions of sequences of java.time values to date-time sequences, like those of
  * [[plotly.element.PlotlyJavaTimeConversions]] for single values
  */
trait SequenceJavaTimeConversions {

  implicit def fromJavaLocalDateTimeSeq(seq: Seq[JavaLocalDateTime]): Sequence =
    Sequence.DateTimes(seq.map(LocalDateTime.fromJavaLocalDateTime))
  implicit def fromJavaInstantSeq(seq: Seq[Instant]): Sequence =
    Sequence.DateTimes(seq.map(LocalDateTime.fromJavaInstant))
  implicit def fromJavaLocalDateSeq(seq: Seq[LocalDate]): Sequence =
    Sequence.DateTimes(seq.map(LocalDateTime.fromJavaLocalDate))
}
