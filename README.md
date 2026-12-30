# elven

_Finely forged, zero-dependency Scala 3 machinery for Advent of Code and algorithmic puzzles._

Most puzzle code fails in the seams: `y` pointing up in your head and down in your array, a mutable grid aliasing an earlier state in a search queue, `Double` rounding away a whole-number intersection at $10^{14}$, or a negative weight sneaking into Dijkstra. **`elven`** puts those invariants in the type system and keeps the hot paths unboxed.

---

## Design Principles

- **Two coordinate worlds that never cross wires.** `Position(row, col)` + `Direction` index 2D arrays (`row` grows down); `Point(x, y)` / `Vec2` + `Cardinal` live on the Cartesian plane (`y` grows up). Mixing them fails at compile time, not after 20 minutes of debugging `dy = -1`.
- **Immutable values at the boundary, raw arrays in the engine.** `Grid[T]` and `Graph[V, W]` have value equality so they drop straight into `Set`s and `Map`s. When a tight loop needs in-place writes, `grid.mutate` and `grid.withMutable` run on an unboxed `Array` copy (`ClassTag`) and hand back a clean value.
- **Zero-cost guarantees via Scala 3.** `NonNegative[W]` is an `opaque type` whose literal constructor (`NonNegative(10)`, `Neighbour.nonNeg(next, 10)`) rejects negatives at compile time. `Parser[+A]` is an `opaque type` over `(String, Int)`—backtracking advances an integer cursor without slicing substrings, and failures point at `line.col` with a `^` caret.
- **Zero runtime dependencies.** Pure Scala 3 standard library. Pull everything in with `import elven.all.*` when racing the clock, or import individual domains when you want surgical scope.

---

## Architecture at a Glance

Dependencies flow strictly bottom-up:

```text
                       ┌───────────────────┐
                       │     elven.all     │   one-line AoC prelude
                       └─────────┬─────────┘
             ┌───────────────────┼───────────────────┐
             ▼                   ▼                   ▼
     ┌───────────────┐   ┌───────────────┐   ┌───────────────┐
     │  elven.space  │   │  elven.parse  │   │ elven.runner  │
     │ Grid, Point,  │   │  zero-slice   │   │  Day, Input   │
     │ Position, Vec2│   │    Parser     │   │  (timed runs) │
     └───────┬───────┘   └───────────────┘   └───────────────┘
             ▼
     ┌───────────────┐   ┌───────────────┐
     │  elven.graph  │   │  elven.data   │
     │ Graph, Search,│   │  DisjointSet  │
     │    Iterate    │   │ (Ints/Mutable)│
     └───────┬───────┘   └───────────────┘
             ▼
     ┌───────────────┐
     │ elven.algebra │
     │Semigroup/Monoid│
     │Rational, NonNeg│
     │ LinearSystem  │
     └───────────────┘
```

---

## Field Guide

### 1. Grids, Floods, and Scoped Mutation (`elven.space`)

```scala
import elven.all.*

val cave = Grid.parse(rawText)
val start = cave.find(_ == 'S').get

// Seal every dead-end '.' cell in place on an unboxed Array[Char], return a fresh Grid[Char]
val sealedCave: Grid[Char] = Iterate.fixedPoint(cave): g =>
  g.mutate: m =>
    for p <- g.findAll(_ == '.') if g.neighbours4(p).count(g(_) != '#') <= 1 do
      m(p) = '#'
```

### 2. State-Space Search Without Graph Boilerplate (`elven.graph`)

`Search` runs BFS, DFS, connected components, Dijkstra, and A* over _any_ value type—no need to materialize a `Graph` when transitions are computed on the fly:

```scala
final case class Cruiser(pos: Position, heading: Direction, streak: Int)

val distances = Search.dijkstra(Cruiser(Position(0, 0), Direction.Right, 0)): state =>
  for
    dir <- Seq(state.heading, state.heading.turnLeft, state.heading.turnRight)
    nextStreak = if dir == state.heading then state.streak + 1 else 1
    if nextStreak <= 3
    nextPos = state.pos + dir
    if heatLoss.contains(nextPos)
  yield Neighbour.unsafeNonNeg(Cruiser(nextPos, dir, nextStreak), heatLoss(nextPos))
```

_(When you do want an explicit graph, `Graph.directed`, `Graph.undirected`, `Graph.directedMatrix`, and `Graph.explore` give you immutable adjacency-list and bitset-backed matrix graphs.)_

### 3. Exact Algebra & Underdetermined Systems (`elven.algebra`)

`LinearSystem` runs Gauss-Jordan elimination over `Double` (with epsilon pivoting) or exact `Rational` (`BigInt` numerator/denominator)—reporting every uniquely determined variable even when other variables remain free:

```scala
import LinearSystem.Equation

val eqs = Seq(
  Equation.fixed("a", Rational(10)),
  Equation.equalsZero("mid" -> Rational(2), "a" -> Rational(-1), "b" -> Rational(-1)),
  Equation.fixed("b", Rational(24)),
  Equation.equalsZero("free1" -> Rational(1), "free2" -> Rational(-1)) // unconstrained pair
)

val sol = LinearSystem.solve(eqs).get
sol("mid")        // Rational(17) — exact, unaffected by free1/free2
sol.undetermined  // Set("free1", "free2")
```

And `Semigroup` / `Monoid` combine maps, tuples, options, sets, and numbers in a single pass:

```scala
val totals = lines.foldMap(s => (1, s.length, Map(s.head -> 1)))
// (lineCount, totalChars, countsByFirstChar)
```

### 4. Cursor Parsers With Caret Errors (`elven.parse`)

```scala
import Parser.*

val vec3: Parser[(Long, Long, Long)] =
  ((long <* string(", ")) ** (long <* string(", ")) ** long).map:
    case ((x, y), z) => (x, y, z)

val hailstone = (vec3 <* string(" @ ")) ** vec3
hailstone.unsafeRun("19, 13, 30 @ -2, 1, -2")
// ((19, 13, 30), (-2, 1, -2))
```

On malformed input, `Failure.format` points straight to the furthest character reached:

```text
1.9 expected long
19, 13, oops @ -2, 1, -2
        ^
```

---

## Writing a Puzzle Day (`elven.runner`)

`Day` warms input I/O once and times both parts independently; `Input` supports flat classpath resources, year-scoped folders (`src/main/resources/2026/day01.txt`), and `Input.Inline` for unit tests:

```scala
package y2026

import elven.all.*

object Day01 extends Day:
  type OutputOne = Long
  type OutputTwo = Long

  def solveOne(input: Input): Long =
    val factor = input.pick(sample = 10L, real = 1_000_000L)
    input.nonEmptyLines.size * factor

  def solveTwo(input: Input): Long =
    0L

  @main def run2026Day01: Unit = run(2026, "day01.txt")
```

```text
part one: 142000000 (0.41 ms)
part two: 0 (0.01 ms)
```

---

## Getting Started

**`sbt` (`build.sbt`):**

```scala
libraryDependencies += "io.github.omar-s-ta" %% "elven" % "0.1.0-SNAPSHOT"
```

**`scala-cli`:**

```scala
//> using scala 3.10.1
//> using dep io.github.omar-s-ta::elven:0.1.0-SNAPSHOT
```

**Building locally (requires `sbt 2.1.4+`):**

```bash
sbt test          # run all suites
sbt doc           # build Scaladoc site
sbt publishLocal  # publish to local Ivy cache
```

## License

[Apache License, Version 2.0](LICENSE) — Copyright 2026 Omar Saber.
