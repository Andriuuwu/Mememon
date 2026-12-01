package cl.uchile.dcc
package actions

import actions.actionlist.Purify
import munit.FunSuite

class PurifyTest extends FunSuite {
  var purify: Purify = null

  // beforeEach se ejecuta antes de cada test, dándote una purificación completamente nueva
  override def beforeEach(context: BeforeEach): Unit = {
    purify = new Purify("Purificación")
  }

  test("Una Purificación debe inicializarse con el nombre correcto") {
    assertEquals(purify.name, "Purificación")
  }
}