package cl.uchile.dcc
package factory

import entities.GameCharacter
import usable.{Potion, Weapon}
import usable.potions.{HealingPotion, MagicStrengthPotion, ManaPotion, StrengthPotion}
import usable.weapons.{Bow, Dagger, Staff, Sword, Wand}
import scala.util.Random

/** Rangos de las estadísticas que genera `RandomItemFactory` (ambos extremos incluidos). */
object RandomItemFactory {
  /** Mínimo de puntos de ataque de un arma. */
  val MinAttack: Int = 10
  /** Máximo de puntos de ataque de un arma. */
  val MaxAttack: Int = 40
  /** Mínimo de peso de un arma. */
  val MinWeight: Int = 5
  /** Máximo de peso de un arma. */
  val MaxWeight: Int = 25
  /** Mínimo de puntos de ataque mágico de un arma mágica. */
  val MinMagicAttack: Int = 20
  /** Máximo de puntos de ataque mágico de un arma mágica. */
  val MaxMagicAttack: Int = 60
}

/** Fábrica de utilizables que decide al azar qué crea y con qué estadísticas.
 *
 * @param random generador de números aleatorios; se puede inyectar uno con semilla fija
 *        para obtener resultados repetibles
 */
class RandomItemFactory(random: Random = new Random()) extends ItemFactory {
  import RandomItemFactory._

  /** Retorna un entero aleatorio entre `min` y `max`, ambos incluidos. */
  private def between(min: Int, max: Int): Int = min + random.nextInt(max - min + 1)

  private def attack(): Int = between(MinAttack, MaxAttack)
  private def weight(): Int = between(MinWeight, MaxWeight)
  private def magicAttack(): Int = between(MinMagicAttack, MaxMagicAttack)

  /** Crea un arma al azar entre las que `owner` puede equipar.
   *
   * @param owner personaje dueño del arma
   * @return un arma equipable por `owner`
   */
  override def createWeapon(owner: GameCharacter): Weapon = {
    val candidates: List[Weapon] = List(
      new Sword("Sword", attack(), weight(), owner),
      new Dagger("Dagger", attack(), weight(), owner),
      new Bow("Bow", attack(), weight(), owner),
      new Wand("Wand", attack(), weight(), owner, magicAttack()),
      new Staff("Staff", attack(), weight(), owner, magicAttack())
    )
    val valid = candidates.filter(weapon => weapon.isEquippableBy(owner))
    valid(random.nextInt(valid.length))
  }

  /** Crea una poción común al azar: Curación o Fortaleza.
   *
   * @return una poción común
   */
  override def createCommonPotion(): Potion =
    if (random.nextBoolean()) new HealingPotion("Healing Potion") else new StrengthPotion("Strength Potion")

  /** Crea una poción mágica al azar: Maná o Fuerza Mágica.
   *
   * @return una poción mágica
   */
  override def createMagicPotion(): Potion =
    if (random.nextBoolean()) new ManaPotion("Mana Potion") else new MagicStrengthPotion("Magic Strength Potion")
}