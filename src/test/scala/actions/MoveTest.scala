package cl.uchile.dcc
package actions

import actions.actionlist.Move
import munit.FunSuite

class MoveTest extends FunSuite {
  var move: Move = null

  // beforeEach se ejecuta antes de cada test, dándote un movimiento completamente nuevo
  override def beforeEach(context: BeforeEach): Unit = {
    move = new Move("Movimiento")
  }

  test("Un Movimiento debe inicializarse con el nombre correcto") {
    assertEquals(move.name, "Movimiento")
  }
}