package cl.uchile.dcc
package entities

import entities.characters.Thief
import munit.FunSuite

class ThiefTest extends FunSuite {
  var thief: Thief = null

  // beforeEach se ejecuta antes de cada test, dándote un Ladrón completamente nuevo
  override def beforeEach(context: BeforeEach): Unit = {
    thief = new Thief("Zidane", 90, 40, 50)
  }

  test("Un Ladrón debe inicializarse con los atributos correctos") {
    assertEquals(thief.name, "Zidane")
    assertEquals(thief.hp, 90)
    assertEquals(thief.defense, 40)
    assertEquals(thief.weight, 50)
    assertEquals(thief.equippedWeapon, None)
    assertEquals(thief.inventory.length, 0)
  }
}