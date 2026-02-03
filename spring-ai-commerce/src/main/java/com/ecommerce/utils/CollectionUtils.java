package com.ecommerce.utils;

import java.util.*;
import java.util.stream.Collectors;

public class CollectionUtils {
    
    private CollectionUtils() {}
    
    // Check if collection is empty
    public static boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }
    
    // Check if collection is not empty
    public static boolean isNotEmpty(Collection<?> collection) {
        return !isEmpty(collection);
    }
    
    // Convert array to list
    public static <T> List<T> asList(T[] array) {
        return array == null ? Collections.emptyList() : Arrays.asList(array);
    }
    
    // Convert list to array
    public static <T> T[] toArray(List<T> list, Class<T> clazz) {
        return list.toArray((T[]) java.lang.reflect.Array.newInstance(clazz, list.size()));
    }
    
    // Filter collection by predicate
    public static <T> List<T> filter(Collection<T> collection, Predicate<T> predicate) {
        return collection.stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }
    
    // Map collection with function
    public static <T, R> List<R> map(Collection<T> collection, Function<T, R> mapper) {
        return collection.stream()
                .map(mapper)
                .collect(Collectors.toList());
    }
    
    // Partition collection by predicate
    public static <T> Map<Boolean, List<T>> partitionBy(Collection<T> collection, Predicate<T> predicate) {
        return collection.stream()
                .collect(Collectors.partitioningBy(predicate));
    }
    
    // Group collection by key
    public static <T, K> Map<K, List<T>> groupBy(Collection<T> collection, Function<T, K> classifier) {
        return collection.stream()
                .collect(Collectors.groupingBy(classifier));
    }
    
    // Remove duplicates from collection
    public static <T> List<T> removeDuplicates(Collection<T> collection) {
        return new ArrayList<>(new HashSet<>(collection));
    }
    
    // Get first element from collection
    public static <T> Optional<T> getFirst(Collection<T> collection) {
        return collection.stream().findFirst();
    }
    
    // Get last element from collection
    public static <T> Optional<T> getLast(Collection<T> collection) {
        List<T> list = new ArrayList<>(collection);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(list.size() - 1));
    }
    
    // Get random element from collection
    public static <T> Optional<T> getRandomElement(Collection<T> collection) {
        if (isEmpty(collection)) {
            return Optional.empty();
        }
        List<T> list = new ArrayList<>(collection);
        return Optional.of(list.get(new Random().nextInt(list.size())));
    }
    
    // Split collection into chunks
    public static <T> List<List<T>> splitIntoChunks(List<T> list, int chunkSize) {
        if (list == null || chunkSize <= 0) {
            return Collections.emptyList();
        }
        
        List<List<T>> chunks = new ArrayList<>();
        for (int i = 0; i < list.size(); i += chunkSize) {
            chunks.add(list.subList(i, Math.min(i + chunkSize, list.size())));
        }
        return chunks;
    }
    
    // Merge multiple collections
    public static <T> List<T> mergeCollections(Collection<? extends T>... collections) {
        List<T> result = new ArrayList<>();
        for (Collection<? extends T> collection : collections) {
            if (isNotEmpty(collection)) {
                result.addAll(collection);
            }
        }
        return result;
    }
}