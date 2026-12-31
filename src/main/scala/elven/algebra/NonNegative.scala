package elven.algebra

/** A numeric value guaranteed to be `>= 0` with zero boxing overhead.
  *
  *   - Literals (`NonNegative(5)`, `NonNegative(0L)`) are checked at compile time; negative
  *     literals fail to compile.
  *   - Runtime values are checked once at construction via [[NonNegative.from]] (`Option`) or
  *     [[NonNegative.unsafe]] (throws `IllegalArgumentException`).
  */
opaque type NonNegative[T] = T

/** Constructors, `Ordering`, and non-negativity-preserving arithmetic for [[NonNegative]].
  *
  * {{{
  * val step = NonNegative(10)          // checked at compile time
  * val parsed = NonNegative.from(x)    // Some(...) if x >= 0, else None
  * val total = (step + NonNegative(5)).value // 15
  * }}}
  */
object NonNegative:
  /** `0` lifted into `NonNegative[T]`. */
  def zero[T](using num: Numeric[T]): NonNegative[T] = num.zero

  /** Compile-time checked non-negative `Int` literal. Fails to compile if `n < 0` or `n` is not a
    * constant expression.
    */
  inline def apply(inline n: Int): NonNegative[Int] =
    inline if n >= 0 then n
    else
      compiletime.error(
        "must be non-negative; use NonNegative.unsafe for runtime values"
      )

  /** Compile-time checked non-negative `Long` literal. Fails to compile if `n < 0` or `n` is not a
    * constant expression.
    */
  inline def apply(inline n: Long): NonNegative[Long] =
    inline if n >= 0 then n
    else
      compiletime.error(
        "must be non-negative; use NonNegative.unsafe for runtime values"
      )

  /** Compile-time checked non-negative `Double` literal. Fails to compile if `n < 0` or `n` is not
    * a constant expression.
    */
  inline def apply(inline n: Double): NonNegative[Double] =
    inline if n >= 0 then n
    else
      compiletime.error(
        "must be non-negative; use NonNegative.unsafe for runtime values"
      )

  /** Wraps a runtime value `n`, throwing `IllegalArgumentException` if `n < 0`.
    */
  def unsafe[T](n: T)(using num: Numeric[T]): NonNegative[T] =
    require(num.gteq(n, num.zero), s"must be non-negative: $n")
    n

  /** Wraps a runtime value `n` as `Some(n)` when `n >= 0`, or `None` when negative.
    */
  def from[T](n: T)(using num: Numeric[T]): Option[NonNegative[T]] =
    Option.when(num.gteq(n, num.zero))(n)

  given [T](using num: Numeric[T]): Ordering[NonNegative[T]] = num

  /** Unwraps the underlying numeric value in O(1) without allocation. */
  extension [T](a: NonNegative[T]) def value: T = a

  extension [T](a: NonNegative[T])(using num: Numeric[T])
    /** Sum of two non-negative values, preserving `NonNegative[T]`. */
    def +(b: NonNegative[T]): NonNegative[T] = num.plus(a, b)
    def <(b: NonNegative[T]): Boolean = num.lt(a, b)
    def <=(b: NonNegative[T]): Boolean = num.lteq(a, b)
end NonNegative
