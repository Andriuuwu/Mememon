package cl.uchile.dcc
package usable

import usable.potions.MagicStrengthPotion
import munit.FunSuite

class MagicStrengthPotionTest extends FunSuite {
  var potion: MagicStrengthPotion = null

  // beforeEach se ejecuta antes de cada test, dándote una poción de fuerza magica completamente nueva
  override def beforeEach(context: BeforeEach): Unit = {
    potion = new MagicStrengthPotion("Poción de Fuerza Mágica")
  }

  test("Una Poción de Fuerza Mágica debe inicializarse con el nombre correcto") {
    assertEquals(potion.name, "Poción de Fuerza Mágica")
  }
}