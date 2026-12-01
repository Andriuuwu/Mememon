package cl.uchile.dcc
package actions

import actions.actionlist.EquipWeapon
import usable.weapons.Sword
import munit.FunSuite

class EquipWeaponTest extends FunSuite {
  var sword: Sword = null
  var equipWeapon: EquipWeapon = null

  // beforeEach se ejecuta antes de cada test, dándote una acción de equipar arma completamente nueva
  override def beforeEach(context: BeforeEach): Unit = {
    sword = new Sword("Excalibur", 25, 10, null)
    equipWeapon = new EquipWeapon("Equipar Arma", sword)
  }

  test("Un Equipar Arma debe inicializarse con el nombre correcto y el arma a equipar") {
    assertEquals(equipWeapon.name, "Equipar Arma")
    assertEquals(equipWeapon.weapon, sword)
  }
}
