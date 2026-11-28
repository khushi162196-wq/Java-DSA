import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Solution {
    public int maximumSaleItems(int[][] items, int budget) {
        long minPrice = Long.MAX_VALUE;
        int maxFactor = 0;

        for (int[] item : items) {
            minPrice = Math.min(minPrice, item[1]);
            maxFactor = Math.max(maxFactor, item[0]);
        }

        // Frequency of each factor
        int[] freq = new int[maxFactor + 1];
        for (int[] item : items) {
            freq[item[0]]++;
        }

        // multCount[f] = total items whose factor is a multiple of f
        int[] multCount = new int[maxFactor + 1];
        for (int f = 1; f <= maxFactor; f++) {
            if (freq[f] == 0) continue;
            for (int m = f; m <= maxFactor; m += f) {
                multCount[f] += freq[m];
            }
        }

        // Build 2-for-1 bundles where price < 2 * minPrice
        List<long[]> bundles = new ArrayList<>();
        for (int[] item : items) {
            int d = multCount[item[0]] - 1; // exclude the item itself
            if (d > 0 && item[1] < 2 * minPrice) {
                bundles.add(new long[]{item[1], d});
            }
        }

        Collections.sort(bundles, (a, b) -> Long.compare(a[0], b[0]));

        long rem = budget;
        long totalItems = 0;
        long lastBundlePrice = -1;

        for (long[] b : bundles) {
            long price = b[0];
            long count = b[1];
            long take = Math.min(count, rem / price);
            if (take > 0) {
                totalItems += 2 * take;
                rem -= take * price;
                lastBundlePrice = price;
            }
            if (take < count) {
                break;
            }
        }

        long best = totalItems + (rem / minPrice);

        if (lastBundlePrice != -1) {
            long altItems = (totalItems - 2) + ((rem + lastBundlePrice) / minPrice);
            best = Math.max(best, altItems);
        }

        return (int) best;
    }
}