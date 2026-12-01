package cl.uchile.dcc
package factory

import entities.Enemy
import entities.enemies.BasicEnemy
import scala.util.Random

/** Rangos de las estadísticas que genera `RandomEnemyFactory` (ambos extremos incluidos). */
object RandomEnemyFactory {
  /** Mínimo de puntos de vida. */
  val MinHp: Int = 80
  /** Máximo de puntos de vida. */
  val MaxHp: Int = 150
  /** Mínimo de puntos de ataque. */
  val MinAttack: Int = 20
  /** Máximo de puntos de ataque. */
  val MaxAttack: Int = 50
  /** Mínimo de puntos de defensa. */
  val MinDefense: Int = 10
  /** Máximo de puntos de defensa. */
  val MaxDefense: Int = 40
  /** Mínimo de peso. */
  val MinWeight: Int = 20
  /** Máximo de peso. */
  val MaxWeight: Int = 60
}

/** Fábrica de enemigos que decide al azar las estadísticas de cada uno.
 *
 * @param random generador de números aleatorios; se puede inyectar uno con semilla fija
 *        para obtener resultados repetibles
 */
class RandomEnemyFactory(random: Random = new Random()) extends EnemyFactory {
  import RandomEnemyFactory._

  private var created: Int = 0

  /** Retorna un entero aleatorio entre `min` y `max`, ambos incluidos. */
  private def between(min: Int, max: Int): Int = min + random.nextInt(max - min + 1)

  /** Crea un enemigo con estadísticas aleatorias y un nombre con número correlativo.
   *
   * @return un enemigo listo para jugar
   */
  override def createEnemy(): Enemy = {
    created += 1
    new BasicEnemy(
      s"BasicEnemy $created", between(MinHp, MaxHp), between(MinAttack, MaxAttack),
      between(MinDefense, MaxDefense), between(MinWeight, MaxWeight)
    )
  }
}