package cl.uchile.dcc
package actions

import actions.actionlist.Heal
import munit.FunSuite

class HealTest extends FunSuite {
  var heal: Heal = null

  // beforeEach se ejecuta antes de cada test, dándote una curación completamente nueva
  override def beforeEach(context: BeforeEach): Unit = {
    heal = new Heal("Curación")
  }

  test("Una Curación debe inicializarse con el nombre correcto") {
    assertEquals(heal.name, "Curación")
  }
}