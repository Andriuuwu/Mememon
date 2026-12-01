package cl.uchile.dcc
package entities.enemies

import actions.{Action, Target}
import actions.actionlist.{Attack, Move, Purify}
import entities.{AbsEntity, Enemy}

/** Enemigo básico del juego.
 *
 * Solo sabe atacar y moverse; su ataque usa el valor propio de ataque del enemigo.
 *
 * @param name nombre que identifica al enemigo
 * @param initialHp puntos de vida máximos
 * @param attack puntos de ataque del enemigo
 * @param defense defensa inicial
 * @param weight peso del enemigo
 */
class BasicEnemy(name: String, initialHp: Int, val attack: Int, defense: Int, weight: Int)
  extends AbsEntity(name, initialHp, defense, weight) with Enemy {

  /** Acciones disponibles: atacar y moverse. */
  def actions: List[Action] = List(new Attack("Attack"), new Move("Move"))

  /** Ataca a `target` usando el ataque propio del enemigo.
   *
   * @param action acción de ataque
   * @param target objetivo del ataque
   * @return `true` si el ataque se aplicó
   */
  override def performAttack(action: Attack, target: Target): Boolean = target.receiveAttack(action, attack)

  /** Recibe una purificación que causa un 15% de su vida actual más la mitad del poder mágico.
   *
   * @param action acción de purificación
   * @param damage poder mágico de la purificación
   * @return `true` si la purificación se aplicó
   * @throws cl.uchile.dcc.exceptions.InvalidActionException si el enemigo está derrotado
   */
  override def receivePurify(action: Purify, damage: Int): Boolean = {
    canReceive(action)
    takeDamage(hp * 15 / 100 + damage / 2)
    true
  }
}