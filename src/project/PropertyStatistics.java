package project;

import java.util.List;

/**
 * Provides statistics about properties.
 */
public class PropertyStatistics {
    private final List<Property> properties;

    public PropertyStatistics(List<Property> properties) {
        this.properties = properties;
    }

    public int getTotalProperties() {
        return properties.size();
    }

    public double getAveragePrice() {
        if (properties.isEmpty()) return 0;
        return properties.stream()
                .mapToDouble(Property::getPrice)
                .average()
                .orElse(0);
    }

    public double getAverageSize() {
        if (properties.isEmpty()) return 0;
        return properties.stream()
                .mapToDouble(Property::getSize)
                .average()
                .orElse(0);
    }

    public double getMaxPrice() {
        return properties.stream()
                .mapToDouble(Property::getPrice)
                .max()
                .orElse(0);
    }

    public double getMinPrice() {
        return properties.stream()
                .mapToDouble(Property::getPrice)
                .min()
                .orElse(0);
    }

    public long getRentCount() {
        return properties.stream()
                .filter(Property::isRent)
                .count();
    }

    public long getSaleCount() {
        return properties.stream()
                .filter(p -> !p.isRent())
                .count();
    }

    public String getSummary() {
        return String.format(
                "=== Property Statistics ===\n" +
                "Total Properties: %d\n" +
                "For Rent: %d | For Sale: %d\n" +
                "Price Range: $%.2f - $%.2f\n" +
                "Average Price: $%.2f\n" +
                "Average Size: %.2f sqm",
                getTotalProperties(),
                getRentCount(), getSaleCount(),
                getMinPrice(), getMaxPrice(),
                getAveragePrice(),
                getAverageSize()
        );
    }
}