package com.ecommerce.monitoring_tests.utils;

import com.ecommerce.logistics.monitoring.model.Metric;
import com.ecommerce.logistics.monitoring.utils.DataAnalyzer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
class DataAnalyzerTest {
    
    private DataAnalyzer analyzer;
    private List<Metric> testMetrics;
    
    @BeforeEach
    void setUp() {
        analyzer = new DataAnalyzer();
        testMetrics = new ArrayList<>();
        
        // Create test metrics
        Metric metric1 = new Metric();
        metric1.setType("DELIVERY");
        metric1.setSubtype("SUCCESS_RATE");
        metric1.setValue(95.0);
        metric1.setTimestamp(Instant.now());
        
        Metric metric2 = new Metric();
        metric2.setType("DELIVERY");
        metric2.setSubtype("SUCCESS_RATE");
        metric2.setValue(92.0);
        metric2.setTimestamp(Instant.now().minusSeconds(3600));
        
        Metric metric3 = new Metric();
        metric3.setType("DELIVERY");
        metric3.setSubtype("SUCCESS_RATE");
        metric3.setValue(88.0);
        metric3.setTimestamp(Instant.now().minusSeconds(7200));
        
        testMetrics.add(metric1);
        testMetrics.add(metric2);
        testMetrics.add(metric3);
    }
    
    @Test
    void testAnalyzeMetric() {
        Map<String, Object> result = analyzer.analyze(testMetrics.get(0));
        assertNotNull(result);
        assertTrue(result.containsKey("status"));
        assertTrue(result.containsKey("value"));
        assertTrue(result.containsKey("timestamp"));
    }
    
    @Test
    void testAnalyzeMetrics() {
        Map<String, Object> result = analyzer.analyze(testMetrics);
        assertNotNull(result);
        assertTrue(result.containsKey("average"));
        assertTrue(result.containsKey("min"));
        assertTrue(result.containsKey("max"));
        assertTrue(result.containsKey("trend"));
    }
    
    @Test
    void testCalculateAverage() {
        double average = analyzer.calculateAverage(testMetrics);
        assertEquals(91.66666666666667, average, 0.001);
    }
    
    @Test
    void testCalculateTrend() {
        double trend = analyzer.calculateTrend(testMetrics);
        assertTrue(trend < 0); // Negative trend as values are decreasing
    }
    
    @Test
    void testDetectAnomaly() {
        // Add outlier
        Metric outlier = new Metric();
        outlier.setType("DELIVERY");
        outlier.setSubtype("SUCCESS_RATE");
        outlier.setValue(60.0);
        outlier.setTimestamp(Instant.now().minusSeconds(10800));
        testMetrics.add(outlier);
        
        boolean anomaly = analyzer.detectAnomaly(testMetrics);
        assertTrue(anomaly);
    }
    
    @Test
    void testCalculatePercentile() {
        double percentile = analyzer.calculatePercentile(testMetrics, 90);
        assertEquals(95.0, percentile, 0.001);
    }
    
    @Test
    void testCalculateStandardDeviation() {
        double stdDev = analyzer.calculateStandardDeviation(testMetrics);
        assertEquals(3.214550253654213, stdDev, 0.001);
    }
    
    @Test
    void testCalculateMovingAverage() {
        List<Double> movingAverages = analyzer.calculateMovingAverage(testMetrics, 2);
        assertNotNull(movingAverages);
        assertEquals(2, movingAverages.size());
    }
    
    @Test
    void testCalculateExponentialSmoothing() {
        List<Double> smoothed = analyzer.calculateExponentialSmoothing(testMetrics, 0.5);
        assertNotNull(smoothed);
        assertEquals(3, smoothed.size());
    }
    
    @Test
    void testDetectSeasonality() {
        boolean seasonality = analyzer.detectSeasonality(testMetrics);
        assertFalse(seasonality); // Not enough data points for seasonality
    }
    
    @Test
    void testCalculateCorrelation() {
        List<Double> values1 = new ArrayList<>();
        List<Double> values2 = new ArrayList<>();
        
        testMetrics.forEach(m -> {
            values1.add(m.getValue());
            values2.add(m.getValue() * 0.9); // Create correlated series
        });
        
        double correlation = analyzer.calculateCorrelation(values1, values2);
        assertTrue(correlation > 0.9); // Should be strongly correlated
    }
    
    @Test
    void testCalculateVariance() {
        double variance = analyzer.calculateVariance(testMetrics);
        assertEquals(10.333333333333334, variance, 0.001);
    }
    
    @Test
    void testCalculateZScore() {
        double zScore = analyzer.calculateZScore(testMetrics.get(0), testMetrics);
        assertTrue(zScore > 0); // First value is above average
    }
    
    @Test
    void testCalculateQuantiles() {
        Map<String, Double> quantiles = analyzer.calculateQuantiles(testMetrics);
        assertNotNull(quantiles);
        assertTrue(quantiles.containsKey("Q1"));
        assertTrue(quantiles.containsKey("Q2"));
        assertTrue(quantiles.containsKey("Q3"));
    }
    
    @Test
    void testCalculateSkewness() {
        double skewness = analyzer.calculateSkewness(testMetrics);
        assertTrue(skewness > 0); // Positively skewed distribution
    }
    
    @Test
    void testCalculateKurtosis() {
        double kurtosis = analyzer.calculateKurtosis(testMetrics);
        assertTrue(kurtosis > 0);
    }
    
    @Test
    void testCalculateConfidenceInterval() {
        Map<String, Double> interval = analyzer.calculateConfidenceInterval(testMetrics, 0.95);
        assertNotNull(interval);
        assertTrue(interval.containsKey("lower"));
        assertTrue(interval.containsKey("upper"));
    }
    
    @Test
    void testCalculateCovariance() {
        List<Double> values1 = new ArrayList<>();
        List<Double> values2 = new ArrayList<>();
        
        testMetrics.forEach(m -> {
            values1.add(m.getValue());
            values2.add(m.getValue() * 0.9);
        });
        
        double covariance = analyzer.calculateCovariance(values1, values2);
        assertTrue(covariance > 0);
    }
    
    @Test
    void testCalculateCorrelationMatrix() {
        List<List<Double>> matrix = analyzer.calculateCorrelationMatrix(testMetrics);
        assertNotNull(matrix);
        assertEquals(3, matrix.size());
        assertEquals(3, matrix.get(0).size());
    }
    
    @Test
    void testCalculateAutocorrelation() {
        double autocorrelation = analyzer.calculateAutocorrelation(testMetrics, 1);
        assertTrue(autocorrelation > 0.5);
    }
    
    @Test
    void testCalculatePartialAutocorrelation() {
        double pacf = analyzer.calculatePartialAutocorrelation(testMetrics, 1);
        assertTrue(pacf > 0.5);
    }
    
    @Test
    void testCalculateCrossCorrelation() {
        List<Double> values1 = new ArrayList<>();
        List<Double> values2 = new ArrayList<>();
        
        testMetrics.forEach(m -> {
            values1.add(m.getValue());
            values2.add(m.getValue() * 0.9);
        });
        
        double crossCorr = analyzer.calculateCrossCorrelation(values1, values2, 0);
        assertTrue(crossCorr > 0.9);
    }
    
    @Test
    void testCalculateSpectralDensity() {
        List<Double> spectrum = analyzer.calculateSpectralDensity(testMetrics);
        assertNotNull(spectrum);
        assertFalse(spectrum.isEmpty());
    }
    
    @Test
    void testCalculateFourierTransform() {
        List<Complex> transform = analyzer.calculateFourierTransform(testMetrics);
        assertNotNull(transform);
        assertFalse(transform.isEmpty());
    }
    
    @Test
    void testCalculateWaveletTransform() {
        List<List<Double>> wavelet = analyzer.calculateWaveletTransform(testMetrics);
        assertNotNull(wavelet);
        assertFalse(wavelet.isEmpty());
    }
    
    @Test
    void testCalculatePCA() {
        List<List<Double>> pca = analyzer.calculatePCA(testMetrics);
        assertNotNull(pca);
        assertFalse(pca.isEmpty());
    }
    
    @Test
    void testCalculateClusterAnalysis() {
        List<List<Double>> clusters = analyzer.calculateClusterAnalysis(testMetrics);
        assertNotNull(clusters);
        assertFalse(clusters.isEmpty());
    }
    
    @Test
    void testCalculateTimeSeriesForecast() {
        List<Double> forecast = analyzer.calculateTimeSeriesForecast(testMetrics, 1);
        assertNotNull(forecast);
        assertEquals(1, forecast.size());
    }
}
