package com.example.myapplication.ui.favourite;

public class FavouriteItem {
    private final String id;
    private final String nameSchool;
    private final String location;
    private final String imageSchool;

    public FavouriteItem(String id, String nameSchool, String location, String imageSchool) {
        this.id = id;
        this.nameSchool = nameSchool;
        this.location = location;
        this.imageSchool = imageSchool;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return nameSchool;
    }

    public String getDescription() {
        return location;
    }

    public String getImageUrl() {
        return imageSchool;
    }
}
