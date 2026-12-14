package com.reclaim.model;

import java.time.LocalDateTime;

public class OwnershipProof {
    private int proofId;
    private int itemId;
    private int studentId;
    private String itemColour;
    private String brand;
    private String identifyingDescription;
    private String additionalOwnershipDetails;
    private LocalDateTime submissionDate;

    public OwnershipProof() {
        this.submissionDate = LocalDateTime.now();
    }

    public OwnershipProof(String itemColour, String brand, String identifyingDescription, String additionalOwnershipDetails) {
        this.itemColour = itemColour;
        this.brand = brand;
        this.identifyingDescription = identifyingDescription;
        this.additionalOwnershipDetails = additionalOwnershipDetails;
        this.submissionDate = LocalDateTime.now();
    }

    public OwnershipProof(int proofId, int itemId, int studentId, String itemColour, String brand,
                          String identifyingDescription, String additionalOwnershipDetails) {
        this.proofId = proofId;
        this.itemId = itemId;
        this.studentId = studentId;
        this.itemColour = itemColour;
        this.brand = brand;
        this.identifyingDescription = identifyingDescription;
        this.additionalOwnershipDetails = additionalOwnershipDetails;
        this.submissionDate = LocalDateTime.now();
    }

    public int getProofId() { return proofId; }
    public void setProofId(int proofId) { this.proofId = proofId; }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getItemColour() { return itemColour; }
    public void setItemColour(String itemColour) { this.itemColour = itemColour; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getIdentifyingDescription() { return identifyingDescription; }
    public void setIdentifyingDescription(String identifyingDescription) { this.identifyingDescription = identifyingDescription; }

    public String getAdditionalOwnershipDetails() { return additionalOwnershipDetails; }
    public void setAdditionalOwnershipDetails(String additionalOwnershipDetails) { this.additionalOwnershipDetails = additionalOwnershipDetails; }

    public LocalDateTime getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(LocalDateTime submissionDate) { this.submissionDate = submissionDate; }

    public boolean validateProof() {
        return itemColour != null && !itemColour.trim().isEmpty()
                && identifyingDescription != null && !identifyingDescription.trim().isEmpty();
    }

    public void displayProof() {
        System.out.println("  Colour: " + (itemColour != null ? itemColour : "N/A"));
        System.out.println("  Brand: " + (brand != null ? brand : "N/A"));
        System.out.println("  Identifying Description: " + (identifyingDescription != null ? identifyingDescription : "N/A"));
        System.out.println("  Additional Details: " + (additionalOwnershipDetails != null ? additionalOwnershipDetails : "N/A"));
        System.out.println("  Submitted On: " + submissionDate);
    }

    @Override
    public String toString() {
        return "OwnershipProof [colour=" + itemColour + ", brand=" + brand
                + ", description=" + identifyingDescription + "]";
    }
}
