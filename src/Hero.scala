/**
 * Hero: the character moved by the player.
 *
 * A class is a mold (like a cake mold): it describes what a hero is.
 * The real hero is created in Dungeon.scala with: new Hero(4, 3)
 *
 * The two numbers between ( ) are given when the hero is created:
 *   new Hero(4, 3)  ->  row = 4 and col = 3   (first the row, then the column!)
 *
 * They are var, because they change when the hero walks.
 * They are cells of the room (row 4), not pixels. The drawing converts them to pixels.
 */
class Hero(var row: Int, var col: Int) {

  // The first cell of the hero. We need it to start the room again.
  // These lines run only once, when the hero is created.
  // Later row and col change, but startRow and startCol stay the same.
  val startRow: Int = row
  val startCol: Int = col

  /**
   * Moves the hero.
   * The method receives two numbers: how much the row changes,
   * and how much the column changes.
   *
   *   right: move(0, 1)     left: move(0, -1)
   *   down:  move(1, 0)     up:   move(-1, 0)
   *
   * It does not look at the walls, because the hero does not know the size
   * of the room. The game loop checks the walls before it calls move.
   */
  def move(rowStep: Int, colStep: Int): Unit = {
    // += means "add to the old value". Example: row = 4 and rowStep = -1
    //   row += rowStep   is the same as   row = row + rowStep   -> 4 + (-1) = 3
    row += rowStep
    col += colStep
  }

  /**
   * Puts the hero back in his first cell, when the room starts again.
   * Here we use = and not +=, because we replace the old value.
   */
  def reset(): Unit = {
    row = startRow
    col = startCol
  }
}