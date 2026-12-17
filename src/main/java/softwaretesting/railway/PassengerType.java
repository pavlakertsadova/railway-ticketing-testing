package softwaretesting.railway;

/** FR-6.1: every ticket is for one of these passenger types. */
public enum PassengerType {
    ADULT("Adult"),
    CHILD("Child under 16"),
    SENIOR("Senior 60+");

    private final String label;

    PassengerType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
