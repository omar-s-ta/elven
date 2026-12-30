package elven.runner

import java.io.FileNotFoundException
import java.util.Locale

class InputSuite extends munit.FunSuite:

  test(
    "Inline: normalises CRLF, drops trailing newlines, keeps trailing spaces"
  ):
    val in = Input.Inline("a  \r\n\r\nb \n\n\n")
    assertEquals(in.raw, "a  \n\nb ")
    assertEquals(in.lines, Vector("a  ", "", "b "))
    assertEquals(in.nonEmptyLines, Vector("a  ", "b "))

  test("Inline: empty and all-newline inputs yield empty raw and lines"):
    for empty <- Seq(Input.Inline(""), Input.Inline("\n\r\n\n")) do
      assertEquals(empty.raw, "")
      assertEquals(empty.lines, Vector.empty)
      assertEquals(empty.nonEmptyLines, Vector.empty)

  test(
    "pick: Sample and Inline choose sample lazily; Real chooses real lazily"
  ):
    var realEvaluated = false
    assertEquals(
      Input.Inline("x").pick("sample", { realEvaluated = true; "real" }),
      "sample"
    )
    assertEquals(
      Input
        .Sample("sample01.txt")
        .pick("sample", { realEvaluated = true; "real" }),
      "sample"
    )
    assert(!realEvaluated)

    var sampleEvaluated = false
    assertEquals(
      Input
        .Real("day01.txt")
        .pick({ sampleEvaluated = true; "sample" }, "real"),
      "real"
    )
    assert(!sampleEvaluated)

  test(
    "Real and Sample load flat and year-scoped classpath resources, pattern-match, and pick lazily"
  ):
    val flat = Input.Real("day01.txt")
    assertEquals(flat.raw, "flat-real  \nline2")
    assertEquals(flat.lines, Vector("flat-real  ", "line2"))
    assertEquals(Input.Sample("sample01.txt").raw, "flat-sample")

    val yrReal = Input.Real(2026, "day01.txt")
    val yrSample = Input.Sample(2026, "sample01.txt")
    assertEquals(yrReal.nonEmptyLines, Vector("10", "20", "30"))
    assertEquals(yrSample.lines, Vector("1", "2"))

    val realMatched = yrReal match
      case Input.Real("2026/day01.txt") => true
      case _                            => false
    val sampleMatched = yrSample match
      case Input.Sample("2026/sample01.txt") => true
      case _                                 => false
    assert(realMatched)
    assert(sampleMatched)

    var unusedBranch = false
    assertEquals(
      yrReal.pick({ unusedBranch = true; "sample" }, "real"),
      "real"
    )
    assertEquals(
      yrSample.pick("sample", { unusedBranch = true; "real" }),
      "sample"
    )
    assert(!unusedBranch)

  test("missing flat and year-scoped classpath resources throw FileNotFoundException"):
    for missing <- Seq(
        Input.Real("does-not-exist.txt"),
        Input.Sample("does-not-exist.txt"),
        Input.Real(2026, "does-not-exist.txt"),
        Input.Sample(2026, "does-not-exist.txt")
      )
    do intercept[FileNotFoundException](missing.raw)

  test(
    "Day.run and Day.run(year, name) warm input, format dot-decimal ms under comma locales, and run in order"
  ):
    val events = Vector.newBuilder[String]
    object DemoDay extends Day:
      type OutputOne = Int
      type OutputTwo = Int
      def solveOne(input: Input): Int =
        events += "one"
        input.nonEmptyLines.size
      def solveTwo(input: Input): Int =
        events += "two"
        input.lines.headOption.fold(0)(_.length)

    val prevLocale = Locale.getDefault
    try
      Locale.setDefault(Locale.GERMANY)

      val flatOut = new java.io.ByteArrayOutputStream()
      Console.withOut(flatOut)(DemoDay.run("day01.txt"))
      val flatLines = flatOut.toString("UTF-8").linesIterator.toVector
      assertEquals(flatLines.size, 2)
      assert(
        flatLines(0).matches("""part one: 2 \(\d+\.\d{2} ms\)"""),
        flatLines(0)
      )
      assert(
        flatLines(1).matches("""part two: 11 \(\d+\.\d{2} ms\)"""),
        flatLines(1)
      )

      val yrOut = new java.io.ByteArrayOutputStream()
      Console.withOut(yrOut)(DemoDay.run(2026, "day01.txt"))
      val yrLines = yrOut.toString("UTF-8").linesIterator.toVector
      assertEquals(yrLines.size, 2)
      assert(
        yrLines(0).matches("""part one: 3 \(\d+\.\d{2} ms\)"""),
        yrLines(0)
      )
      assert(
        yrLines(1).matches("""part two: 2 \(\d+\.\d{2} ms\)"""),
        yrLines(1)
      )
      assertEquals(events.result(), Vector("one", "two", "one", "two"))
    finally Locale.setDefault(prevLocale)
