package cl.uchile.dcc
package entities

import actions.actionlist.{Attack, EquipWeapon}
import entities.characters.Knight
import entities.enemies.BasicEnemy
import exceptions.InvalidActionException
import usable.weapons.Sword
import munit.FunSuite

class AbsGameCharacterTest extends FunSuite {
  var knight: Knight = null
  var enemy: BasicEnemy = null
  var sword: Sword = null

  // beforeEach se ejecuta antes de cada test, dándote objetos completamente nuevos
  override def beforeEach(context: BeforeEach): Unit = {
    knight = new Knight("Arthur", 100, 50, 80)
    enemy = new BasicEnemy("Goblin", 100, 30, 10, 60)
    sword = new Sword("Excalibur", 25, 10, knight)
    knight.inventory += sword
    knight.equip(sword)
  }

  // Testeo de unequip: el arma vuelve al inventario y la barra de acción se actualiza
  test("Desequipar devuelve el arma al inventario, deja el slot vacío y actualiza la barra de acción") {
    assertEquals(knight.inventory.length, 0)
    assertEquals(knight.maxActionBar, 85)
    knight.unequip()
    assertEquals(knight.equippedWeapon, None)
    assertEquals(knight.inventory.length, 1)
    assert(knight.inventory.contains(sword))
    assertEquals(knight.maxActionBar, 80)
  }

  // Testeo de unequip sin arma equipada (no hace nada)
  test("Desequipar sin un arma equipada no cambia el estado del personaje") {
    knight.unequip()
    knight.unequip()
    assertEquals(knight.equippedWeapon, None)
    assertEquals(knight.inventory.length, 1)
  }

  // Testeo de que un personaje desequipado no puede atacar
  test("Un personaje que se desequipa no puede atacar") {
    knight.unequip()
    val error = intercept[InvalidActionException](knight.doAction(new Attack("Attack"), enemy))
    assertEquals(
      error.getMessage,
      "Arthur no puede realizar la acción 'Attack': no tiene un arma equipada"
    )
    assertEquals(enemy.hp, 100)
  }

  // Testeo de que el arma desequipada puede volver a equiparse
  test("Un arma desequipada puede volver a equiparse mediante la acción EquipWeapon") {
    knight.unequip()
    assert(knight.doAction(new EquipWeapon("Equip", sword), knight))
    assertEquals(knight.equippedWeapon, Some(sword))
    assertEquals(knight.inventory.length, 0)
  }
}