package com.dhaman.campusplacement.common;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " with id " + id + " was not found");
    }

    public ResourceNotFoundException(String resource, String identifier) {
        super(resource + " with identifier " + identifier + " was not found");
    }
}
