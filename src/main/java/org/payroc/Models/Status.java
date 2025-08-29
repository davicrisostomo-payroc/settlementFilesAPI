package org.payroc.Models;

public enum Status {
    NEW("NEW"),
    DOWNLOADED("DOWNLOADED"),
    UPLOADED("UPLOADED"),
    FAILED("FAILED");

    private final String statusValue;

    private Status(String statusValue) {
        this.statusValue = statusValue;
    }

    public static Status getStatus(String status) {
        switch (status.toLowerCase()) {
            case "new":
                return NEW;
            case "downloaded":
                return DOWNLOADED;
            case "uploaded":
                return UPLOADED;
            case "failed":
                return FAILED;
            default:
                return null;
        }
    }

    @Override
    public String toString() {
        return this.statusValue;
    }
}
