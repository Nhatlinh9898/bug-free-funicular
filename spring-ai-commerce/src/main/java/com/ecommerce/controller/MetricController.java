package com.ecommerce.controller;

import com.ecommerce.model.Metric;
import com.ecommerce.service.MetricService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/metrics")
public class MetricController {
    @Autowired
    private MetricService metricService;

    @GetMapping
    public ResponseEntity<List<Metric>> getAllMetrics() {
        return ResponseEntity.ok(metricService.getAllMetrics());
    }

    @GetMapping("/node/{nodeId}")
    public ResponseEntity<List<Metric>> getMetricsByNode(@PathVariable String nodeId) {
        return ResponseEntity.ok(metricService.getMetricsByNode(nodeId));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Metric>> getMetricsByType(@PathVariable String type) {
        Metric.MetricType metricType = Metric.MetricType.valueOf(type.toUpperCase());
        return ResponseEntity.ok(metricService.getMetricsByType(metricType));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<List<Metric>> getMetricsByName(@PathVariable String name) {
        return ResponseEntity.ok(metricService.getMetricsByName(name));
    }

    @GetMapping("/time-range")
    public ResponseEntity<List<Metric>> getMetricsByTimeRange(
            @RequestParam("start") String start,
            @RequestParam("end") String end) {
        LocalDateTime startTime = LocalDateTime.parse(start);
        LocalDateTime endTime = LocalDateTime.parse(end);
        return ResponseEntity.ok(metricService.getMetricsByTimeRange(startTime, endTime));
    }

    @GetMapping("/node-time-range")
    public ResponseEntity<List<Metric>> getNodeMetricsByTimeRange(
            @RequestParam("nodeId") String nodeId,
            @RequestParam("start") String start,
            @RequestParam("end") String end) {
        LocalDateTime startTime = LocalDateTime.parse(start);
        LocalDateTime endTime = LocalDateTime.parse(end);
        return ResponseEntity.ok(metricService.getNodeMetricsByTimeRange(nodeId, startTime, endTime));
    }

    @GetMapping("/type-time-range")
    public ResponseEntity<List<Metric>> getTypeMetricsByTimeRange(
            @RequestParam("type") String type,
            @RequestParam("start") String start,
            @RequestParam("end") String end) {
        Metric.MetricType metricType = Metric.MetricType.valueOf(type.toUpperCase());
        LocalDateTime startTime = LocalDateTime.parse(start);
        LocalDateTime endTime = LocalDateTime.parse(end);
        return ResponseEntity.ok(metricService.getTypeMetricsByTimeRange(metricType, startTime, endTime));
    }

    @GetMapping("/stats/average")
    public ResponseEntity<Double> getAverageMetricValue(
            @RequestParam("type") String type,
            @RequestParam("name") String name,
            @RequestParam("start") String start,
            @RequestParam("end") String end) {
        Metric.MetricType metricType = Metric.MetricType.valueOf(type.toUpperCase());
        LocalDateTime startTime = LocalDateTime.parse(start);
        LocalDateTime endTime = LocalDateTime.parse(end);
        return ResponseEntity.ok(metricService.getAverageMetricValue(metricType, name, startTime, endTime));
    }

    @GetMapping("/stats/max")
    public ResponseEntity<Double> getMaxMetricValue(
            @RequestParam("type") String type,
            @RequestParam("name") String name,
            @RequestParam("start") String start,
            @RequestParam("end") String end) {
        Metric.MetricType metricType = Metric.MetricType.valueOf(type.toUpperCase());
        LocalDateTime startTime = LocalDateTime.parse(start);
        LocalDateTime endTime = LocalDateTime.parse(end);
        return ResponseEntity.ok(metricService.getMaxMetricValue(metricType, name, startTime, endTime));
    }

    @GetMapping("/stats/min")
    public ResponseEntity<Double> getMinMetricValue(
            @RequestParam("type") String type,
            @RequestParam("name") String name,
            @RequestParam("start") String start,
            @RequestParam("end") String end) {
        Metric.MetricType metricType = Metric.MetricType.valueOf(type.toUpperCase());
        LocalDateTime startTime = LocalDateTime.parse(start);
        LocalDateTime endTime = LocalDateTime.parse(end);
        return ResponseEntity.ok(metricService.getMinMetricValue(metricType, name, startTime, endTime));
    }

    @PostMapping
    public ResponseEntity<Metric> createMetric(@RequestBody Metric metric) {
        return new ResponseEntity<>(metricService.createMetric(metric), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Metric> updateMetric(@PathVariable Long id, @RequestBody Metric metric) {
        Metric existingMetric = metricService.getAllMetrics().stream()
                .filter(m -> m.getId().equals(id))
                .findFirst()
                .orElse(null);
        
        if (existingMetric != null) {
            return new ResponseEntity<>(metricService.updateMetric(metric), HttpStatus.OK);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMetric(@PathVariable Long id) {
        metricService.deleteMetric(id);
        return ResponseEntity.noContent().build();
    }
}
