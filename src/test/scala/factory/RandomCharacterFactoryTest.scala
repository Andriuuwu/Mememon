package cl.uchile.dcc
package factory

import entities.{GameCharacter, MagicCharacter}
import usable.{Potion, Weapon}
import munit.FunSuite
import scala.util.Random

class RandomCharacterFactoryTest extends FunSuite {
  var factory: RandomCharacterFactory = null

  // beforeEach se ejecuta antes de cada test, dándote objetos completamente nuevos (semilla fija)
  override def beforeEach(context: BeforeEach): Unit = {
    factory = new RandomCharacterFactory(new RandomItemFactory(new Random(1)), new Random(2))
  }

  // Testeo de las estadísticas base de los personajes
  test("Los personajes creados tienen vida, defensa y peso dentro de los rangos definidos") {
    for (_ <- 1 to 100) {
      val character = factory.createCharacter()
      assert(character.hp >= RandomCharacterFactory.MinHp && character.hp <= RandomCharacterFactory.MaxHp)
      assertEquals(character.hp, character.maxHp)
      assert(
        character.defense >= RandomCharacterFactory.MinDefense && character.defense <= RandomCharacterFactory.MaxDefense
      )
      assert(character.weight >= RandomCharacterFactory.MinWeight && character.weight <= RandomCharacterFactory.MaxWeight)
      assert(character.isAlive)
    }
  }

  // Testeo del maná de los magos
  test("Los magos creados tienen maná dentro del rango definido") {
    val mages = (1 to 200).map(_ => factory.createCharacter()).collect { case mage: MagicCharacter => mage }
    assert(mages.nonEmpty)
    mages.foreach(mage => {
      assert(mage.mana >= RandomCharacterFactory.MinMana && mage.mana <= RandomCharacterFactory.MaxMana)
      assertEquals(mage.mana, mage.maxMana)
    })
  }

  // Testeo de los recursos de cada personaje
  test("Cada personaje creado tiene un arma equipada con él como dueño y dos pociones en el inventario") {
    for (_ <- 1 to 100) {
      val character = factory.createCharacter()
      val weapon = character.equippedWeapon
      assert(weapon.isDefined)
      assertEquals(weapon.get.owner, character)
      assert(weapon.get.isEquippableBy(character))
      assertEquals(character.inventory.length, RandomCharacterFactory.PotionsPerCharacter)
    }
  }

  // Testeo de que todas las clases de personaje pueden crearse
  test("Se pueden crear personajes de las cinco clases") {
    val names = (1 to 200).map(_ => factory.createCharacter().getClass.getSimpleName).toSet
    assertEquals(names, Set("Knight", "Archer", "Thief", "BlackMage", "WhiteMage"))
  }

  // Testeo de que los personajes comunes solo reciben pociones comunes
  test("Los personajes comunes solo reciben pociones de Curación o Fortaleza") {
    val common = (1 to 200).map(_ => factory.createCharacter()).filter {
      case _: MagicCharacter => false
      case _ => true
    }
    assert(common.nonEmpty)
    common.foreach(character => {
      val names = character.inventory.map(_.getClass.getSimpleName).toSet
      assert(names.subsetOf(Set("HealingPotion", "StrengthPotion")))
    })
  }

  // Testeo de los nombres correlativos
  test("Los nombres de los personajes llevan su clase y un número correlativo") {
    val first = factory.createCharacter()
    val second = factory.createCharacter()
    assertEquals(first.name, first.getClass.getSimpleName + " 1")
    assertEquals(second.name, second.getClass.getSimpleName + " 2")
  }

  // Testeo de la reproducibilidad con las mismas semillas
  test("Dos fábricas con las mismas semillas crean los mismos personajes") {
    val other = new RandomCharacterFactory(new RandomItemFactory(new Random(1)), new Random(2))
    for (_ <- 1 to 20) {
      val a = factory.createCharacter()
      val b = other.createCharacter()
      assertEquals(a.name, b.name)
      assertEquals(a.hp, b.hp)
      assertEquals(a.defense, b.defense)
      assertEquals(a.weight, b.weight)
    }
  }

  // Testeo de que la fábrica de personajes es cliente de la fábrica de utilizables
  test("La fábrica de personajes pide a la fábrica de utilizables un arma y dos pociones por personaje") {
    var weapons = 0
    var potions = 0
    val real = new RandomItemFactory(new Random(3))
    val counting = new ItemFactory {
      override def createWeapon(owner: GameCharacter): Weapon = {
        weapons += 1
        real.createWeapon(owner)
      }
      override def createCommonPotion(): Potion = {
        potions += 1
        real.createCommonPotion()
      }
      override def createMagicPotion(): Potion = {
        potions += 1
        real.createMagicPotion()
      }
    }
    val countingFactory = new RandomCharacterFactory(counting, new Random(4))
    for (_ <- 1 to 30) countingFactory.createCharacter()
    assertEquals(weapons, 30)
    assertEquals(potions, 30 * RandomCharacterFactory.PotionsPerCharacter)
  }

  // Testeo del constructor con generador por defecto
  test("Una fábrica sin generador explícito también crea personajes completos") {
    val defaultFactory = new RandomCharacterFactory(new RandomItemFactory())
    val character = defaultFactory.createCharacter()
    assert(character.equippedWeapon.isDefined)
    assert(character.isAlive)
  }
}