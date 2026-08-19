package project;

/**
 * Represents a farm property.
 */
public class Farm extends Property {
    private boolean hasFarmhouse;
    private int numberOfBarns;

    public Farm(String name, double size, boolean hasFarmhouse, int numberOfBarns) {
        super(name, size);
        this.hasFarmhouse = hasFarmhouse;
        this.numberOfBarns = Math.max(0, numberOfBarns);
    }

    public boolean hasFarmhouse() { return hasFarmhouse; }
    public void setHasFarmhouse(boolean hasFarmhouse) { this.hasFarmhouse = hasFarmhouse; }

    public int getNumberOfBarns() { return numberOfBarns; }
    public void setNumberOfBarns(int numberOfBarns) { this.numberOfBarns = Math.max(0, numberOfBarns); }

    @Override
    public String getType() {
        return "Farm";
    }

    @Override
    public String toString() {
        return baseDetails() + String.format(" | Has Farmhouse: %s | Barns: %d | Interested: %d/%d",
                (hasFarmhouse ? "Yes" : "No"), numberOfBarns, interested, maxInterested);
    }
}