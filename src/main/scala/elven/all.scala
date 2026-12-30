package elven

/** Single-import prelude re-exporting all `elven` domain types, companions, and
  * syntax extensions (`import elven.all.*`).
  *
  * For selective imports in larger codebases, import individual subpackages
  * directly (`elven.algebra`, `elven.data`, `elven.graph`, `elven.space`,
  * `elven.parse`, `elven.runner`).
  */
object all:
  export elven.algebra.{LinearSystem, Monoid, NonNegative, Rational, Semigroup}
  export elven.algebra.Monoid.{|+|, combineAll, combineAllOption, foldMap}
  export elven.algebra.NonNegative.{+, <, <=, value}
  export elven.data.DisjointSet
  export elven.graph.{Adjacency, Edge, Graph, Iterate, Neighbour, Search}
  export elven.space.{
    Cardinal,
    Compass,
    Direction,
    Direction8,
    Grid,
    GridLike,
    Point,
    Position,
    Vec2
  }
  export elven.space.Vec2.toVec2
  export elven.parse.Parser
  export elven.runner.{Day, Input}
