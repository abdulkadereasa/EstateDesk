package project;

import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.stream.Collectors;

/**
 * Manager class for handling all real estate operations.
 * Maintains a list and binary tree of properties for efficient management.
 */
public class Manager {
    private final ArrayList<Property> propertyList;
    private final BinaryTree btree;

    public Manager() {
        propertyList = new ArrayList<>();
        btree = new BinaryTree();
    }

    /**
     * Clears all properties from the manager.
     */
    public void clear() {
        propertyList.clear();
        btree.clear();
    }

    /**
     * Adds a property to the manager.
     */
    public void addProperty(Property property) {
        if (property == null) {
            throw new IllegalArgumentException("Property cannot be null");
        }
        // Check for duplicate names
        if (find(property.getName()) != null) {
            throw new IllegalArgumentException("A property with name '" + property.getName() + "' already exists");
        }
        propertyList.add(property);
        btree.addNode(property);
    }

    /**
     * Adds a property using a creator.
     */
    public void addProperty(PropertyCreator creator) {
        if (creator == null) {
            throw new IllegalArgumentException("Creator cannot be null");
        }
        addProperty(creator.createProperty());
    }

    /**
     * Describes all properties in the list.
     */
    public void describePropertyList() {
        if (propertyList.isEmpty()) {
            System.out.println("No properties in the list.");
            return;
        }
        for (Property property : propertyList) {
            System.out.println(property);
        }
    }

    /**
     * Describes the property tree structure.
     */
    public void describePropertyTree() {
        btree.printTree();
    }

    /**
     * Returns in-order traversal of the tree.
     */
    public String inWalk() {
        return btree.inOrderTraversal();
    }

    /**
     * Finds a property by name.
     */
    public Property find(String name) {
        return btree.find(name);
    }

    /**
     * Sorts properties using the given strategy.
     */
    public ArrayList<Property> sortProperties(SortStrategy strategy, boolean ascending) {
        if (strategy == null) {
            throw new IllegalArgumentException("Strategy cannot be null");
        }
        return strategy.sort(propertyList, ascending);
    }

    /**
     * Binary search for a property by size.
     */
    public Property binarySearchBySize(double size) {
        ArrayList<Property> sorted = sortProperties(new SizeSortStrategy(), true);
        int low = 0;
        int high = sorted.size() - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            double current = sorted.get(mid).getSize();

            if (Double.compare(current, size) == 0) {
                return sorted.get(mid);
            }
            if (current < size) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return null;
    }

    /**
     * Returns all properties as a new list.
     */
    public List<Property> getAllProperties() {
        return new ArrayList<>(propertyList);
    }

    /**
     * Delete a property by name. Removes it from both list and tree.
     * Returns the removed Property object (for undo support), or null if not found.
     */
    public synchronized Property deleteProperty(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }

        // Find the object in the list first
        Property toRemove = null;
        for (Property p : propertyList) {
            if (p.getName().equals(name)) {
                toRemove = p;
                break;
            }
        }
        if (toRemove == null) {
            return null;
        }

        // Remove from tree
        boolean removedFromTree = btree.delete(name);
        if (!removedFromTree) {
            return null;
        }

        // Remove from list
        Iterator<Property> it = propertyList.iterator();
        while (it.hasNext()) {
            Property p = it.next();
            if (p == toRemove) {
                it.remove();
                break;
            }
        }

        return toRemove;
    }

    /**
     * Restore a previously removed property.
     * Throws IllegalArgumentException if a property with same name already exists.
     */
    public synchronized void restoreProperty(Property property) {
        if (property == null) {
            return;
        }
        if (find(property.getName()) != null) {
            throw new IllegalArgumentException("A property with this name already exists: " + property.getName());
        }
        propertyList.add(property);
        btree.addNode(property);
    }

    /**
     * Search with additional filters.
     *
     * @param minPrice Minimum price (null for no limit)
     * @param maxPrice Maximum price (null for no limit)
     * @param type Property type or "All" (null for no filter)
     * @param rentFilter "All", "Rent", or "Sale" (null for no filter)
     * @return Filtered list of properties
     */
    public List<Property> searchByCriteria(Double minPrice, Double maxPrice, String type, String rentFilter) {
        return propertyList.stream()
                .filter(p -> minPrice == null || p.getPrice() >= minPrice)
                .filter(p -> maxPrice == null || p.getPrice() <= maxPrice)
                .filter(p -> type == null || "All".equalsIgnoreCase(type) || type.equalsIgnoreCase(p.getType()))
                .filter(p -> rentFilter == null || "All".equalsIgnoreCase(rentFilter) ||
                        ("Rent".equalsIgnoreCase(rentFilter) && p.isRent()) ||
                        ("Sale".equalsIgnoreCase(rentFilter) && !p.isRent()))
                .collect(Collectors.toList());
    }

    /**
     * Gets statistics about properties.
     */
    public PropertyStatistics getStatistics() {
        return new PropertyStatistics(propertyList);
    }
}