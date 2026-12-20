package net.meander.subtlyd.util;

/**
 * @see net.minecraft.util.Mth
 */
public class MthSD {
    public static double snapToPowerOf2(double value) {
        if (value > 0.0 && Double.isFinite(value)) {
            double log2 = Math.log(value) / Math.log(2.0);
            long nearestExponent = Math.round(log2);

            return Math.pow(2.0, nearestExponent);
        }

        return 1.0;
    }

    public static double snapToSteps(double value, double[] steps, double min, double max) {
        double clamped = Math.clamp(value, min, max);

        if (steps != null && steps.length != 0) {
            double best = steps[0];
            double bestDist = Math.abs(clamped - best);

            for (int i = 1; i < steps.length; i++) {
                double dist = Math.abs(clamped - steps[i]);

                if (dist < bestDist) {
                    bestDist = dist;
                    best = steps[i];
                }
            }

            return Math.clamp(best, min, max);
        }

        return clamped;
    }
}