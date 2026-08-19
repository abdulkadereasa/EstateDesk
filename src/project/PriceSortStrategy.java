package project;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * Strategy for sorting properties by price.
 */
public class PriceSortStrategy implements SortStrategy {
    @Override
    public ArrayList<Property> sort(ArrayList<Property> properties, boolean ascending) {
        ArrayList<Property> copy = new ArrayList<>(properties);
        Comparator<Property> comparator = Comparator.comparingDouble(Property::getPrice);
        if (!ascending) {
            comparator = comparator.reversed();
        }
        Collections.sort(copy, comparator);
        return copy;
    }
}