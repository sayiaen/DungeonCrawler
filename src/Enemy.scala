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

  // The memory of the walk. They are outside the method, because wander is called
  // once per step: inside, they would be forgotten between two steps.
  var direction: Int = 0   // 0 = up, 1 = down, 2 = left, 3 = right
  var stepsLeft: Int = 0   // 0 means: the walk is finished, throw the dice again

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

  /**
   * Takes ONE random step, like throwing a die with 4 faces.
   * nRow and nCol are the size of the room: the enemy needs them to know where the walls are.
   */
  /** How many cells are free between the enemy and the wall, in his direction? */
  def freeCells(nRow: Int, nCol: Int): Int = {
    direction match {
      case 0 => row - 1       // up: in row 4, there are 3 cells above
      case 1 => nRow - row    // down
      case 2 => col - 1       // left
      case 3 => nCol - col    // right
    }
  }

  /** Takes ONE step of a random walk. When the walk is finished, he chooses a new one. */
  def wander(nRow: Int, nCol: Int): Unit = {

    // No steps left, or a wall in front of him (possible after a chase): new walk
    if (stepsLeft == 0 || freeCells(nRow, nCol) == 0) {
      // First die: the direction
      direction = (math.random() * 4).toInt
      // Second die: the number of steps, from 1 to the number of free cells.
      // Example with 5 free cells: * 5 gives 0 to 4, and + 1 gives 1 to 5
      stepsLeft = (math.random() * freeCells(nRow, nCol)).toInt + 1
    }

    // Walk one cell. If the new direction is blocked, he waits and throws again next time.
    if (freeCells(nRow, nCol) > 0) {
      direction match {
        case 0 => move(-1, 0)
        case 1 => move(1, 0)
        case 2 => move(0, -1)
        case 3 => move(0, 1)
      }
    }

    // One step less to do
    stepsLeft -= 1
  }

  /** Puts the enemy back at his post, when the room starts again. */
  def reset(): Unit = {
    row = homeRow
    col = homeCol
  }
}