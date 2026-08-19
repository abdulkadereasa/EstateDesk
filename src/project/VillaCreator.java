package project;

/**
 * Factory for creating Villa objects using the Factory pattern.
 */
public class VillaCreator extends PropertyCreator {
    private final String name;
    private final double size;
    private final int bedrooms;
    private final int bathrooms;
    private final int floors;
    private final int livingRooms;
    private final int kitchens;

    public VillaCreator(String name, double size, int bedrooms, int bathrooms, int floors, int livingRooms, int kitchens) {
        this.name = name;
        this.size = size;
        this.bedrooms = bedrooms;
        this.bathrooms = bathrooms;
        this.floors = floors;
        this.livingRooms = livingRooms;
        this.kitchens = kitchens;
    }

    @Override
    public Property createProperty() {
        return new Villa(name, size, bedrooms, bathrooms, floors, livingRooms, kitchens);
    }
}