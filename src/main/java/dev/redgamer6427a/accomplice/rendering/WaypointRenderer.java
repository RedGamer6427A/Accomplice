package dev.redgamer6427a.accomplice.rendering;

import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;

public class WaypointRenderer {

    private static final float strokeWidth = 2f;
    private static final double offset = 0.002;

    public static void renderWaypoint(double x, double y, double z, int stroke, int fill, int obstructedStroke, int obstructedFill) {
        AABB top = new AABB(
                x, y, z,
                x + 1, y+ offset, z + 1);


        Gizmos.cuboid(top, GizmoStyle.strokeAndFill(obstructedStroke, strokeWidth, obstructedFill))
              .setAlwaysOnTop();

        Gizmos.cuboid(top, GizmoStyle.strokeAndFill(stroke, strokeWidth, fill));
    }
}
