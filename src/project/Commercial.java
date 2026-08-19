package project;

/**
 * Represents a commercial property.
 */
public class Commercial extends Property {
    private int rooms;
    private double faceLength;

    public Commercial(String name, double size, int rooms, double faceLength) {
        super(name, size);
        this.rooms = Math.max(0, rooms);
        this.faceLength = Math.max(0, faceLength);
    }

    public int getRooms() { return rooms; }
    public void setRooms(int rooms) { this.rooms = Math.max(0, rooms); }

    public double getFaceLength() { return faceLength; }
    public void setFaceLength(double faceLength) { this.faceLength = Math.max(0, faceLength); }

    @Override
    public String getType() {
        return "Commercial";
    }

    @Override
    public String toString() {
        return baseDetails() + String.format(" | Rooms: %d | Facade Length: %.2f m | Interested: %d/%d",
                rooms, faceLength, interested, maxInterested);
    }
}