package cl.uchile.dcc
package actions

import actions.actionlist.{Attack, Heal, Meteor, Move, Purify, Thunder}
import entities.characters.{Archer, BlackMage, Knight, Thief, WhiteMage}
import entities.enemies.BasicEnemy
import gamemap.BasicPanel
import usable.Weapon
import usable.potions.{HealingPotion, MagicStrengthPotion, ManaPotion, StrengthPotion}
import usable.weapons.{Bow, Dagger, Staff, Sword, Wand}
import munit.FunSuite
import exceptions.InvalidActionException

class ActionSystemTest extends FunSuite {

  // Las siguientes funciones cumplen el rol de beforeEach: cada test llama a las que necesita y recibe un objeto completamente nuevo
  def newKnight(): Knight = new Knight("Arthur", 100, 50, 80)
  def newEnemy(): BasicEnemy = new BasicEnemy("Goblin", 100, 30, 10, 60)
  def newBlackMage(): BlackMage = new BlackMage("Vivi", 100, 10, 40, 200)
  def newWhiteMage(): WhiteMage = new WhiteMage("Garnet", 100, 10, 40, 200)

  // Función auxiliar que agrega un arma al inventario del personaje y la equipa mediante la acción EquipWeapon
  def equipped(character: entities.GameCharacter, weapon: Weapon): Unit = {
    character.inventory += weapon
    assert(character.doAction(weapon.asAction, character))
  }

  // Testeo de Attack (la defensa mayor al poder deja el daño en 0)
  test("Si la defensa supera al ataque el objetivo no pierde vida") {
    val knight = newKnight()
    val enemy = newEnemy()
    assert(enemy.doAction(new Attack("Attack"), knight))
    assertEquals(knight.hp, 100)
  }

  // Testeo de Attack (el daño es poder menos defensa)
  test("Un ataque con mayor poder que la defensa reduce la vida del objetivo") {
    val knight = new Knight("Arthur", 100, 10, 80)
    val enemy = newEnemy()
    assert(enemy.doAction(new Attack("Attack"), knight))
    assertEquals(knight.hp, 80)
  }

  // Testeo de Attack con arma (usa los puntos de ataque del arma)
  test("Un personaje con arma equipada ataca con los puntos de ataque del arma") {
    val knight = newKnight()
    val enemy = newEnemy()
    equipped(knight, new Sword("Excalibur", 25, 10, null))
    assert(knight.doAction(new Attack("Attack"), enemy))
    assertEquals(enemy.hp, 100 - (25 - 10))
  }

  // Testeo de Attack sin arma equipada (lanza excepción con el motivo)
  test("Un personaje sin arma que intenta atacar lanza una excepción con el motivo") {
    val knight = newKnight()
    val enemy = newEnemy()
    val e = intercept[InvalidActionException](knight.doAction(new Attack("Attack"), enemy))
    assertEquals(
      e.getMessage,
      "Arthur no puede realizar la acción 'Attack': no tiene un arma equipada"
    )
    assertEquals(enemy.hp, 100)
    intercept[InvalidActionException](newBlackMage().doAction(new Attack("Attack"), enemy))
  }

  // Testeo de Attack sobre un panel
  test("No se puede atacar a un panel") {
    assertEquals(newEnemy().doAction(new Attack("Attack"), new BasicPanel(1, 1)), false)
  }

  // Testeo de la restricción: una unidad derrotada no puede recibir un ataque
  test("Una unidad derrotada que recibe un ataque lanza una excepción con el motivo") {
    val enemy = newEnemy()
    val knight = newKnight()
    knight.takeDamage(1000)
    val e = intercept[InvalidActionException](enemy.doAction(new Attack("Attack"), knight))
    assertEquals(
      e.getMessage,
      "Arthur no puede recibir la acción 'Attack': está derrotada (sus puntos de vida son 0)"
    )
  }

  // Testeo de doAction con un atacante derrotado (lanza excepción con el motivo)
  test("Una unidad derrotada que intenta ejecutar una acción lanza una excepción") {
    val knight = newKnight()
    val enemy = newEnemy()
    enemy.takeDamage(1000)
    val e = intercept[InvalidActionException](enemy.doAction(new Attack("Attack"), knight))
    assertEquals(
      e.getMessage,
      "Goblin no puede realizar la acción 'Attack': sus puntos de vida son 0 y deben ser positivos"
    )
    assertEquals(knight.hp, 100)
    intercept[InvalidActionException](enemy.doAction(new Move("Move"), new BasicPanel(1, 1)))
  }

  // Testeo de las acciones que un enemigo no sabe ejecutar
  test("Un enemigo no puede equipar, consumir ni lanzar hechizos") {
    val enemy = newEnemy()
    val mage = newWhiteMage()
    assertEquals(enemy.doAction(new Thunder("Thunder"), mage), false)
    assertEquals(enemy.doAction(new Meteor("Meteor"), new BasicPanel(1, 1)), false)
    assertEquals(enemy.doAction(new Heal("Heal"), mage), false)
    assertEquals(enemy.doAction(new Purify("Purify"), enemy), false)
  }

  // Testeo de hechizos ejecutados por un personaje no mágico
  test("Un personaje no mágico no puede lanzar hechizos") {
    val knight = newKnight()
    val enemy = newEnemy()
    assertEquals(knight.doAction(new Thunder("Thunder"), enemy), false)
    assertEquals(enemy.hp, 100)
  }

  // Testeo de Move (panel adyacente, se actualizan ambos paneles)
  test("Moverse a un panel adyacente funciona y actualiza ambos paneles") {
    val knight = newKnight()
    val origin = new BasicPanel(1, 1)
    val destination = new BasicPanel(1, 2)
    origin.addNeighbor(destination)
    origin.addEntity(knight)
    assert(knight.doAction(new Move("Move"), destination))
    assertEquals(knight.currentPanel, Some(destination))
    assertEquals(origin.entityList.length, 0)
    assertEquals(destination.entityList.length, 1)
  }

  // Testeo de Move (panel contiguo en coordenadas pero no registrado como vecino)
  test("Moverse a un panel contiguo que no es vecino registrado lanza una excepción") {
    val knight = newKnight()
    val origin = new BasicPanel(1, 1)
    val destination = new BasicPanel(1, 2)
    origin.addEntity(knight)
    val e = intercept[InvalidActionException](knight.doAction(new Move("Move"), destination))
    assertEquals(
      e.getMessage,
      "Arthur no puede moverse al panel (1, 2): no es aledaño a su panel actual (1, 1)"
    )
    assertEquals(knight.currentPanel, Some(origin))
  }

  // Testeo de Move (casos que siguen devolviendo false: sin panel actual o destino que no es un panel)
  test("Moverse sin panel actual o hacia una unidad devuelve false") {
    val knight = newKnight()
    val origin = new BasicPanel(1, 1)
    assertEquals(knight.doAction(new Move("Move"), origin), false)
    origin.addEntity(knight)
    assertEquals(knight.doAction(new Move("Move"), newEnemy()), false)
  }

  // Testeo de Move (panel lejano: lanza excepción con el motivo)
  test("Moverse a un panel no aledaño lanza una excepción con el motivo") {
    val knight = newKnight()
    val origin = new BasicPanel(1, 1)
    origin.addEntity(knight)
    val e = intercept[InvalidActionException](knight.doAction(new Move("Move"), new BasicPanel(3, 3)))
    assertEquals(
      e.getMessage,
      "Arthur no puede moverse al panel (3, 3): no es aledaño a su panel actual (1, 1)"
    )
    assertEquals(knight.currentPanel, Some(origin))
  }

  // Testeo de Move (diagonal y mismo panel tampoco son aledaños)
  test("Moverse en diagonal o al mismo panel lanza una excepción") {
    val knight = newKnight()
    val origin = new BasicPanel(1, 1)
    origin.addEntity(knight)
    intercept[InvalidActionException](knight.doAction(new Move("Move"), new BasicPanel(2, 2)))
    intercept[InvalidActionException](knight.doAction(new Move("Move"), origin))
    assertEquals(knight.currentPanel, Some(origin))
  }

  // Testeo de EquipWeapon (el arma sale del inventario y queda equipada)
  test("Equipar un arma del inventario la deja equipada y la saca del inventario") {
    val knight = newKnight()
    val sword = new Sword("Excalibur", 25, 10, null)
    equipped(knight, sword)
    assertEquals(knight.equippedWeapon, Some(sword))
    assertEquals(knight.inventory.length, 0)
  }

  // Testeo de EquipWeapon con un arma ya equipada (la anterior vuelve al inventario)
  test("Equipar una segunda arma devuelve la primera al inventario") {
    val knight = newKnight()
    val sword = new Sword("Excalibur", 25, 10, null)
    val dagger = new Dagger("Daga", 10, 5, null)
    equipped(knight, sword)
    equipped(knight, dagger)
    assertEquals(knight.equippedWeapon, Some(dagger))
    assertEquals(knight.inventory.length, 1)
    assert(knight.inventory.contains(sword))
  }

  // Testeo de EquipWeapon (arma fuera del inventario o no permitida)
  test("No se puede equipar un arma que no está en el inventario ni una no permitida") {
    val knight = newKnight()
    val sword = new Sword("Excalibur", 25, 10, null)
    assertEquals(knight.doAction(sword.asAction, knight), false)
    val wand = new Wand("Varita", 5, 2, null, 30)
    knight.inventory += wand
    val e = intercept[InvalidActionException](knight.doAction(wand.asAction, knight))
    assertEquals(
      e.getMessage,
      "Arthur (Knight) no puede equipar 'Varita' (Wand): ese tipo de arma no está permitido para su clase"
    )
    assertEquals(knight.equippedWeapon, None)
    assertEquals(knight.inventory.length, 1)
  }

  // Testeo de la restricción de armas en los magos
  test("Los magos no pueden equipar armas fuera de su tabla") {
    val black = newBlackMage()
    val sword = new Sword("Excalibur", 25, 10, null)
    black.inventory += sword
    intercept[InvalidActionException](black.doAction(sword.asAction, black))
    val white = newWhiteMage()
    val dagger = new Dagger("Daga", 10, 5, null)
    white.inventory += dagger
    intercept[InvalidActionException](white.doAction(dagger.asAction, white))
    assertEquals(black.equippedWeapon, None)
    assertEquals(white.equippedWeapon, None)
  }

  // Testeo de EquipWeapon sobre objetivos inválidos (enemigo y panel)
  test("No se puede equipar un arma sobre un enemigo ni sobre un panel") {
    val knight = newKnight()
    val sword = new Sword("Excalibur", 25, 10, null)
    knight.inventory += sword
    assertEquals(knight.doAction(sword.asAction, newEnemy()), false)
    assertEquals(knight.doAction(sword.asAction, new BasicPanel(1, 1)), false)
  }

  // Testeo de EquipWeapon, ConsumePotion y Heal sobre una unidad derrotada
  test("Una unidad derrotada no puede ser objetivo de equipar, consumir ni curar") {
    val knight = newKnight()
    val sword = new Sword("Excalibur", 25, 10, null)
    knight.inventory += sword
    val potion = new HealingPotion("Pocion")
    knight.inventory += potion
    knight.takeDamage(1000)
    intercept[InvalidActionException](sword.asAction.executeFrom(knight, knight))
    intercept[InvalidActionException](potion.asAction.executeFrom(knight, knight))
    val mage = newWhiteMage()
    equipped(mage, new Wand("Varita", 5, 5, null, 40))
    intercept[InvalidActionException](mage.doAction(new Heal("Heal"), knight))
    assertEquals(mage.mana, 200)
  }

  // Testeo de la tabla de armas equipables de cada clase (isEquippableBy)
  test("Las armas respetan la tabla de armas equipables de cada clase") {
    val weapons: List[Weapon] = List(
      new Sword("s", 1, 1, null),
      new Dagger("d", 1, 1, null),
      new Bow("b", 1, 1, null),
      new Wand("w", 1, 1, null, 1),
      new Staff("t", 1, 1, null, 1)
    )
    def row(character: entities.GameCharacter): List[Boolean] = weapons.map(_.isEquippableBy(character))
    assertEquals(row(newKnight()), List(true, true, true, false, false))
    assertEquals(row(new Archer("A", 1, 1, 1)), List(true, false, true, true, false))
    assertEquals(row(new Thief("T", 1, 1, 1)), List(true, true, false, false, false))
    assertEquals(row(newBlackMage()), List(false, true, false, true, true))
    assertEquals(row(newWhiteMage()), List(false, false, true, true, true))
  }

  // Testeo de HealingPotion (cura el 20% de la vida máxima y se consume)
  test("Una poción de curación restaura el 20% de la vida máxima y se consume") {
    val knight = newKnight()
    val potion = new HealingPotion("Pocion")
    knight.inventory += potion
    knight.takeDamage(50)
    assert(knight.doAction(potion.asAction, knight))
    assertEquals(knight.hp, 70)
    assertEquals(knight.inventory.length, 0)
  }

  // Testeo de StrengthPotion (aumenta la defensa un 15%)
  test("Una poción de fortaleza aumenta la defensa en 15%") {
    val knight = newKnight()
    val potion = new StrengthPotion("Pocion")
    knight.inventory += potion
    assert(knight.doAction(potion.asAction, knight))
    assertEquals(knight.defense, 57)
  }

  // Testeo de ManaPotion (restaura el 30% del maná máximo sin pasarse del tope)
  test("Una poción de maná restaura el 30% del maná máximo sin pasarse del máximo") {
    val mage = newBlackMage()
    val staff = new Staff("Baston", 5, 5, null, 40)
    val potion = new ManaPotion("Pocion")
    equipped(mage, staff)
    mage.inventory += potion
    val enemy = new BasicEnemy("Golem", 1000, 10, 10, 10)
    for (_ <- 1 to 4) mage.doAction(new Thunder("Thunder"), enemy)
    assertEquals(mage.mana, 120)
    assert(mage.doAction(potion.asAction, mage))
    assertEquals(mage.mana, 180)
    mage.inventory += potion
    assert(mage.doAction(potion.asAction, mage))
    assertEquals(mage.mana, 200)
  }

  // Testeo de ManaPotion y MagicStrengthPotion con un personaje no mágico
  test("Las pociones mágicas no pueden ser consumidas por personajes no mágicos") {
    val knight = newKnight()
    val manaPotion = new ManaPotion("Mana")
    val magicPotion = new MagicStrengthPotion("Fuerza")
    knight.inventory += manaPotion
    knight.inventory += magicPotion
    assertEquals(knight.doAction(manaPotion.asAction, knight), false)
    assertEquals(knight.doAction(magicPotion.asAction, knight), false)
    assertEquals(knight.inventory.length, 2)
  }

  // Testeo de ConsumePotion (poción fuera del inventario o sobre un enemigo)
  test("No se puede consumir una poción que no está en el inventario ni sobre un enemigo") {
    val knight = newKnight()
    val potion = new HealingPotion("Pocion")
    assertEquals(knight.doAction(potion.asAction, knight), false)
    knight.inventory += potion
    assertEquals(knight.doAction(potion.asAction, newEnemy()), false)
    assertEquals(knight.inventory.length, 1)
  }

  // Testeo de Thunder (daño mágico y gasto de 20 de maná)
  test("Trueno reduce la vida del objetivo en el daño mágico y gasta 20 de maná") {
    val mage = newBlackMage()
    val enemy = newEnemy()
    equipped(mage, new Staff("Baston", 5, 5, null, 40))
    assert(mage.doAction(new Thunder("Thunder"), enemy))
    assertEquals(enemy.hp, 60)
    assertEquals(mage.mana, 180)
  }

  // Testeo de Thunder (casos en que el hechizo falla y no gasta maná)
  test("Trueno falla sobre un panel, sobre una unidad derrotada, sin arma mágica o sin maná") {
    val mage = newBlackMage()
    val enemy = newEnemy()
    intercept[InvalidActionException](mage.doAction(new Thunder("Thunder"), enemy))
    equipped(mage, new Dagger("Daga", 5, 5, null))
    intercept[InvalidActionException](mage.doAction(new Thunder("Thunder"), enemy))
    equipped(mage, new Staff("Baston", 5, 5, null, 40))
    assertEquals(mage.doAction(new Thunder("Thunder"), new BasicPanel(1, 1)), false)
    enemy.takeDamage(1000)
    intercept[InvalidActionException](mage.doAction(new Thunder("Thunder"), enemy))
    assertEquals(mage.mana, 200)
    val poor = new BlackMage("Poor", 100, 10, 40, 10)
    equipped(poor, new Staff("Baston", 5, 5, null, 40))
    intercept[InvalidActionException](poor.doAction(new Thunder("Thunder"), newEnemy()))
  }

  // Testeo de la restricción de arma mágica (mensajes y orden de validación)
  test("Castear sin arma o con un arma no mágica lanza una excepción con el motivo") {
    val mage = newBlackMage()
    val enemy = newEnemy()
    val noWeapon = intercept[InvalidActionException](mage.doAction(new Thunder("Thunder"), enemy))
    assertEquals(noWeapon.getMessage, "Vivi no puede lanzar 'Thunder': no tiene un arma equipada")
    equipped(mage, new Dagger("Daga", 5, 5, null))
    val notMagic = intercept[InvalidActionException](mage.doAction(new Thunder("Thunder"), enemy))
    assertEquals(
      notMagic.getMessage,
      "Vivi no puede lanzar 'Thunder': su arma equipada 'Daga' no es mágica"
    )
    assertEquals(mage.mana, 200)
    assertEquals(enemy.hp, 100)
    // El arma se valida antes que el maná
    val poor = new BlackMage("Poor", 100, 10, 40, 10)
    val first = intercept[InvalidActionException](poor.doAction(new Thunder("Thunder"), enemy))
    assertEquals(first.getMessage, "Poor no puede lanzar 'Thunder': no tiene un arma equipada")
  }

  // Testeo de Meteor sobre un panel (daña a todas las unidades y gasta 50 de maná)
  test("Meteorito daña a todas las unidades del panel y gasta 50 de maná") {
    val mage = newBlackMage()
    val knight = newKnight()
    val enemy = newEnemy()
    val panel = new BasicPanel(1, 1)
    panel.addEntity(knight)
    panel.addEntity(enemy)
    equipped(mage, new Staff("Baston", 5, 5, null, 40))
    assert(mage.doAction(new Meteor("Meteor"), panel))
    assertEquals(knight.hp, 60)
    assertEquals(enemy.hp, 60)
    assertEquals(mage.mana, 150)
  }

  // Testeo de Meteor sobre una unidad en vez de un panel
  test("Meteorito sobre una unidad en vez de un panel falla") {
    val mage = newBlackMage()
    equipped(mage, new Staff("Baston", 5, 5, null, 40))
    assertEquals(mage.doAction(new Meteor("Meteor"), newEnemy()), false)
    assertEquals(mage.mana, 200)
  }

  // Testeo de Heal (20% de la vida máxima más un cuarto del daño mágico)
  test("Curación cura 20% de la vida máxima más un cuarto del daño mágico") {
    val mage = newWhiteMage()
    val knight = newKnight()
    equipped(mage, new Wand("Varita", 5, 5, null, 40))
    knight.takeDamage(50)
    assert(mage.doAction(new Heal("Heal"), knight))
    assertEquals(knight.hp, 80)
    assertEquals(mage.mana, 185)
    assert(mage.doAction(new Heal("Heal"), knight))
    assert(mage.doAction(new Heal("Heal"), knight))
    assertEquals(knight.hp, 100)
  }

  // Testeo de Heal sobre objetivos inválidos (enemigo y panel)
  test("Curación sobre enemigos y paneles lanza una excepción y no gasta maná") {
    val mage = newWhiteMage()
    equipped(mage, new Wand("Varita", 5, 5, null, 40))
    val e = intercept[InvalidActionException](mage.doAction(new Heal("Heal"), newEnemy()))
    assertEquals(
      e.getMessage,
      "BasicEnemy no puede recibir la acción 'Heal': solo los personajes pueden recibir Curación"
    )
    intercept[InvalidActionException](mage.doAction(new Heal("Heal"), new BasicPanel(1, 1)))
    assertEquals(mage.mana, 200)
  }

  // Testeo de Purify (15% de la vida actual más la mitad del daño mágico)
  test("Purificación reduce 15% de la vida actual más la mitad del daño mágico") {
    val mage = newWhiteMage()
    val enemy = newEnemy()
    equipped(mage, new Wand("Varita", 5, 5, null, 40))
    assert(mage.doAction(new Purify("Purify"), enemy))
    assertEquals(enemy.hp, 65)
    assertEquals(mage.mana, 175)
  }

  // Testeo de Purify sobre objetivos inválidos (personaje y enemigo derrotado)
  test("Purificación falla sobre personajes y sobre enemigos derrotados") {
    val mage = newWhiteMage()
    val enemy = newEnemy()
    equipped(mage, new Wand("Varita", 5, 5, null, 40))
    val e = intercept[InvalidActionException](mage.doAction(new Purify("Purify"), newKnight()))
    assertEquals(
      e.getMessage,
      "Knight no puede recibir la acción 'Purify': solo los enemigos pueden recibir Purificación"
    )
    enemy.takeDamage(1000)
    intercept[InvalidActionException](mage.doAction(new Purify("Purify"), enemy))
  }

  // Testeo de la restricción: Purificación solo la reciben enemigos
  test("Purificación sobre un panel o un mago lanza una excepción y no gasta maná") {
    val mage = newWhiteMage()
    equipped(mage, new Wand("Varita", 5, 5, null, 40))
    intercept[InvalidActionException](mage.doAction(new Purify("Purify"), new BasicPanel(1, 1)))
    intercept[InvalidActionException](mage.doAction(new Purify("Purify"), newBlackMage()))
    assertEquals(mage.mana, 200)
  }

  // Testeo de la restricción de maná (mensaje y maná sin cambios al fallar)
  test("Castear sin maná suficiente lanza una excepción con el motivo y no gasta maná") {
    val poor = new BlackMage("Poor", 100, 10, 40, 10)
    val enemy = newEnemy()
    equipped(poor, new Staff("Baston", 5, 5, null, 40))
    val e = intercept[InvalidActionException](poor.doAction(new Thunder("Thunder"), enemy))
    assertEquals(
      e.getMessage,
      "Poor no tiene maná suficiente para lanzar 'Thunder': necesita 20 y tiene 10"
    )
    assertEquals(poor.mana, 10)
    assertEquals(enemy.hp, 100)
  }

  // Testeo de la restricción de maná en los hechizos del Mago Blanco
  test("El Mago Blanco sin maná suficiente no puede purificar") {
    val poor = new WhiteMage("Poor", 100, 10, 40, 20)
    equipped(poor, new Wand("Varita", 5, 5, null, 40))
    val e = intercept[InvalidActionException](poor.doAction(new Purify("Purify"), newEnemy()))
    assertEquals(
      e.getMessage,
      "Poor no tiene maná suficiente para lanzar 'Purify': necesita 25 y tiene 20"
    )
  }

  // Testeo del límite: con maná exactamente igual al costo sí se puede castear
  test("Con maná exactamente igual al costo del hechizo se puede castear") {
    val mage = new BlackMage("Exacto", 100, 10, 40, 20)
    equipped(mage, new Staff("Baston", 5, 5, null, 40))
    assert(mage.doAction(new Thunder("Thunder"), newEnemy()))
    assertEquals(mage.mana, 0)
  }

  // Testeo de MagicStrengthPotion (potencia solo el próximo hechizo)
  test("La poción de fuerza mágica aumenta 50% el daño del próximo hechizo solamente") {
    val mage = newBlackMage()
    val enemy = new BasicEnemy("Golem", 1000, 10, 10, 10)
    val potion = new MagicStrengthPotion("Fuerza")
    equipped(mage, new Staff("Baston", 5, 5, null, 40))
    mage.inventory += potion
    assert(mage.doAction(potion.asAction, mage))
    assert(mage.doAction(new Thunder("Thunder"), enemy))
    assertEquals(enemy.hp, 940)
    assert(mage.doAction(new Thunder("Thunder"), enemy))
    assertEquals(enemy.hp, 900)
  }
}
