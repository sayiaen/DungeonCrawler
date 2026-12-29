/**
 * Hero: the character moved by the player.
 *
 * A class is a mold (like a cake mold): it describes what a hero is.
 * The real hero is created in Dungeon.scala with: new Hero(4, 3)
 * There is no "extends App" here, because the program does not start in this file.
 *
 * The two numbers between ( ) are given when the hero is created:
 *   new Hero(4, 3)  ->  row = 4 and col = 3   (first the row, then the column!)
 *
 * They are var, because they change when the hero walks.
 * They are cells of the room (row 4), not pixels. The drawing converts them to pixels.
 */
class Hero(var row: Int, var col: Int) {

  /**
   * Moves the hero.
   * The method receives two numbers: how much the row changes,
   * and how much the column changes.
   *
   *   right: move(0, 1)     left: move(0, -1)
   *   down:  move(1, 0)     up:   move(-1, 0)
   *
   * Thanks to these two numbers, one method is enough for the four directions.
   * Unit means: the method gives no answer back, it only changes the hero.
   *
   * It does not look at the walls, because the hero does not know the size
   * of the room. The game loop checks the walls before it calls move.
   */
  def move(rowStep: Int, colStep: Int): Unit = {
    // += means "add to the old value". Example: row = 4 and rowStep = -1
    //   row += rowStep   is the same as   row = row + rowStep   -> 4 + (-1) = 3
    // If the step is 0, the number does not change.
    row += rowStep
    col += colStep
  }
}