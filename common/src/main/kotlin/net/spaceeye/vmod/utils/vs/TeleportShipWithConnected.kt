package net.spaceeye.vmod.utils.vs

import net.minecraft.server.level.ServerLevel
import net.spaceeye.vmod.events.SessionEvents
import net.spaceeye.vmod.vEntityManaging.getVEntity
import net.spaceeye.vmod.utils.Vector3d
import net.spaceeye.vmod.vEntityManaging.util.TwoShipsMConstraint
import org.joml.Quaterniond
import org.joml.Quaterniondc
import org.valkyrienskies.core.api.VsBeta
import org.valkyrienskies.core.api.bodies.properties.rebuild
import org.valkyrienskies.core.api.ships.ServerShip
import org.valkyrienskies.core.api.world.properties.DimensionId
import org.valkyrienskies.core.impl.game.ShipTeleportDataImpl
import org.valkyrienskies.mod.common.shipObjectWorld

private const val TICKS_BEFORE_SCALING_VENTITIES = 5

fun getMinScale(level: ServerLevel, traversedData: TraversedData): Double {
    return traversedData.traversedShipIds.mapNotNull {
        val ship = level.shipObjectWorld.allShips.getById(it) ?: return@mapNotNull null
        Vector3d(ship.transform.shipToWorldScaling).avg()
    }.min()
}

@OptIn(VsBeta::class)
fun teleportShipWithConnected(
    level: ServerLevel,
    mainShip: ServerShip,
    pos: Vector3d,
    rotation: Quaterniondc,
    scale: Double? = null,
    dimensionId: DimensionId? = null
) {
    val traversed = traverseGetConnectedShips(mainShip.id)

    val minScale = getMinScale(level, traversed)
    val scale = scale ?: minScale
    val scaleBy = if (minScale != scale) { scale / minScale } else { 1.0 }

    val transform = mainShip.transform.rebuild {
        this.position(pos.toJomlVector3d())
        this.rotation(Quaterniond(rotation))
        this.scaling (org.joml.Vector3d(1.0, 1.0, 1.0).mul(Vector3d(mainShip.transform.shipToWorldScaling).avg() * scaleBy))
    }

    // Joints are changed on the next physics step, but ships are moved later than that. A joint that already has its new
    // length while ships are still in their old places (or the other way around) launches ships with an enormous force
    if (scaleBy != 1.0) {
        traversed.traversedVEntityIds.forEach { (level.getVEntity(it) as? TwoShipsMConstraint)?.releaseJointsBeforeScaling(level) }
    }

    traversed.traversedShipIds.forEach {
        if (it == mainShip.id) { return@forEach }

        val otherShip = level.shipObjectWorld.loadedShips.getById(it) ?: return@forEach
        val shipPosInMainShipyard = posWorldToShip(mainShip, Vector3d(otherShip.transform.positionInWorld))

        val newPos = posShipToWorld(null, shipPosInMainShipyard, transform)
        val diff = rotation.mul(mainShip.transform.shipToWorldRotation.invert(Quaterniond()), Quaterniond())

        val newRotation = diff.mul(otherShip.transform.shipToWorldRotation)

        val newScale = Vector3d(otherShip.transform.shipToWorldScaling).avg() * scaleBy

        level.shipObjectWorld.teleportShip(
            otherShip, ShipTeleportDataImpl(
                newPos.toJomlVector3d(), newRotation, otherShip.velocity, otherShip.omega, dimensionId ?: otherShip.chunkClaimDimension, newScale
            )
        )
    }

    level.shipObjectWorld.teleportShip(
        mainShip, ShipTeleportDataImpl(
            pos.toJomlVector3d(), rotation, mainShip.velocity, mainShip.omega, dimensionId ?: mainShip.chunkClaimDimension, Vector3d(mainShip.transform.shipToWorldScaling).avg() * scaleBy
        )
    )

    if (scaleBy != 1.0) {
        val scalingCenter = Vector3d(mainShip.transform.positionInWorld)
        var ticksLeft = TICKS_BEFORE_SCALING_VENTITIES
        SessionEvents.serverOnTick.on { _, unsubscribe ->
            if (ticksLeft-- > 0) { return@on }
            unsubscribe()
            traversed.traversedVEntityIds.forEach { level.getVEntity(it)?.onScaleBy(level, scaleBy, scalingCenter) }
        }
    }
}