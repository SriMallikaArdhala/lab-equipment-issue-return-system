package com.codegnan.app.javalabequipmentsysapp.entity;

public class Equipment {

    // Array of fixed categories
    private static final String[] CATEGORIES = {
            "Electronics", "Physics", "Tools", "Other"
    };

    // One Equipment object = one physical item
    private int id;
    private String name;
    private String assetTag;
    private String category;

    public Equipment(int id, String name, String assetTag, String category) {
        this.id = id;
        this.name = name;
        this.assetTag = assetTag;
        this.category = category;
    }

    // Returns a copy (clone) so outside code cannot change our array
    public static String[] getCategories() {
        return CATEGORIES.clone();
    }

    // Check that a category is one of the 4 allowed values
    public static boolean isValidCategory(String category) {
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(category)) {
                return true;
            }
        }
        return false;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAssetTag() {
        return assetTag;
    }

    public String getCategory() {
        return category;
    }

    public void showDetails() {
        System.out.println("Equipment ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Asset Tag: " + assetTag);
        System.out.println("Category: " + category);
    }
}