package cl.uchile.dcc
package factory

import entities.GameCharacter
import entities.characters.{Archer, BlackMage, Knight, Thief, WhiteMage}
import munit.FunSuite
import scala.util.Random

class RandomItemFactoryTest extends FunSuite {
  var factory: RandomItemFactory = null
  var knight: Knight = null
  var thief: Thief = null
  var blackMage: BlackMage = null

  // beforeEach se ejecuta antes de cada test, dándote objetos completamente nuevos (semilla fija)
  override def beforeEach(context: BeforeEach): Unit = {
    factory = new RandomItemFactory(new Random(42))
    knight = new Knight("Arthur", 100, 20, 40)
    thief = new Thief("Robin", 100, 20, 40)
    blackMage = new BlackMage("Vivi", 100, 20, 40, 200)
  }

  // Testeo de que cada arma creada la puede equipar su dueño, para todas las clases
  test("Las armas creadas siempre son equipables por su dueño y lo tienen como dueño") {
    val characters: List[GameCharacter] = List(
      knight, thief, blackMage, new Archer("Legolas", 100, 20, 40), new WhiteMage("Garnet", 100, 20, 40, 200)
    )
    for (character <- characters; _ <- 1 to 50) {
      val weapon = factory.createWeapon(character)
      assert(weapon.isEquippableBy(character))
      assertEquals(weapon.owner, character)
    }
  }

  // Testeo de los rangos de las estadísticas de las armas
  test("Las armas creadas tienen estadísticas dentro de los rangos definidos") {
    for (_ <- 1 to 100) {
      val weapon = factory.createWeapon(blackMage)
      assert(weapon.attackPoints >= RandomItemFactory.MinAttack && weapon.attackPoints <= RandomItemFactory.MaxAttack)
      assert(weapon.weight >= RandomItemFactory.MinWeight && weapon.weight <= RandomItemFactory.MaxWeight)
      weapon.magicPower.foreach(power =>
        assert(power >= RandomItemFactory.MinMagicAttack && power <= RandomItemFactory.MaxMagicAttack)
      )
    }
  }

  // Testeo de que un ladrón solo recibe armas comunes (espadas y dagas)
  test("Un ladrón solo recibe armas comunes, espadas o dagas") {
    val names = (1 to 100).map(_ => factory.createWeapon(thief).getClass.getSimpleName).toSet
    assertEquals(names, Set("Sword", "Dagger"))
  }

  // Testeo de que se pueden crear todos los tipos de arma permitidos
  test("A un caballero y a un mago negro se les pueden crear todos los tipos de arma que pueden equipar") {
    val knightNames = (1 to 200).map(_ => factory.createWeapon(knight).getClass.getSimpleName).toSet
    assertEquals(knightNames, Set("Sword", "Dagger", "Bow"))
    val mageNames = (1 to 200).map(_ => factory.createWeapon(blackMage).getClass.getSimpleName).toSet
    assertEquals(mageNames, Set("Dagger", "Wand", "Staff"))
  }

  // Testeo de las pociones comunes
  test("Las pociones comunes son de Curación o Fortaleza y se crean de ambos tipos") {
    val names = (1 to 100).map(_ => factory.createCommonPotion().getClass.getSimpleName).toSet
    assertEquals(names, Set("HealingPotion", "StrengthPotion"))
  }

  // Testeo de las pociones mágicas
  test("Las pociones mágicas son de Maná o Fuerza Mágica y se crean de ambos tipos") {
    val names = (1 to 100).map(_ => factory.createMagicPotion().getClass.getSimpleName).toSet
    assertEquals(names, Set("ManaPotion", "MagicStrengthPotion"))
  }

  // Testeo de la reproducibilidad con la misma semilla
  test("Dos fábricas con la misma semilla crean las mismas armas") {
    val first = new RandomItemFactory(new Random(7))
    val second = new RandomItemFactory(new Random(7))
    for (_ <- 1 to 20) {
      val a = first.createWeapon(knight)
      val b = second.createWeapon(knight)
      assertEquals(a.getClass.getSimpleName, b.getClass.getSimpleName)
      assertEquals(a.attackPoints, b.attackPoints)
      assertEquals(a.weight, b.weight)
    }
  }

  // Testeo del constructor por defecto
  test("Una fábrica sin generador explícito también crea utilizables") {
    val defaultFactory = new RandomItemFactory()
    assert(defaultFactory.createWeapon(knight).isEquippableBy(knight))
    assertNotEquals(defaultFactory.createCommonPotion(), null)
    assertNotEquals(defaultFactory.createMagicPotion(), null)
  }
}