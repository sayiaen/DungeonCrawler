/**
 * Enemy: a guard of the dungeon. He sees the hero in his light and walks towards him.
 *
 * row and col are var: they change when he walks.
 * radius is a val: his light always has the same size (2 = two cells around him).
 */
class Enemy(var row: Int, var col: Int, val radius: Int) {

  // The post: the cell where the enemy starts, and where he comes back.
  // These lines run only once, when the enemy is created: they keep the first row and col.
  // Later row and col change, but homeRow and homeCol stay the same.
  val homeRow: Int = row
  val homeCol: Int = col

  /**
   * Is the cell (r, c) in the light? The answer is true or false.
   * We use Pythagoras: a * a + b * b = distance * distance.
   * We do not need the square root, because we compare with radius * radius.
   */
  def sees(r: Int, c: Int): Boolean = {
    val squaredDistance: Int = (row - r) * (row - r) + (col - c) * (col - c)
    if (squaredDistance <= radius * radius) true
    else false
  }

  /** Changes the position, like the move method of Hero. */
  def move(rowStep: Int, colStep: Int): Unit = {
    row += rowStep
    col += colStep
  }

  /**
   * Takes ONE step towards a target cell.
   * The target can be the hero (to chase him) or the post (to go home):
   * the same method does both jobs.
   */
  def goTo(targetRow: Int, targetCol: Int): Unit = {
    // First the row: go down if the target is lower, go up if it is higher
    if (targetRow != row) {
      if (targetRow > row) move(1, 0)
      else if (targetRow < row) move(-1, 0)
    }
    // Same row: now the column. If the column is also the same, he has arrived: no step.
    else {
      if (targetCol > col) move(0, 1)
      else if (targetCol < col) move(0, -1)
    }
  }

  /** Puts the enemy back at his post, when the room starts again. */
  def reset(): Unit = {
    row = homeRow
    col = homeCol
  }
}