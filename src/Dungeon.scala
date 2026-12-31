import hevs.graphics.FunGraphics
import java.awt.Color
import java.awt.event.{KeyAdapter, KeyEvent}

/**
 * Dungeon: the starting point of the game.
 * "extends App" means: when we click on Run, the program starts here.
 * The file is read from top to bottom:
 *   1. settings   2. objects   3. drawing   4. keyboard   5. game loop
 */
object Dungeon extends App {

  // ---------- 1. Settings ----------

  // The room is a grid, like a chessboard: 13 columns and 9 rows
  val nCol: Int = 13
  val nRow: Int = 9

  // Each cell is a square of 100 x 100 pixels
  val cellSize: Int = 100

  // width  = 13 cells * 100 pixels = 1300 pixels
  // height =  9 cells * 100 pixels =  900 pixels
  // If we change cellSize, the window changes too: nothing else to correct.
  val width: Int = nCol * cellSize
  val height: Int = nRow * cellSize

  // The enemy waits 20 turns between two steps. A smaller number makes him faster.
  val enemyDelay: Int = 20

  // ---------- 2. Game objects ----------

  // "new" creates an object from a class. FunGraphics is a class, display is our window.
  val display: FunGraphics = new FunGraphics(width, height, "Dungeon: The Last Lantern")

  // The hero starts in row 4, column 3.
  // hero is a val: it is always the same hero. Only his row and col change.
  val hero: Hero = new Hero(4, 3)

  // The enemy starts in row 5, column 7. His light reaches 2 cells around him.
  val enemy: Enemy = new Enemy(5, 7, 2)

  // The exit: the green cell in the top right corner. The hero must reach it to finish the map.
  // It is only a place, it never moves: two numbers are enough, we do not need a class.
  val exitRow: Int = 1
  val exitCol: Int = 13

  // ---------- 3. Drawing ----------

  /**
   * Draws the whole picture: first the exit, then the room with the light, then the hero and the enemy.
   * This is only the recipe. It does nothing until we call draw().
   */
  def draw(): Unit = {

    // FunGraphics copies our picture to the screen all the time, even in the middle of draw().
    // Then some lines are missing. synchronized means: "wait until this block is finished".
    display.frontBuffer.synchronized {

      // Erase the old picture. Otherwise we would see all the old circles of the hero.
      display.clear()

      // The exit is drawn first: what comes later is painted on top of it.
      // Careful with the order: x comes from the column, y comes from the row.
      display.setColor(Color.GREEN)
      display.drawFillRect((exitCol - 1) * cellSize, (exitRow - 1) * cellSize, cellSize, cellSize)

      // We ask only once, before the loops: the answer is the same for all the cells
      val heroIsSeen: Boolean = enemy.sees(hero.row, hero.col)

      // Two loops, one inside the other: for each column, we go through all the rows.
      // We count cells (1, 2, 3...) and not pixels, because enemy.sees needs a row and a column.
      // "to" includes the last number: column 13 and row 9 are drawn too.
      for (col <- 1 to nCol) {
        for (row <- 1 to nRow) {

          // From cell to pixels: column 1 -> 0, column 2 -> 100, column 3 -> 200...
          val x: Int = (col - 1) * cellSize
          val y: Int = (row - 1) * cellSize

          // We ask the enemy: "is this cell in your light?" If yes, we paint it.
          // Orange is the alarm: the enemy sees the hero. Otherwise the light is yellow.
          if (enemy.sees(row, col)) {
            if (heroIsSeen) display.setColor(Color.ORANGE)
            else display.setColor(Color.YELLOW)
            display.drawFillRect(x, y, cellSize, cellSize)
          }

          // The color works like a brush: it stays the same until we change it.
          // So we go back to black for the lines.
          // The line comes after the light: otherwise the light would hide it.
          display.setColor(Color.BLACK)
          display.drawRect(x, y, cellSize, cellSize)
        }
      }

      // From cell to pixels. Example with column 3:
      //   there are 2 cells on its left  -> 3 - 1 = 2
      //   each cell has 100 pixels       -> 2 * 100 = 200
      // The circle (90) is smaller than the cell (100): 10 pixels are free,
      // so + 5 leaves 5 pixels on each side and the circle is in the middle.
      display.setColor(Color.BLUE)
      display.drawFilledCircle((hero.col - 1) * cellSize + 5, (hero.row - 1) * cellSize + 5, cellSize - 10)

      // The enemy is drawn like the hero, with his own row and col.
      // He is drawn after the hero: if they are in the same cell, we see the enemy on top.
      display.setColor(Color.RED)
      display.drawFilledCircle((enemy.col - 1) * cellSize + 5, (enemy.row - 1) * cellSize + 5, cellSize - 10)

    } // end of synchronized
  }

  // ---------- 4. Keyboard ----------
  // The keyboard and the game loop talk with a small "note": lastKey.
  //   - the keyboard WRITES the key on the note
  //   - the game loop READS the note, moves the hero, then ERASES it

  // The note. 0 means "no key". It is a var because it changes at each key press.
  var lastKey: Int = 0

  // setKeyManager: "window, when a key is pressed, tell this object".
  // KeyAdapter is a ready-made listener, but its methods are empty.
  // The { } after it lets us fill in the methods that we need.
  display.setKeyManager(new KeyAdapter {

    // override = use my method in place of the empty one.
    // We never call keyPressed ourselves: Java calls it when a key is pressed.
    // e is the message from Java. It knows which key was pressed.
    override def keyPressed(e: KeyEvent): Unit = {
      // Each key has a number: left = 37, up = 38, right = 39, down = 40
      lastKey = e.getKeyCode
    }
  })

  // ---------- 5. Game loop ----------
  // Like a film: 60 pictures per second. Each turn of the loop makes one picture.
  // The loop turns as long as the map is not finished.

  // How many turns the enemy must still wait before his next step.
  // It is created before the loop: inside, it would go back to 0 at each turn.
  var enemyWait: Int = 0

  // Has the hero reached the exit? At the beginning: no.
  var mapFinished: Boolean = false

  // ! means "not": the loop continues while the map is NOT finished
  while (!mapFinished) {

    // ----- The hero -----
    // && means "and": the key must be the right one AND there must be a cell left.
    // Example: in column 13, 13 < 13 is false, so the hero stays in the room.
    // VK_RIGHT is the name of the number 39. A name is easier to read.
    if (lastKey == KeyEvent.VK_RIGHT && hero.col < nCol) {
      hero.move(0, 1)
    }
    else if (lastKey == KeyEvent.VK_LEFT && hero.col > 1) {
      hero.move(0, -1)
    }
    // Row 1 is at the top: to go up, the row number becomes smaller
    else if (lastKey == KeyEvent.VK_UP && hero.row > 1) {
      hero.move(-1, 0)
    }
    else if (lastKey == KeyEvent.VK_DOWN && hero.row < nRow) {
      hero.move(1, 0)
    }

    // Erase the note. Otherwise one key press would move the hero 60 times per second.
    // It must be after the four tests: before them, they would read an empty note.
    lastKey = 0

    // ----- Has the hero reached the exit? -----
    // The same row AND the same column as the exit.
    if (hero.row == exitRow && hero.col == exitCol) {
      // Is the exit free? The enemy is in another cell if his row OR his column is different.
      // One difference is enough: (1, 5) and (1, 13) have the same row, but they are two cells.
      if (enemy.row != exitRow || enemy.col != exitCol) {
        println("Map finished!")
        // The loop reads this at the start of the next turn, and then it stops
        mapFinished = true
      }
      // If the enemy is on the exit, nothing happens here:
      // the test "Is the hero caught?" below starts the room again.
    }

    // ----- The enemy -----
    // else: he plays only if the hero has not reached the exit in this turn.
    // The loop turns 60 times per second: without a pause, the enemy would be too fast.
    else if (enemyWait > 0) {
      // He is still waiting: one turn less. 20, 19, 18... until 0
      enemyWait -= 1
    }
    else {
      // The pause is finished: the enemy takes one step. But where to?
      if (enemy.sees(hero.row, hero.col)) {
        // The hero is in the light: the target is the hero
        enemy.goTo(hero.row, hero.col)
      }
      else {
        // The hero is not in the light: the enemy continues his random walk.
        // He needs the size of the room, to know where the walls are.
        enemy.wander(nRow, nCol)
      }
      // Start a new pause. 60 turns / 20 = about 3 steps per second
      enemyWait = enemyDelay
    }

    // ----- Is the hero caught? -----
    // Caught = the same row AND the same column.
    // We check after both have moved: the enemy can walk onto the hero, or the hero onto the enemy.
    if (hero.row == enemy.row && hero.col == enemy.col) {
      // Show the catch for half a second. Otherwise the player would not understand what happened.
      draw()
      Thread.sleep(500)

      // The room starts again: everybody goes back to his first cell
      hero.reset()
      enemy.reset()

      // Forget the keys pressed during the pause, and give the hero a little time
      lastKey = 0
      enemyWait = enemyDelay
    }

    // ----- The picture -----
    // Show the hero and the enemy in their new places
    draw()

    // Wait a little, so that the game has the same speed on every computer
    display.syncGameLogic(60)
  }
}