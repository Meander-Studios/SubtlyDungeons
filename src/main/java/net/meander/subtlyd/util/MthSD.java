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
}