import java.util.*;

public class HandEvaluator {

    public static final String[] HAND_NAMES = {
        "High Card", "One Pair", "Two Pair", "Three of a Kind",
        "Straight", "Flush", "Full House", "Four of a Kind",
        "Straight Flush", "Royal Flush"
    };

    /**
     * Scores a set of 5–7 cards. Higher = better hand.
     * Returns int in range 0..9_999_999.
     */
    public static int score(List<Card> cards) {
        int[] ranks = cards.stream().mapToInt(c -> c.rank).toArray();
        int[] suits = cards.stream().mapToInt(c -> c.suit).toArray();

        Map<Integer,Integer> rankCount = new HashMap<>();
        Map<Integer,Integer> suitCount = new HashMap<>();
        for (int r : ranks) rankCount.merge(r, 1, Integer::sum);
        for (int s : suits) suitCount.merge(s, 1, Integer::sum);

        int[] sortedRanks = Arrays.stream(ranks).boxed()
            .sorted(Collections.reverseOrder()).mapToInt(i -> i).toArray();

        boolean flush  = suitCount.values().stream().anyMatch(v -> v >= 5);
        boolean straight = hasStraight(ranks);

        List<Integer> counts = new ArrayList<>(rankCount.values());
        counts.sort(Collections.reverseOrder());

        int high = sortedRanks[0];

        if (flush && straight) {
            if (high == 12 && hasStraightFrom(ranks, 8)) return 9_000_000 + high;
            return 8_000_000 + high;
        }
        if (counts.get(0) == 4) return 7_000_000 + high;
        if (counts.get(0) == 3 && counts.size() > 1 && counts.get(1) == 2) return 6_000_000 + high;
        if (flush)    return 5_000_000 + high;
        if (straight) return 4_000_000 + high;
        if (counts.get(0) == 3) return 3_000_000 + high;
        if (counts.get(0) == 2 && counts.size() > 1 && counts.get(1) == 2) return 2_000_000 + high;
        if (counts.get(0) == 2) return 1_000_000 + high;
        return high;
    }

    public static String name(int score) {
        if (score >= 9_000_000) return "Royal Flush";
        if (score >= 8_000_000) return "Straight Flush";
        if (score >= 7_000_000) return "Four of a Kind";
        if (score >= 6_000_000) return "Full House";
        if (score >= 5_000_000) return "Flush";
        if (score >= 4_000_000) return "Straight";
        if (score >= 3_000_000) return "Three of a Kind";
        if (score >= 2_000_000) return "Two Pair";
        if (score >= 1_000_000) return "One Pair";
        return "High Card";
    }

    private static boolean hasStraight(int[] ranks) {
        Set<Integer> set = new HashSet<>();
        for (int r : ranks) set.add(r);
        List<Integer> u = new ArrayList<>(set);
        Collections.sort(u);
        for (int i = 0; i <= u.size() - 5; i++)
            if (u.get(i + 4) - u.get(i) == 4) return true;
        // Wheel: A-2-3-4-5
        if (set.contains(12) && set.contains(0) && set.contains(1)
                && set.contains(2) && set.contains(3)) return true;
        return false;
    }

    private static boolean hasStraightFrom(int[] ranks, int top) {
        Set<Integer> set = new HashSet<>();
        for (int r : ranks) set.add(r);
        for (int i = top; i >= top - 4; i--)
            if (!set.contains(i)) return false;
        return true;
    }
}
