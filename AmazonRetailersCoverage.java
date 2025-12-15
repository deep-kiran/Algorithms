import java.util.*;

/**
 * Problem (from screenshot):
 * - Retailer i is at (xi, yi) and can deliver to all points (x, y) in the axis-aligned rectangle
 *   with corners (0,0), (xi,0), (0,yi), (xi,yi) (inclusive boundaries).
 * - For each request point (a,b), return how many retailers can deliver to (a,b).
 *
 * Condition (assuming standard interpretation where xi, yi, a, b are non-negative):
 * (a,b) is covered by retailer (xi,yi) iff a <= xi AND b <= yi.
 *
 * Efficient solution:
 * Offline dominance counting for many queries: count points with x>=a and y>=b.
 * Sort retailers by x descending, sort queries by a descending, add retailers with x>=a into a Fenwick tree on y,
 * answer each query as (#added retailers with y>=b) = addedCount - prefixCount(<b).
 */
public class AmazonRetailersCoverage {

    public static int[] countRetailers(int[][] retailers, int[][] requests) {
        int n = retailers == null ? 0 : retailers.length;
        int q = requests == null ? 0 : requests.length;
        int[] ans = new int[q];
        if (q == 0) return ans;
        if (n == 0) return ans;

        // Coordinate compress all y's from retailers (Fenwick only needs retailer y's).
        int[] ys = new int[n];
        for (int i = 0; i < n; i++) ys[i] = retailers[i][1];
        Arrays.sort(ys);
        ys = unique(ys);

        // Sort retailer indices by x descending.
        Integer[] ridx = new Integer[n];
        for (int i = 0; i < n; i++) ridx[i] = i;
        Arrays.sort(ridx, (i, j) -> Integer.compare(retailers[j][0], retailers[i][0]));

        // Build queries with original index, sort by a descending.
        Query[] qs = new Query[q];
        for (int i = 0; i < q; i++) qs[i] = new Query(requests[i][0], requests[i][1], i);
        Arrays.sort(qs, (u, v) -> Integer.compare(v.a, u.a));

        Fenwick fenwick = new Fenwick(ys.length);
        int added = 0;
        int rp = 0; // pointer into sorted retailers

        for (Query qu : qs) {
            int a = qu.a;
            int b = qu.b;

            // Add all retailers with x >= a.
            while (rp < n && retailers[ridx[rp]][0] >= a) {
                int y = retailers[ridx[rp]][1];
                int yPos = lowerBound(ys, y) + 1; // Fenwick 1-based
                fenwick.add(yPos, 1);
                added++;
                rp++;
            }

            // Count added retailers with y >= b.
            // Those with y < b are prefix up to (lowerBound(b) - 1).
            int firstGE = lowerBound(ys, b); // 0..m
            int lessThanB = fenwick.sum(firstGE); // because sum expects count of indices <= firstGE
            ans[qu.idx] = added - lessThanB;
        }

        return ans;
    }

    private static final class Query {
        final int a;
        final int b;
        final int idx;
        Query(int a, int b, int idx) { this.a = a; this.b = b; this.idx = idx; }
    }

    private static final class Fenwick {
        private final int[] bit;
        Fenwick(int n) { bit = new int[n + 1]; }
        void add(int i, int delta) {
            for (int x = i; x < bit.length; x += x & -x) bit[x] += delta;
        }
        int sum(int i) { // sum of [1..i]
            int s = 0;
            for (int x = i; x > 0; x -= x & -x) s += bit[x];
            return s;
        }
    }

    // lower_bound: first index >= target in sorted array (0..len)
    private static int lowerBound(int[] arr, int target) {
        int lo = 0, hi = arr.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (arr[mid] < target) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    private static int[] unique(int[] sorted) {
        if (sorted.length == 0) return sorted;
        int w = 1;
        for (int i = 1; i < sorted.length; i++) {
            if (sorted[i] != sorted[w - 1]) sorted[w++] = sorted[i];
        }
        return Arrays.copyOf(sorted, w);
    }

    // Small runnable demo (optional).
    public static void main(String[] args) {
        // Example in screenshot appears like retailers = [[1,2],[2,3],[1,5]], requests = [[1,1],[1,4]]
        int[][] retailers = { {1,2}, {2,3}, {1,5} };
        int[][] requests  = { {1,1}, {1,4} };
        System.out.println(Arrays.toString(countRetailers(retailers, requests))); // expected [3, 1]
    }
}

