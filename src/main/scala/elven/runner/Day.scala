package elven.runner

import java.util.Locale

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
    val (one, msOne) = timed(solveOne(input))
    println(String.format(Locale.ROOT, "part one: %s (%.2f ms)", one, msOne))
    val (two, msTwo) = timed(solveTwo(input))
    println(String.format(Locale.ROOT, "part two: %s (%.2f ms)", two, msTwo))

  /** Runs against `<year>/<resourceName>` on the classpath. */
  def run(year: Int, resourceName: String): Unit =
    run(s"$year/$resourceName")

  private def timed[A](body: => A): (A, Double) =
    val start = System.nanoTime()
    val result = body
    (result, (System.nanoTime() - start) / 1e6)
