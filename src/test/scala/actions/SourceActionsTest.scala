package cl.uchile.dcc
package actions

import entities.characters.{Archer, BlackMage, Knight, Thief, WhiteMage}
import entities.enemies.BasicEnemy
import usable.potions.HealingPotion
import usable.weapons.Sword
import munit.FunSuite

class SourceActionsTest extends FunSuite {

  // Función auxiliar que entrega los nombres de las acciones de un Source
  def actionNames(source: Source): List[String] = source.actions.map(_.name)

  // Testeo del metodo "actions" de los personajes no mágicos sin items
  test("Un Knight, Archer y Thief sin items solo tienen Attack y Move") {
    assertEquals(actionNames(new Knight("K", 100, 50, 80)), List("Attack", "Move"))
    assertEquals(actionNames(new Archer("A", 100, 50, 80)), List("Attack", "Move"))
    assertEquals(actionNames(new Thief("T", 100, 50, 80)), List("Attack", "Move"))
  }

  // Testeo del metodo "actions" del Mago Negro
  test("Un BlackMage tiene Attack, Move, Thunder y Meteor") {
    assertEquals(actionNames(new BlackMage("B", 100, 50, 80, 100)), List("Attack", "Move", "Thunder", "Meteor"))
  }

  // Testeo del metodo "actions" del Mago Blanco
  test("Un WhiteMage tiene Attack, Move, Heal y Purify") {
    assertEquals(actionNames(new WhiteMage("W", 100, 50, 80, 100)), List("Attack", "Move", "Heal", "Purify"))
  }

  // Testeo del metodo "actions" del Enemigo Básico
  test("Un BasicEnemy solo tiene Attack y Move") {
    assertEquals(actionNames(new BasicEnemy("E", 100, 30, 10, 60)), List("Attack", "Move"))
  }

  // Testeo de "actions" con items en el inventario (cada item agrega su acción)
  test("Los items del inventario agregan acciones de equipar y consumir") {
    val knight = new Knight("K", 100, 50, 80)
    knight.inventory += new Sword("Excalibur", 25, 10, null)
    knight.inventory += new HealingPotion("Pocion")
    assertEquals(actionNames(knight), List("Attack", "Move", "Equip Excalibur", "Consume Pocion"))
  }

  // Testeo del metodo "findAction" (acción existente)
  test("findAction encuentra una acción existente por su id") {
    val knight = new Knight("K", 100, 50, 80)
    assertEquals(knight.findAction("Attack").map(_.name), Some("Attack"))
  }

  // Testeo del metodo "findAction" (acción inexistente)
  test("findAction retorna None si la acción no existe") {
    assertEquals(new BasicEnemy("E", 100, 30, 10, 60).findAction("Thunder"), None)
    assertEquals(new Knight("K", 100, 50, 80).findAction("Heal"), None)
    assertEquals(new Knight("K", 100, 50, 80).findAction(""), None)
  }
}
