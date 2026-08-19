package project;

/**
 * Factory for creating Farm objects using the Factory pattern.
 */
public class FarmCreator extends PropertyCreator {
    private final String name;
    private final double size;
    private final boolean hasFarmhouse;
    private final int barns;

    public FarmCreator(String name, double size, boolean hasFarmhouse, int barns) {
        this.name = name;
        this.size = size;
        this.hasFarmhouse = hasFarmhouse;
        this.barns = barns;
    }

    @Override
    public Property createProperty() {
        return new Farm(name, size, hasFarmhouse, barns);
    }
}