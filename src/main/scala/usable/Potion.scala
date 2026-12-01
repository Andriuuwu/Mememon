package cl.uchile.dcc
package usable

import actions.Action
import actions.actionlist.ConsumePotion
import entities.GameCharacter

/** Contrato de un utilizable de tipo poción. */
trait Potion extends Item {
  /** Aplica el efecto de la poción sobre `character`.
   *
   * @param character personaje que recibe el efecto
   * @return `true` si el efecto se aplicó
   */
  def applyTo(character: GameCharacter): Boolean

  /** Acción de consumir esta poción.
   *
   * @return una acción `ConsumePotion` asociada a esta poción
   */
  def asAction: Action = new ConsumePotion("Consume " + name, this)
}