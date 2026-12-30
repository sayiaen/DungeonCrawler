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
  // We use val because these numbers never change during the game.

  // The room is a grid, like a chessboard: 13 columns and 9 rows
  val nCol: Int = 13
  val nRow: Int = 9

  // Each cell is a square of 50 x 50 pixels
  val cellSize: Int = 50

  // width  = 13 cells * 50 pixels = 650 pixels
  // height =  9 cells * 50 pixels = 450 pixels
  // If we change cellSize, the window changes too: nothing else to correct.
  val width: Int = nCol * cellSize
  val height: Int = nRow * cellSize

  // ---------- 2. Game objects ----------

  // "new" creates an object from a class. FunGraphics is a class, display is our window.
  // The order is important: first the width, then the height.
  val display: FunGraphics = new FunGraphics(width, height, "Dungeon: The Last Lantern")

  // The hero starts in row 4, column 3.
  // hero is a val: it is always the same hero. Only his row and col change.
  val hero: Hero = new Hero(4, 3)
  val enemy:Enemy = new Enemy(5,7)

  // ---------- 3. Drawing ----------

  /**
   * Draws the whole picture: first the room, then the hero on top of it.
   * This is only the recipe. It does nothing until we call draw().
   */
  def draw(): Unit = {

    // FunGraphics copies our picture to the screen all the time, even in the middle of draw().
    // Then some lines are missing. synchronized means: "wait until this block is finished".
    display.frontBuffer.synchronized {

      // Erase the old picture. Otherwise we would see all the old circles of the hero.
      display.clear()

      // The color works like a brush: it stays the same until we change it.
      // At the end of draw() the brush is red, so here we go back to black.
      display.setColor(Color.BLACK)

      // Two loops, one inside the other: for each x, we go through all the y.
      // "by cellSize" jumps from cell to cell: 0, 50, 100, 150...
      for (x <- 0 until width by cellSize) {
        for (y <- 0 until height by cellSize) {
          display.drawRect(x, y, cellSize, cellSize)
        }
      }

      // From cell to pixels. Example with column 3:
      //   there are 2 cells on its left  -> 3 - 1 = 2
      //   each cell has 50 pixels        -> 2 * 50 = 100
      // The circle (40) is smaller than the cell (50): 10 pixels are free,
      // so + 5 leaves 5 pixels on each side and the circle is in the middle.
      display.setColor(Color.BLUE)
      display.drawFilledCircle((hero.col - 1) * cellSize + 5, (hero.row - 1) * cellSize + 5, cellSize - 10)

      // The enemy is drawn like the hero, with his own row and col.
      // Example: column 7 -> (7 - 1) * 50 = 300, row 5 -> (5 - 1) * 50 = 200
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
  // The condition is always true, so the loop never stops.
  // Be careful: code written after this loop would never run.

  while (true) {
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

    // Show the hero in his new place
    draw()

    // Wait a little, so that the game has the same speed on every computer
    display.syncGameLogic(60)
  }
}