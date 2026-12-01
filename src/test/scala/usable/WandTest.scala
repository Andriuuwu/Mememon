package cl.uchile.dcc
package usable

import usable.weapons.Wand
import munit.FunSuite

class WandTest extends FunSuite {
  var wand: Wand = null

  // beforeEach se ejecuta antes de cada test, dándote una varita completamente nueva
  override def beforeEach(context: BeforeEach): Unit = {
    wand = new Wand("Varita de Fuego", 12, 2, null, 30)
  }

  test("Una Varita debe inicializarse con los atributos correctos, incluyendo ataque mágico") {
    assertEquals(wand.name, "Varita de Fuego")
    assertEquals(wand.attackPoints, 12)
    assertEquals(wand.weight, 2)
    assertEquals(wand.owner, null)
    assertEquals(wand.magicAttackPoints, 30)
  }
}