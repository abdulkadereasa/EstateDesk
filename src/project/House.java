package project;

/**
 * Represents a residential house property.
 */
public class House extends Property {
    private int numBedrooms;
    private int numBathrooms;
    private int numFloors;
    private int numLivingRoom;

    public House(String name, double size, int bedrooms, int bathrooms, int floors, int livingRooms) {
        super(name, size);
        this.numBedrooms = Math.max(0, bedrooms);
        this.numBathrooms = Math.max(0, bathrooms);
        this.numFloors = Math.max(1, floors);
        this.numLivingRoom = Math.max(0, livingRooms);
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

    public int getNumFloors() {
        return numFloors;
    }

    public void setNumFloors(int numFloors) {
        this.numFloors = Math.max(1, numFloors);
    }

    public int getNumLivingRoom() {
        return numLivingRoom;
    }

    public void setNumLivingRoom(int numLivingRoom) {
        this.numLivingRoom = Math.max(0, numLivingRoom);
    }

    @Override
    public String getType() {
        return "House";
    }

    @Override
    public String toString() {
        return baseDetails() + String.format(" | Bedrooms: %d | Bathrooms: %d | Living Rooms: %d | Floors: %d | Interested: %d/%d",
                numBedrooms, numBathrooms, numLivingRoom, numFloors, interested, maxInterested);
    }
}