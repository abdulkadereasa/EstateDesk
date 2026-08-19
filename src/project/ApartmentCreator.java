package project;

/**
 * Factory for creating Apartment objects using the Factory pattern.
 */
public class ApartmentCreator extends PropertyCreator {
    private final String name;
    private final double size;
    private final int bedrooms;
    private final int bathrooms;

    public ApartmentCreator(String name, double size, int bedrooms, int bathrooms) {
        this.name = name;
        this.size = size;
        this.bedrooms = bedrooms;
        this.bathrooms = bathrooms;
    }

    @Override
    public Property createProperty() {
        return new Apartment(name, size, bedrooms, bathrooms);
    }
}