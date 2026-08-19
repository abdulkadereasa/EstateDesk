package project;

import java.util.ArrayList;

/**
 * Main class for testing the Real Estate Manager system via console.
 */
public class Main {
    private static void printList(String title, ArrayList<Property> list) {
        System.out.println("\n" + title);
        if (list.isEmpty()) {
            System.out.println("  (Empty list)");
            return;
        }
        for (Property property : list) {
            System.out.println("  " + property);
        }
    }

    public static void main(String[] args) {
        Manager manager = new Manager();

        // Add sample properties
        Property p1 = new CommercialCreator("TheThistlesCentre", 20, 1, 6).createProperty();
        p1.setPrice(2000);
        p1.setRent(true);
        manager.addProperty(p1);

        Property p2 = new HouseCreator("StNinians", 120, 4, 2, 1, 1).createProperty();
        p2.setPrice(80000);
        manager.addProperty(p2);

        Property p3 = new CommercialCreator("KingsPark", 30, 2, 10).createProperty();
        p3.setPrice(100000);
        manager.addProperty(p3);

        Property p4 = new HouseCreator("AllanvaleRoad", 148, 1, 1, 1, 1).createProperty();
        p4.setPrice(500);
        p4.setRent(true);
        manager.addProperty(p4);

        Property p5 = new HouseCreator("Barton", 100, 2, 1, 2, 2).createProperty();
        p5.setPrice(650);
        p5.setRent(true);
        manager.addProperty(p5);

        Property p6 = new ApartmentCreator("HermitageRoad", 65, 2, 1).createProperty();
        p6.setPrice(850);
        p6.setRent(true);
        manager.addProperty(p6);

        Property p7 = new ApartmentCreator("HendersonSt", 75, 3, 1).createProperty();
        p7.setPrice(105000);
        manager.addProperty(p7);

        Property p8 = new FarmCreator("McMarne", 15000, true, 1).createProperty();
        p8.setPrice(150000);
        manager.addProperty(p8);

        Property p9 = new FarmCreator("Farlane", 20000, true, 2).createProperty();
        p9.setPrice(200000);
        manager.addProperty(p9);

        Property p10 = new VillaCreator("Venice", 850, 7, 5, 3, 2, 2).createProperty();
        p10.setPrice(500000);
        manager.addProperty(p10);

        Property p11 = new VillaCreator("Bisho", 600, 5, 3, 2, 1, 1).createProperty();
        p11.setPrice(300000);
        manager.addProperty(p11);

        // Tests
        System.out.println("========================================");
        System.out.println("REAL ESTATE MANAGER - Console Testing");
        System.out.println("========================================");

        printList("-- Property List --", new ArrayList<>(manager.getAllProperties()));

        System.out.println("\n-- Property Tree Structure --");
        manager.describePropertyTree();

        System.out.println("\n-- In Order Traversal --");
        System.out.println(manager.inWalk());

        System.out.println("\n-- Search By Name --");
        Property found = manager.find("Barton");
        System.out.println("Found: " + (found != null ? found.getSummary() : "Not found"));

        Property missing = manager.find("Murray");
        System.out.println("Missing: " + (missing != null ? missing.getSummary() : "Not found"));

        printList("-- Sort By Price (Descending) --", manager.sortProperties(new PriceSortStrategy(), false));

        printList("-- Sort By Size (Ascending) --", manager.sortProperties(new SizeSortStrategy(), true));

        System.out.println("\n-- Binary Search By Size (65 sqm) --");
        Property sizeSearch = manager.binarySearchBySize(65);
        System.out.println(sizeSearch != null ? "Found: " + sizeSearch.getSummary() : "Not found");

        System.out.println("\n-- Interest Counter Demo --");
        Property sample = manager.find("Barton");
        if (sample != null) {
            System.out.println("Before: " + sample.getInterested() + " interested");
            boolean added = sample.addInterested(3);
            System.out.println("Add 3 interested: " + (added ? "Success" : "Failed"));
            System.out.println("After: " + sample.getInterested() + " interested");
        }

        System.out.println("\n-- Statistics --");
        System.out.println(manager.getStatistics().getSummary());

        System.out.println("\n========================================");
        System.out.println("Tests Complete!");
        System.out.println("========================================");
    }
}