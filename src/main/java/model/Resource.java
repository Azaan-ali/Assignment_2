package org.example.model;

import java.util.*;

public class Resource {
    private Integer resourceId;
    private String name;
    private List<Allocation> allocations;

    public Resource(Integer resourceId, String name) {
        this.resourceId = resourceId;
        this.name = name;
        this.allocations = new ArrayList<>();
    }

    // Getters & Setters
    public Integer getResourceId() { return resourceId; }
    public String getName() { return name; }
    public List<Allocation> getAllocations() { return allocations; }

    public void addAllocation(Allocation allocation) {
        allocations.add(allocation);
    }

}
