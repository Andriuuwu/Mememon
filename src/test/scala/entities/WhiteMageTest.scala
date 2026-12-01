package cl.uchile.dcc
package entities

import entities.characters.WhiteMage
import munit.FunSuite

class WhiteMageTest extends FunSuite {
  var whiteMage: WhiteMage = null

  // beforeEach se ejecuta antes de cada test, dándote un Mago Blanco completamente nuevo
  override def beforeEach(context: BeforeEach): Unit = {
    whiteMage = new WhiteMage("Garnet", 70, 25, 35, 200)
  }

  test("Un Mago Blanco debe inicializarse con los atributos correctos, incluyendo maná") {
    assertEquals(whiteMage.name, "Garnet")
    assertEquals(whiteMage.hp, 70)
    assertEquals(whiteMage.defense, 25)
    assertEquals(whiteMage.weight, 35)
    assertEquals(whiteMage.mana, 200)
    assertEquals(whiteMage.equippedWeapon, None)
    assertEquals(whiteMage.inventory.length, 0)
  }
}