package cl.uchile.dcc
package usable

import usable.potions.ManaPotion
import munit.FunSuite

class ManaPotionTest extends FunSuite {
  var potion: ManaPotion = null

  // beforeEach se ejecuta antes de cada test, dándote una poción de mana completamente nueva
  override def beforeEach(context: BeforeEach): Unit = {
    potion = new ManaPotion("Poción de Maná")
  }

  test("Una Poción de Maná debe inicializarse con el nombre correcto") {
    assertEquals(potion.name, "Poción de Maná")
  }
}