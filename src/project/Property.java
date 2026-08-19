package project;

/**
 * Abstract base class for all property types.
 * Implements comparable by property name and provides common property management functionality.
 */
public abstract class Property implements Comparable<Property>, java.io.Serializable {
    private static final long serialVersionUID = 1L;
    protected String name;
    protected double size;
    protected double price;
    protected boolean rent;            // true = available for rent, false = for sale
    protected int interested;          // number of customers interested
    protected int maxInterested;       // maximum allowed interested customers
    protected int yearsSinceLastSale;
    protected boolean onMarket;        // whether the property is currently on the market
    protected String address;
    protected String description;
    protected String imagePath;
    protected boolean favorite;

    /**
     * Default constructor initializes all fields to default values.
     */
    public Property() {
        this.name = "?";
        this.size = 0.0;
        this.price = 0.0;
        this.interested = 0;
        this.maxInterested = 10;
        this.rent = false;
        this.yearsSinceLastSale = -1;
        this.onMarket = false;
        this.address = "";
        this.description = "";
        this.imagePath = "";
        this.favorite = false;
    }

    /**
     * Constructor with name and size.
     */
    public Property(String name, double size) {
        this();
        this.name = name != null ? name : "?";
        this.size = size >= 0 ? size : 0.0;
    }

    /**
     * Constructor with name, size, and price.
     */
    public Property(String name, double size, double price) {
        this(name, size);
        this.price = price >= 0 ? price : 0.0;
    }

    // --- Basic property accessors ---

    public String getName() {
        return name;
    }

    public double getSize() {
        return size;
    }

    public double getPrice() {
        return price;
    }

    /**
     * Sets the name with validation.
     */
    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name.trim();
        }
    }

    /**
     * Sets the size with validation (must be non-negative).
     */
    public void setSize(double size) {
        if (size >= 0) {
            this.size = size;
        }
    }

    /**
     * Sets the price with validation (must be non-negative).
     */
    public void setPrice(double price) {
        if (price >= 0) {
            this.price = price;
        }
    }

    public String getAddress() { return address == null ? "" : address; }
    public void setAddress(String address) { this.address = address == null ? "" : address.trim(); }
    public String getDescription() { return description == null ? "" : description; }
    public void setDescription(String description) { this.description = description == null ? "" : description.trim(); }
    public String getImagePath() { return imagePath == null ? "" : imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath == null ? "" : imagePath.trim(); }
    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    // Rent flag

    /**
     * Returns true if the property is for rent.
     */
    public boolean isRent() {
        return this.rent;
    }

    /**
     * Sets whether the property is for rent.
     */
    public void setRent(boolean rent) {
        this.rent = rent;
    }

    // Interested customers handling

    /**
     * Attempts to add the given number of interested customers.
     * Returns true if successfully added; false if adding would exceed maxInterested
     * or if the argument is non-positive.
     */
    public boolean addInterested(int inter) {
        if (inter <= 0) return false;
        int potential = this.interested + inter;
        if (potential > this.maxInterested) {
            return false;
        }
        this.interested = potential;
        return true;
    }

    /**
     * Sets the number of interested customers directly.
     * Clamps value to be between 0 and maxInterested.
     */
    public void setInterested(int count) {
        if (count < 0) {
            this.interested = 0;
        } else if (count > this.maxInterested) {
            this.interested = this.maxInterested;
        } else {
            this.interested = count;
        }
    }

    /**
     * Removes interested customers.
     */
    public boolean removeInterested(int count) {
        if (count <= 0) return false;
        int newCount = this.interested - count;
        if (newCount < 0) return false;
        this.interested = newCount;
        return true;
    }

    public int getInterested() {
        return this.interested;
    }

    /**
     * Allows configuring the maximum number of interested customers.
     */
    public void setMaxInterested(int maxInterested) {
        if (maxInterested >= 0) {
            this.maxInterested = maxInterested;
            if (this.interested > this.maxInterested) {
                this.interested = this.maxInterested;
            }
        }
    }

    public int getMaxInterested() {
        return this.maxInterested;
    }

    // Years since last sale

    public void setYearsSinceLastSale(int yrs) {
        if (yrs >= -1) {
            this.yearsSinceLastSale = yrs;
        }
    }

    public int getYearsSinceLastSale() {
        return this.yearsSinceLastSale;
    }

    // Market status

    public boolean isOnMarket() {
        return this.onMarket;
    }

    public void putOnMarket() {
        this.onMarket = true;
    }

    public void takeOffMarket() {
        this.onMarket = false;
    }

    /**
     * Subclasses must provide a type label.
     */
    public abstract String getType();

    @Override
    public int compareTo(Property other) {
        if (other == null) return 1;
        return this.name.compareTo(other.name);
    }

    /**
     * Returns base property details as a formatted string.
     */
    protected String baseDetails() {
        return String.format("%s - %s | Size: %.2f sqm | Price: $%.2f | %s",
                getType(), name, size, price, (rent ? "For Rent" : "For Sale"));
    }

    @Override
    public String toString() {
        return String.format("%s | Interested: %d/%d | On Market: %s",
                baseDetails(), interested, maxInterested, (onMarket ? "Yes" : "No"));
    }

    /**
     * Returns a brief one-line summary of the property.
     */
    public String getSummary() {
        return String.format("%s (%s) - $%.2f", name, getType(), price);
    }
}