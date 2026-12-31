package elven.runner

/** Two-part Advent of Code solution runner. */
trait Day:
  type OutputOne
  type OutputTwo

  def solveOne(input: Input): OutputOne
  def solveTwo(input: Input): OutputTwo

  /** Warms file I/O once, then runs and prints each part with wall-clock ms. */
  def run(resourceName: String): Unit =
    val input = Input.Real(resourceName)
    val _ = input.nonEmptyLines
    val (one, nanosOne) = timedNanos(solveOne(input))
    println(s"part one: $one (${formatMs(nanosOne)})")
    val (two, nanosTwo) = timedNanos(solveTwo(input))
    println(s"part two: $two (${formatMs(nanosTwo)})")

  /** Runs against `<year>/<resourceName>` on the classpath. */
  def run(year: Int, resourceName: String): Unit =
    run(s"$year/$resourceName")

  private def timedNanos[A](body: => A): (A, Long) =
    val start = System.nanoTime()
    val result = body
    (result, (System.nanoTime() - start).max(0L))

  private def formatMs(nanos: Long): String =
    val hundredths = (nanos + 5_000L) / 10_000L
    val whole = hundredths / 100L
    val frac = hundredths % 100L
    s"$whole.${if frac < 10 then s"0$frac" else frac} ms"
end Day
