package model;

import java.util.*;

/**
 * SortingSearchingUtils
 * - mergeSortByLastName : Merge Sort implementation (stable, O(n log n), O(n) extra space)
 * - binarySearchById     : Binary Search (requires sorted-by-ID list) O(log n)
 *
 * These methods are implemented for academic demonstration and integrated into MemberManager.
 */
public class SortingSearchingUtils {

    // PUBLIC: merge sort wrapper (returns a new sorted list)
    public static List<Member> mergeSortByLastName(List<Member> members) {
        if (members == null) return Collections.emptyList();
        if (members.size() <= 1) return new ArrayList<>(members);

        return mergeSort(new ArrayList<>(members));
    }

    // PRIVATE: actual recursive merge sort working on ArrayList
    private static List<Member> mergeSort(List<Member> list) {
        int n = list.size();
        if (n <= 1) return list;

        int mid = n / 2;
        List<Member> left = mergeSort(new ArrayList<>(list.subList(0, mid)));
        List<Member> right = mergeSort(new ArrayList<>(list.subList(mid, n)));
        return merge(left, right);
    }

    private static List<Member> merge(List<Member> left, List<Member> right) {
        List<Member> merged = new ArrayList<>(left.size() + right.size());
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            String lName = left.get(i).getLastName();
            String rName = right.get(j).getLastName();
            if (lName == null) lName = "";
            if (rName == null) rName = "";
            if (lName.compareToIgnoreCase(rName) <= 0) {
                merged.add(left.get(i++));
            } else {
                merged.add(right.get(j++));
            }
        }
        while (i < left.size()) merged.add(left.get(i++));
        while (j < right.size()) merged.add(right.get(j++));
        return merged;
    }

    /**
     * Binary search for Member by ID.
     * This method sorts a copy of the list by ID (case-insensitive), then performs binary search.
     * Returns the Member if found, otherwise null.
     */
    public static Member binarySearchById(List<Member> members, String targetId) {
        if (members == null || targetId == null) return null;
        List<Member> sorted = new ArrayList<>(members);
        sorted.sort(Comparator.comparing(Member::getId, String.CASE_INSENSITIVE_ORDER));

        int low = 0, high = sorted.size() - 1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            Member midMember = sorted.get(mid);
            String midId = midMember.getId();
            int cmp = targetId.compareToIgnoreCase(midId);
            if (cmp == 0) return midMember;
            if (cmp < 0) high = mid - 1;
            else low = mid + 1;
        }
        return null;
    }
}
