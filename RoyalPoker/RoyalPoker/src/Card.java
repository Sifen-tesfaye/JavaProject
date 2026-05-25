public class Card {
    public static final String[] RANKS = {"2","3","4","5","6","7","8","9","10","J","Q","K","A"};
    public static final String[] SUITS = {"\u2660","\u2665","\u2666","\u2663"}; // ♠♥♦♣

    public final int rank; // 0–12
    public final int suit; // 0=♠ 1=♥ 2=♦ 3=♣
    public boolean faceUp;

    public Card(int rank, int suit) {
        this.rank = rank;
        this.suit = suit;
        this.faceUp = false;
    }

    public boolean isRed() { return suit == 1 || suit == 2; }

    public String rankStr() { return RANKS[rank]; }
    public String suitStr() { return SUITS[suit]; }

    @Override
    public String toString() { return RANKS[rank] + SUITS[suit]; }
}
