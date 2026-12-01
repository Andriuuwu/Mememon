package cl.uchile.dcc
package usable

import usable.weapons.Sword
import munit.FunSuite

class SwordTest extends FunSuite {
  var sword: Sword = null

  // beforeEach se ejecuta antes de cada test, dándote una espada completamente nueva
  override def beforeEach(context: BeforeEach): Unit = {
    sword = new Sword("Excalibur", 25, 10, null)
  }

  test("Una Espada debe inicializarse con los atributos correctos") {
    assertEquals(sword.name, "Excalibur")
    assertEquals(sword.attackPoints, 25)
    assertEquals(sword.weight, 10)
    assertEquals(sword.owner, null)
  }
}