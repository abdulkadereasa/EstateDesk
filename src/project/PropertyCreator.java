package project;

/**
 * Abstract factory class for creating Property objects.
 * Subclasses implement specific property type creation logic.
 */
public abstract class PropertyCreator {
    /**
     * Creates and returns a new Property instance.
     * @return A new Property object
     */
    public abstract Property createProperty();
}