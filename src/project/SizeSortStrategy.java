package project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * Strategy for sorting properties by size.
 */
public class SizeSortStrategy implements SortStrategy {
    @Override
    public ArrayList<Property> sort(ArrayList<Property> properties, boolean ascending) {
        ArrayList<Property> copy = new ArrayList<>(properties);
        Comparator<Property> comparator = Comparator.comparingDouble(Property::getSize);
        if (!ascending) {
            comparator = comparator.reversed();
        }
        Collections.sort(copy, comparator);
        return copy;
    }
}