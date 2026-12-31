# Changelog

## [0.2.0](https://github.com/omar-s-ta/elven/compare/v0.1.0...v0.2.0) (2026-12-31)


### Features

* cross-publish for Scala Native 0.5 ([afde2ab](https://github.com/omar-s-ta/elven/commit/afde2abb6eb84a2b4a2480a3c187f44f128b78b6))

## [0.1.0](https://github.com/omar-s-ta/elven/releases/tag/v0.1.0) (2026-12-30)

### Features

* **`elven.space`:** 2D immutable `Grid` and array-backed `Grid.Mutable` (`mutate`, `withMutable`), array coordinates (`Position`, `Direction`, `Direction8`), and Cartesian geometry (`Point`, `Vec2`, `Cardinal`, `Compass`).
* **`elven.graph`:** `Search` (`bfs`, `dfs`, `reachable`, `components`, `dijkstra`, `aStar`), immutable/implicit `Graph` (`Directed`, `Undirected`, `Implicit`), and `@tailrec` `Iterate` steppers.
* **`elven.data`:** Union-find structures (`DisjointSet.Ints` and `DisjointSet.Mutable`).
* **`elven.algebra`:** `Semigroup` and `Monoid` (`|+|`, `combineAll`, `foldMap`), exact `Rational` fractions, `NonNegative` refined numbers, and Gauss-Jordan `LinearSystem` solver.
* **`elven.parse`:** Backtracking cursor `Parser` combinators with `line.col` caret diagnostics.
* **`elven.runner` & `elven.all`:** Timed `Day` runner, `Input` (`Real`, `Sample`, `Inline`, and `(year, resourceName)` overloads), and single-import `elven.all` prelude.
