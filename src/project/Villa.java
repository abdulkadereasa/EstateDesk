package project;

/**
 * Represents a luxury villa property.
 */
public class Villa extends Property {
    private int numBedrooms;
    private int numBathrooms;
    private int numFloors;
    private int numLivingRoom;
    private int numKitchens;

    public Villa(String name, double size, int bedrooms, int bathrooms, int floors, int livingRooms, int kitchens) {
        super(name, size);
        this.numBedrooms = Math.max(0, bedrooms);
        this.numBathrooms = Math.max(0, bathrooms);
        this.numFloors = Math.max(1, floors);
        this.numLivingRoom = Math.max(0, livingRooms);
        this.numKitchens = Math.max(1, kitchens);
    }

    public int getNumBedrooms() { return numBedrooms; }
    public void setNumBedrooms(int numBedrooms) { this.numBedrooms = Math.max(0, numBedrooms); }

    public int getNumBathrooms() { return numBathrooms; }
    public void setNumBathrooms(int numBathrooms) { this.numBathrooms = Math.max(0, numBathrooms); }

    public int getNumFloors() { return numFloors; }
    public void setNumFloors(int numFloors) { this.numFloors = Math.max(1, numFloors); }

    public int getNumLivingRoom() { return numLivingRoom; }
    public void setNumLivingRoom(int numLivingRoom) { this.numLivingRoom = Math.max(0, numLivingRoom); }

    public int getNumKitchens() { return numKitchens; }
    public void setNumKitchens(int numKitchens) { this.numKitchens = Math.max(1, numKitchens); }

    @Override
    public String getType() {
        return "Villa";
    }

    @Override
    public String toString() {
        return baseDetails() + String.format(" | Bedrooms: %d | Bathrooms: %d | Living Rooms: %d | Floors: %d | Kitchens: %d | Interested: %d/%d",
                numBedrooms, numBathrooms, numLivingRoom, numFloors, numKitchens, interested, maxInterested);
    }
}