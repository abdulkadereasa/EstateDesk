package project;

/**
 * Represents an apartment property.
 */
public class Apartment extends Property {
    private int numBedrooms;
    private int numBathrooms;

    public Apartment(String name, double size, int bedrooms, int bathrooms) {
        super(name, size);
        this.numBedrooms = Math.max(0, bedrooms);
        this.numBathrooms = Math.max(0, bathrooms);
    }

    public int getNumBedrooms() {
        return numBedrooms;
    }

    public void setNumBedrooms(int numBedrooms) {
        this.numBedrooms = Math.max(0, numBedrooms);
    }

    public int getNumBathrooms() {
        return numBathrooms;
    }

    public void setNumBathrooms(int numBathrooms) {
        this.numBathrooms = Math.max(0, numBathrooms);
    }

    @Override
    public String getType() {
        return "Apartment";
    }

    @Override
    public String toString() {
        return baseDetails() + String.format(" | Bedrooms: %d | Bathrooms: %d | Interested: %d/%d",
                numBedrooms, numBathrooms, interested, maxInterested);
    }
}