package project;

/**
 * Factory for creating Commercial objects using the Factory pattern.
 */
public class CommercialCreator extends PropertyCreator {
    private final String name;
    private final double size;
    private final int rooms;
    private final double faceLength;

    public CommercialCreator(String name, double size, int rooms, double faceLength) {
        this.name = name;
        this.size = size;
        this.rooms = rooms;
        this.faceLength = faceLength;
    }

    @Override
    public Property createProperty() {
        return new Commercial(name, size, rooms, faceLength);
    }
}