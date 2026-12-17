package softwaretesting.railway;

/** A customer holds at most one rail card (FR-2.8). */
public enum RailCard {
    NONE("No rail card"),
    OVER_60S("Over 60s"),
    FAMILY("Family");

    private final String label;

    RailCard(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
