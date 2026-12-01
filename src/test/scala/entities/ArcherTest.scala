package cl.uchile.dcc
package entities

import entities.characters.Archer
import munit.FunSuite

class ArcherTest extends FunSuite {
  var archer: Archer = null

  // beforeEach se ejecuta antes de cada test, dándote un Arquero completamente nuevo
  override def beforeEach(context: BeforeEach): Unit = {
    archer = new Archer("Robin", 80, 30, 40)
  }

  test("Un Arquero debe inicializarse con los atributos correctos") {
    assertEquals(archer.name, "Robin")
    assertEquals(archer.hp, 80)
    assertEquals(archer.defense, 30)
    assertEquals(archer.weight, 40)
    assertEquals(archer.equippedWeapon, None)
    assertEquals(archer.inventory.length, 0)
  }
}