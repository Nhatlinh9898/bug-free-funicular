package com.embc.ai.model;

import java.util.List;

/**
 * Class representing a dataset for training or fine-tuning AI models.
 */
public class TrainingDataset {
    private final String name;
    private final String description;
    private final List<Object> examples;
    private final DatasetFormat format;
    private final String path;
    
    /**
     * Enum representing different dataset formats.
     */
    public enum DatasetFormat {
        /** JSON format */
        JSON,
        
        /** CSV format */
        CSV,
        
        /** Plain text format */
        TEXT,
        
        /** Custom format */
        CUSTOM
    }
    
    /**
     * Creates a new training dataset.
     * 
     * @param name Name of the dataset
     * @param description Description of the dataset
     * @param examples List of training examples
     * @param format Format of the dataset
     * @param path Path to the dataset file (optional)
     */
    public TrainingDataset(String name, String description, 
                          List<Object> examples, 
                          DatasetFormat format, 
                          String path) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Dataset name cannot be null or empty");
        }
        if (examples == null) {
            throw new IllegalArgumentException("Examples list cannot be null");
        }
        if (format == null) {
            throw new IllegalArgumentException("Format cannot be null");
        }
        
        this.name = name;
        this.description = description != null ? description : "";
        this.examples = examples;
        this.format = format;
        this.path = path;
    }
    
    /**
     * Creates a new training dataset without a file path.
     */
    public TrainingDataset(String name, String description, 
                          List<Object> examples, 
                          DatasetFormat format) {
        this(name, description, examples, format, null);
    }
    
    // Getters
    
    /**
     * @return The name of the dataset
     */
    public String getName() {
        return name;
    }
    
    /**
     * @return The description of the dataset
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * @return The list of training examples
     */
    public List<Object> getExamples() {
        return examples;
    }
    
    /**
     * @return The number of examples in the dataset
     */
    public int size() {
        return examples.size();
    }
    
    /**
     * @return Whether the dataset is empty
     */
    public boolean isEmpty() {
        return examples.isEmpty();
    }
    
    /**
     * @return The format of the dataset
     */
    public DatasetFormat getFormat() {
        return format;
    }
    
    /**
     * @return The path to the dataset file, or null if not file-based
     */
    public String getPath() {
        return path;
    }
    
    /**
     * @return Whether this dataset is backed by a file
     */
    public boolean isFileBased() {
        return path != null && !path.trim().isEmpty();
    }
    
    @Override
    public String toString() {
        return "TrainingDataset{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", examples=" + examples.size() +
                ", format=" + format +
                ", path='" + path + '\'' +
                '}';
    }
}
