package cl.uchile.dcc
package entities

import actions.Action
import exceptions.InvalidActionException

/** Implementación base compartida por los personajes mágicos.
 *
 * Administra el maná, el potenciador del próximo hechizo y la lógica común para lanzar
 * hechizos con un arma mágica equipada.
 *
 * @param name nombre que identifica al personaje
 * @param hp puntos de vida máximos
 * @param defense defensa inicial
 * @param weight peso del personaje
 * @param maxMana maná máximo del personaje
 */
abstract class AbsMagicCharacter(name: String, hp: Int, defense: Int, weight: Int, val maxMana: Int)
  extends AbsGameCharacter(name, hp, defense, weight) with MagicCharacter {

  private var currentMana: Int = maxMana
  private var boosted: Boolean = false

  /** Maná actual del personaje. */
  def mana: Int = currentMana

  /** Restaura maná en `percent` por ciento del máximo, sin superar `maxMana`.
   *
   * @param percent porcentaje de maná restaurado
   * @return `true` si el maná se restauró
   */
  override def restoreMana(percent: Int): Boolean = {
    currentMana = math.min(maxMana, currentMana + maxMana * percent / 100)
    true
  }

  /** Marca que el próximo hechizo lanzado hará más daño.
   *
   * @return `true` si el potenciador quedó activo
   */
  override def boostNextSpell(): Boolean = {
    boosted = true
    true
  }

  /** Lanza un hechizo usando el poder mágico del arma equipada.
   *
   * Si el potenciador está activo, el poder se multiplica por 1.5 usando división entera.
   *
   * @param action acción del hechizo que se lanza
   * @param cost maná que consume el hechizo
   * @param effect función que aplica el poder calculado al objetivo
   * @return `true` si el hechizo se aplicó
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si no hay arma equipada, si el arma
   *         no es mágica o si no hay maná suficiente
   */
  protected def castSpell(action: Action, cost: Int)(effect: Int => Boolean): Boolean = {
    val power = equippedWeapon match {
      case None =>
        throw new InvalidActionException(
          s"$name no puede lanzar '${action.name}': no tiene un arma equipada"
        )
      case Some(weapon) =>
        weapon.magicPower.getOrElse(
          throw new InvalidActionException(
            s"$name no puede lanzar '${action.name}': su arma equipada '${weapon.name}' no es mágica"
          )
        )
    }
    if (currentMana < cost) {
      throw new InvalidActionException(
        s"$name no tiene maná suficiente para lanzar '${action.name}': necesita $cost y tiene $currentMana"
      )
    }
    if (effect(if (boosted) power * 3 / 2 else power)) {
      currentMana = currentMana - cost
      boosted = false
      true
    } else false
  }
}