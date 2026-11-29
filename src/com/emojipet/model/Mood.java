// src/com/emojipet/model/Mood.java
package com.emojipet.model;

public enum Mood {
    HAPPY("happy.png", "%s is happy!"),
    NEUTRAL("neutral.png", "%s is doing okay."),
    HUNGRY("hungry.png", "%s is hungry!"),
    DIRTY("dirty.png", "%s needs a bath!"),
    TIRED("tired.png", "%s is tired!"),
    BORED("bored.png", "%s is bored!"),
    NEEDS_TOILET("toilet.png", "%s needs the toilet!"),
    SLEEPING("sleeping.png", "%s is fast asleep."),
    SICK("sick.png", "%s is sick!"),
    DEAD("dead.png", "%s has passed away.");

    private final String imageFile;
    private final String messageTemplate;

    Mood(String imageFile, String messageTemplate) {
        this.imageFile = imageFile;
        this.messageTemplate = messageTemplate;
    }

    public String getImageFile() { return imageFile; }
    public String getMessage(String petName) { return String.format(messageTemplate, petName); }
}