package com.example.imagerecognitionapp.data;

/**
 * One record from the object information database: a plant, flower or building.
 * Fields follow the admin record form (category, names, description, location,
 * facts, reference image, Learn More link and model class label).
 */
public class GardenObject {

    public final String id;
    /** Class label the model outputs for this object. */
    public final String label;
    /** e.g. Plant, Flower, Building */
    public final String category;
    public final String name;
    public final String scientificName;
    public final String description;
    public final String location;
    public final String facts;
    /** Path inside assets/, or empty if there is no reference image yet. */
    public final String referenceImage;
    /** Credit shown under the reference image, e.g. photographer and licence. */
    public final String referenceCredit;
    public final String learnMoreUrl;

    public GardenObject(String id, String label, String category, String name,
                        String scientificName, String description, String location,
                        String facts, String referenceImage, String referenceCredit,
                        String learnMoreUrl) {
        this.id = id;
        this.label = label;
        this.category = category;
        this.name = name;
        this.scientificName = scientificName;
        this.description = description;
        this.location = location;
        this.facts = facts;
        this.referenceImage = referenceImage;
        this.referenceCredit = referenceCredit;
        this.learnMoreUrl = learnMoreUrl;
    }
}
