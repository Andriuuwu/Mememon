package cl.uchile.dcc
package factory

import entities.GameCharacter
import entities.characters.{Archer, BlackMage, Knight, Thief, WhiteMage}
import scala.util.Random

/** Rangos y cantidades que usa `RandomCharacterFactory` (los rangos incluyen ambos extremos). */
object RandomCharacterFactory {
  /** Mínimo de puntos de vida. */
  val MinHp: Int = 80
  /** Máximo de puntos de vida. */
  val MaxHp: Int = 150
  /** Mínimo de puntos de defensa. */
  val MinDefense: Int = 10
  /** Máximo de puntos de defensa. */
  val MaxDefense: Int = 40
  /** Mínimo de peso. */
  val MinWeight: Int = 20
  /** Máximo de peso. */
  val MaxWeight: Int = 60
  /** Mínimo de maná de un mago. */
  val MinMana: Int = 100
  /** Máximo de maná de un mago. */
  val MaxMana: Int = 300
  /** Cantidad de pociones que recibe cada personaje en su inventario. */
  val PotionsPerCharacter: Int = 2
}

/** Fábrica de personajes que decide al azar la clase y las estadísticas de cada uno.
 *
 * Cada personaje se crea con un arma equipada (válida para su clase) y con pociones en su
 * inventario. Los personajes comunes solo reciben pociones comunes; los magos pueden recibir
 * también pociones mágicas.
 *
 * @param itemFactory fábrica de la que obtiene las armas y pociones de cada personaje
 * @param random generador de números aleatorios; se puede inyectar uno con semilla fija
 */
class RandomCharacterFactory(itemFactory: ItemFactory, random: Random = new Random()) extends CharacterFactory {
  import RandomCharacterFactory._

  private var created: Int = 0

  /** Retorna un entero aleatorio entre `min` y `max`, ambos incluidos. */
  private def between(min: Int, max: Int): Int = min + random.nextInt(max - min + 1)

  /** Retorna el nombre del siguiente personaje, formado por su clase y un número correlativo. */
  private def nextName(label: String): String = {
    created += 1
    s"$label $created"
  }

  /** Entrega al personaje un arma equipada y sus pociones. */
  private def stock(character: GameCharacter, canUseMagic: Boolean): Unit = {
    val weapon = itemFactory.createWeapon(character)
    character.inventory += weapon
    character.equip(weapon)
    for (_ <- 1 to PotionsPerCharacter) {
      val potion =
        if (canUseMagic && random.nextBoolean()) itemFactory.createMagicPotion()
        else itemFactory.createCommonPotion()
      character.inventory += potion
    }
  }

  /** Crea un personaje común (sin maná) con sus recursos. */
  private def commonCharacter(label: String, build: (String, Int, Int, Int) => GameCharacter): GameCharacter = {
    val character = build(
      nextName(label), between(MinHp, MaxHp), between(MinDefense, MaxDefense), between(MinWeight, MaxWeight)
    )
    stock(character, canUseMagic = false)
    character
  }

  /** Crea un personaje mágico (con maná) con sus recursos. */
  private def magicCharacter(label: String, build: (String, Int, Int, Int, Int) => GameCharacter): GameCharacter = {
    val character = build(
      nextName(label), between(MinHp, MaxHp), between(MinDefense, MaxDefense),
      between(MinWeight, MaxWeight), between(MinMana, MaxMana)
    )
    stock(character, canUseMagic = true)
    character
  }

  /** Crea un personaje de una clase al azar, con estadísticas, arma equipada y pociones aleatorias.
   *
   * @return un personaje listo para jugar
   */
  override def createCharacter(): GameCharacter = random.nextInt(5) match {
    case 0 => commonCharacter("Knight", new Knight(_, _, _, _))
    case 1 => commonCharacter("Archer", new Archer(_, _, _, _))
    case 2 => commonCharacter("Thief", new Thief(_, _, _, _))
    case 3 => magicCharacter("BlackMage", new BlackMage(_, _, _, _, _))
    case _ => magicCharacter("WhiteMage", new WhiteMage(_, _, _, _, _))
  }
}