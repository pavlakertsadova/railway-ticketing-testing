package softwaretesting.reqlint;

/**
 * A violation of one checklist item.
 *
 * @param requirementId the requirement concerned, or {@code null} for the whole document
 */
public record Finding(String check, String requirementId, String message) {}
