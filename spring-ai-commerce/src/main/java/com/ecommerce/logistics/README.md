# Logistics Management System

This module implements an AI-driven logistics management system with advanced capabilities for drone delivery, route optimization, and demand forecasting.

## Components

### 1. DroneDeliveryAI
- Manages drone-based delivery operations
- Features:
  - Route optimization for drone deliveries
  - Real-time drone monitoring
  - Emergency handling
  - Battery and payload management
  - Weather condition adaptation

### 2. RouteOptimizationAI
- Optimizes traditional vehicle routes
- Features:
  - Multi-vehicle route optimization
  - Real-time traffic adaptation
  - Maintenance scheduling
  - Fleet management
  - Alternative route generation

### 3. DemandForecastAI
- Predicts demand and optimizes inventory
- Features:
  - AI-powered demand forecasting
  - Seasonal trend analysis
  - Market condition analysis
  - Inventory optimization
  - Supply chain impact analysis

## Configuration

All configuration parameters are defined in `application.properties` under the `logistics` prefix:

- Drone settings:
  - `logistics.drone.max_distance`
  - `logistics.drone.max_payload`
  - `logistics.drone.speed`
  - `logistics.drone.battery_capacity`

- Vehicle settings:
  - `logistics.vehicle.max_distance`
  - `logistics.vehicle.max_payload`
  - `logistics.vehicle.speed`

- Warehouse settings:
  - `logistics.warehouse.capacity`
  - `logistics.warehouse.location_latitude`
  - `logistics.warehouse.location_longitude`

- Route optimization:
  - `logistics.route.optimization_interval`
  - `logistics.route.recalculation_threshold`
  - `logistics.route.max_alternatives`

- Demand forecasting:
  - `logistics.demand.forecast_interval`
  - `logistics.demand.confidence_threshold`
  - `logistics.demand.safety_stock_multiplier`

## API Endpoints

### Drone Delivery
```http
POST /api/logistics/optimize-delivery
GET /api/logistics/delivery-status/{deliveryId}
```

### Route Optimization
```http
POST /api/logistics/optimize-route
GET /api/logistics/route-status/{routeId}
```

### Demand Forecasting
```http
POST /api/logistics/forecast-demand
GET /api/logistics/demand-forecast/{productId}
```

## Usage

1. Build the application:
```bash
mvn clean package
```

2. Start the services using docker-compose:
```bash
docker-compose up -d
```

3. Access the API endpoints at:
```
http://localhost:8080/api/logistics
```

## Monitoring

The system provides real-time monitoring capabilities for:
- Drone status and position
- Vehicle routes and progress
- Warehouse inventory levels
- Demand forecasts and predictions
- System performance metrics

## Error Handling

All components implement comprehensive error handling with:
- Retry mechanisms
- Emergency protocols
- Graceful degradation
- Detailed error logging

## Security

The system implements:
- Authentication for API access
- Data encryption
- Rate limiting
- Input validation
- Audit logging
