package activity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// finds the max weight of non-overlapping activities using dp
public class WeightedActivitySelector {

    public long solve(List<Activity> activities) {
        // nothing to pick if the input list is empty
        if (activities == null || activities.isEmpty()) {
            return 0L;
        }

        // sort activities by finish time so earlier ones come first
        List<Activity> sorted = new ArrayList<>(activities);
        Collections.sort(sorted);

        // dp[i] holds the best total weight using activities 0..i
        int n = sorted.size();
        long[] dp = new long[n];
        dp[0] = Math.max(0L, sorted.get(0).getWeight());

        // for each activity, pick the better of skipping it or taking it + best compatible prefix
        for (int i = 1; i < n; i++) {
            long includeWeight = sorted.get(i).getWeight();
            int prev = findLastCompatible(sorted, i);
            if (prev != -1) {
                includeWeight += dp[prev];
            }
            dp[i] = Math.max(dp[i - 1], includeWeight);
        }
        return dp[n - 1];
    }

    // binary search for the last activity before index with finish <= current start
    private int findLastCompatible(List<Activity> sorted, int index) {
        int targetStart = sorted.get(index).getStart();
        int low = 0;
        int high = index - 1;
        int result = -1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (sorted.get(mid).getFinish() <= targetStart) {
                // mid works, save it and check right half for a later one
                result = mid;
                low = mid + 1;
            } else {
                // mid overlaps, search left half
                high = mid - 1;
            }
        }
        return result;
    }
}
