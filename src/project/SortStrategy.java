package project;

import java.util.ArrayList;

/**
 * Strategy interface for sorting properties.
 * Allows different sorting algorithms to be used interchangeably.
 */
public interface SortStrategy {
    /**
     * Sorts the given list of properties.
     * @param properties The list to sort
     * @param ascending True for ascending, false for descending
     * @return A new sorted list
     */
    ArrayList<Property> sort(ArrayList<Property> properties, boolean ascending);
}