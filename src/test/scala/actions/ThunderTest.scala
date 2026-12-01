package cl.uchile.dcc
package actions

import actions.actionlist.Thunder
import munit.FunSuite

class ThunderTest extends FunSuite {
  var thunder: Thunder = null

  // beforeEach se ejecuta antes de cada test, dándote un trueno completamente nuevo
  override def beforeEach(context: BeforeEach): Unit = {
    thunder = new Thunder("Trueno")
  }

  test("Un Trueno debe inicializarse con el nombre correcto") {
    assertEquals(thunder.name, "Trueno")
  }
}