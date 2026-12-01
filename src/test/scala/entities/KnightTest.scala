package cl.uchile.dcc
package entities

import entities.characters.Knight
import munit.FunSuite

class KnightTest extends FunSuite {

  var knight: Knight = null

  // beforeEach se ejecuta antes de cada test, dándote un Caballero completamente nuevo
  override def beforeEach(context: BeforeEach): Unit = {
    knight = new Knight("Arthur", 100, 50, 80)
  }

  test("Un Caballero debe inicializarse con los atributos correctos") {
    assertEquals(knight.name, "Arthur")
    assertEquals(knight.hp, 100)
    assertEquals(knight.defense, 50)
    assertEquals(knight.weight, 80)
    assertEquals(knight.equippedWeapon, None)
    assertEquals(knight.inventory.length, 0)
  }
}