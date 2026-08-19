package project;

/**
 * Factory for creating House objects using the Factory pattern.
 */
public class HouseCreator extends PropertyCreator {
    private final String name;
    private final double size;
    private final int bedrooms;
    private final int bathrooms;
    private final int floors;
    private final int livingRooms;

    public HouseCreator(String name, double size, int bedrooms, int bathrooms, int floors, int livingRooms) {
        this.name = name;
        this.size = size;
        this.bedrooms = bedrooms;
        this.bathrooms = bathrooms;
        this.floors = floors;
        this.livingRooms = livingRooms;
    }

    @Override
    public Property createProperty() {
        return new House(name, size, bedrooms, bathrooms, floors, livingRooms);
    }
}