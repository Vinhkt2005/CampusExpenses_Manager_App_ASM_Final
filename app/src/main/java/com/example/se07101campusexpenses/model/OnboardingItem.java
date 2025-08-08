package com.example.se07101campusexpenses.model;

public class OnboardingItem {
    private int imageResource;
    private String title;
    private String description;

    public OnboardingItem() {
    }

    public OnboardingItem(int imageResource, String title, String description) {
        this.imageResource = imageResource;
        this.title = title;
        this.description = description;
    }

    public int getImageResource() {
        return imageResource;
    }

    public void setImageResource(int imageResource) {
        this.imageResource = imageResource;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "OnboardingItem{" +
                "imageResource=" + imageResource +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}