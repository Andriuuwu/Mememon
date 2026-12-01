package cl.uchile.dcc
package usable

import usable.potions.HealingPotion
import munit.FunSuite

class HealingPotionTest extends FunSuite {
  var potion: HealingPotion = null

  // beforeEach se ejecuta antes de cada test, dándote una poción de curación completamente nueva
  override def beforeEach(context: BeforeEach): Unit = {
    potion = new HealingPotion("Poción de Curación")
  }

  test("Una Poción de Curación debe inicializarse con el nombre correcto") {
    assertEquals(potion.name, "Poción de Curación")
  }
}