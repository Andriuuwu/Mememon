package cl.uchile.dcc
package entities

import entities.characters.BlackMage
import munit.FunSuite

class BlackMageTest extends FunSuite {
  var blackMage: BlackMage = null

  // beforeEach se ejecuta antes de cada test, dándote un Mago Negro completamente nuevo
  override def beforeEach(context: BeforeEach): Unit = {
    blackMage = new BlackMage("Vivi", 60, 20, 30, 150)
  }

  test("Un Mago Negro debe inicializarse con los atributos correctos, incluyendo maná") {
    assertEquals(blackMage.name, "Vivi")
    assertEquals(blackMage.hp, 60)
    assertEquals(blackMage.defense, 20)
    assertEquals(blackMage.weight, 30)
    assertEquals(blackMage.mana, 150)
    assertEquals(blackMage.equippedWeapon, None)
    assertEquals(blackMage.inventory.length, 0)
  }
}