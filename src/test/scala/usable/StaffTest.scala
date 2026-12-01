package cl.uchile.dcc
package usable

import usable.weapons.Staff
import munit.FunSuite

class StaffTest extends FunSuite {
  var staff: Staff = null

  // beforeEach se ejecuta antes de cada test, dándote un bastón completamente nuevo
  override def beforeEach(context: BeforeEach): Unit = {
    staff = new Staff("Bastón Ancestral", 10, 8, null, 40)
  }

  test("Un Bastón debe inicializarse con los atributos correctos, incluyendo ataque mágico") {
    assertEquals(staff.name, "Bastón Ancestral")
    assertEquals(staff.attackPoints, 10)
    assertEquals(staff.weight, 8)
    assertEquals(staff.owner, null)
    assertEquals(staff.magicAttackPoints, 40)
  }
}