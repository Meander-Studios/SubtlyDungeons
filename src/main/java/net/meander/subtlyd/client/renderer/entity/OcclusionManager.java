package net.meander.subtlyd.client.renderer.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

public class OcclusionManager {
    public static final int MAX_CHECKS_PER_FRAME = 24;
    public static final double STEP_SIZE = 0.75;
    private static final double MOVEMENT_THRESHOLD_SQR = 0.01;
    private static final double VOXEL_STEP_SIZE = 0.5;
    private static final OcclusionManager INSTANCE = new OcclusionManager();
    private final Map<Integer, OcclusionState> visibilityCache = new HashMap<>();
    private float currentFogEndSqr = Float.MAX_VALUE;
    private int currentFrameChecks = 0;

    private OcclusionManager() {

    }

    public static OcclusionManager getInstance() {
        return INSTANCE;
    }

    public void clearCheckCounter() {
        currentFrameChecks = 0;
    }

    public boolean isEntityOccluded(Entity entity, Vec3 cameraPos, BlockGetter level) {
        int entityId = entity.getId();
        Vec3 entityPos = entity.position();
        OcclusionState state = visibilityCache.get(entityId);

        if (state != null) {
            boolean cameraMoved = cameraPos.distanceToSqr(state.prevCameraPos()) > MOVEMENT_THRESHOLD_SQR;
            boolean entityMoved = entityPos.distanceToSqr(state.prevEntityPos()) > MOVEMENT_THRESHOLD_SQR;

            if ((cameraMoved || entityMoved || state.isDirty()) && currentFrameChecks < MAX_CHECKS_PER_FRAME) {
                return evaluateAndCache(entityId, entity.getBoundingBox(), cameraPos, entityPos, level);
            }

            return state.isOccluded();
        } else if (currentFrameChecks < MAX_CHECKS_PER_FRAME) {
            return evaluateAndCache(entityId, entity.getBoundingBox(), cameraPos, entityPos, level);
        }

        return false;
    }

    public void setCurrentFogEndSqr(float fogEnd) {
        currentFogEndSqr = Mth.square(fogEnd);
    }

    public float getCurrentFogEndSqr() {
        return currentFogEndSqr;
    }

    public void invalidateSection(SectionPos sectionPos) {
        visibilityCache.entrySet().removeIf(entry -> {
            OcclusionState state = entry.getValue();
            SectionPos entitySection = SectionPos.of(state.prevEntityPos());

            return Math.abs(entitySection.x() - sectionPos.x()) <= 1
                    && Math.abs(entitySection.y() - sectionPos.y()) <= 1
                    && Math.abs(entitySection.z() - sectionPos.z()) <= 1;
        });
    }

    public void removeEntity(int entityId) {
        visibilityCache.remove(entityId);
    }

    public void clearCache() {
        visibilityCache.clear();
        clearCheckCounter();
    }

    private boolean evaluateAndCache(int entityId, AABB box, Vec3 cameraPos, Vec3 entityPos, BlockGetter level) {
        boolean occluded;

        currentFrameChecks++;
        occluded = !isLineOfSightClear(cameraPos, box, level);
        visibilityCache.put(entityId, new OcclusionState(occluded, cameraPos, entityPos, false));

        return occluded;
    }

    public static void traverseBoxFaces(AABB expandedBox, Vec3 cameraPos, double stepSize, Predicate<Vec3> pointAction) {
        int xTotalSteps = Math.max(1, Mth.ceil((expandedBox.maxX - expandedBox.minX) / stepSize));
        int yTotalSteps = Math.max(1, Mth.ceil((expandedBox.maxY - expandedBox.minY) / stepSize));
        int zTotalSteps = Math.max(1, Mth.ceil((expandedBox.maxZ - expandedBox.minZ) / stepSize));

        double xStep = (expandedBox.maxX - expandedBox.minX) / xTotalSteps;
        double yStep = (expandedBox.maxY - expandedBox.minY) / yTotalSteps;
        double zStep = (expandedBox.maxZ - expandedBox.minZ) / zTotalSteps;

        Vec3 center = expandedBox.getCenter();

        boolean testMinX = cameraPos.x() < center.x();
        boolean testMinY = cameraPos.y() < center.y();
        boolean testMinZ = cameraPos.z() < center.z();

        for (int xIndex = 0; xIndex <= xTotalSteps; xIndex++) {
            double pointX = expandedBox.minX + (xIndex * xStep);
            boolean isOnXFace = (testMinX && xIndex == 0) || (!testMinX && xIndex == xTotalSteps);

            for (int yIndex = 0; yIndex <= yTotalSteps; yIndex++) {
                double pointY = expandedBox.minY + (yIndex * yStep);
                boolean isOnYFace = (testMinY && yIndex == 0) || (!testMinY && yIndex == yTotalSteps);

                for (int zIndex = 0; zIndex <= zTotalSteps; zIndex++) {
                    double pointZ = expandedBox.minZ + (zIndex * zStep);
                    boolean isOnZFace = (testMinZ && zIndex == 0) || (!testMinZ && zIndex == zTotalSteps);

                    if (isOnXFace || isOnYFace || isOnZFace) {
                        Vec3 target = new Vec3(pointX, pointY, pointZ);

                        if (pointAction.test(target)) {
                            return;
                        }
                    }
                }
            }
        }
    }

    public AABB getOcclusionBox(AABB entityBox) {
        return entityBox.inflate(Math.max(1, 0.3 * Mth.square(entityBox.getSize())));
    }

    private boolean isLineOfSightClear(Vec3 cameraPos, AABB box, BlockGetter level) {
        final boolean[] isVisible = {false};

        AABB expandedBox = getOcclusionBox(box);

        traverseBoxFaces(expandedBox, cameraPos, STEP_SIZE, target -> {
            if (!isSegmentBlocked(cameraPos, target, level)) {
                isVisible[0] = true;

                return true;
            }

            return false;
        });

        return isVisible[0];
    }

    private boolean isSegmentBlocked(Vec3 start, Vec3 end, BlockGetter level) {
        Vec3 currentStart = start;

        while (true) {
            ClipContext context = new ClipContext(
                    currentStart,
                    end,
                    ClipContext.Block.VISUAL,
                    ClipContext.Fluid.NONE,
                    CollisionContext.empty()
            );
            BlockHitResult hit = level.clip(context);
            BlockPos hitPos = hit.getBlockPos();

            if (hit.getType() == HitResult.Type.MISS) {
                return false;
            } else if (level.getBlockState(hitPos).isSolidRender()) {
                return true;
            } else {
                Vec3 location = hit.getLocation();
                Vec3 rayDelta = end.subtract(start);
                double rayLength = rayDelta.length();

                if (rayLength < 1.0e-5) {
                    return false;
                } else {
                    Vec3 rayDir = rayDelta.scale(1.0 / rayLength);
                    double hitDist = location.subtract(start).dot(rayDir);
                    double nextDist = Math.min(hitDist + VOXEL_STEP_SIZE, rayLength);

                    if (nextDist >= rayLength - 1.0e-7) {
                        if (currentStart.distanceToSqr(end) < 1.0e-10) {
                            return false;
                        }

                        currentStart = end;
                    } else {
                        currentStart = start.add(rayDir.scale(nextDist));
                    }
                }
            }
        }
    }

    private record OcclusionState(boolean isOccluded, Vec3 prevCameraPos, Vec3 prevEntityPos, boolean isDirty) {

    }
}