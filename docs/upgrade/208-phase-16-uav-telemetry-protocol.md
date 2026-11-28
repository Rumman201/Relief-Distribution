# 208 — Phase 16: UAV Telemetry & Wire Protocol

## 1. Telemetry Architecture
The `DroneTelemetryPayload` structure models the flight state of relief delivery UAVs operating in disaster zones:
- `droneId`: Unique alphanumeric drone identifier (e.g., `UAV-HEAVY-01`).
- `modelType`: Drone airframe profile (e.g., `Matrice-350-Disaster`).
- `position`: Precision geographic coordinates (latitude, longitude via `GeoCoordinate`).
- `altitudeAglMeters`: Current altitude above ground level.
- `groundSpeedMps`: Speed over ground in meters per second.
- `batteryPercent`: Battery charge state $[0, 100]\%$.
- `payloadKg`: Currently loaded relief cargo weight in kilograms.
- `headingDegrees`: Forward flight bearing $[0, 360)^\circ$.
- `flightMode`: State machine indicator (`IDLE_ON_PAD`, `TAKEOFF`, `EN_ROUTE_DELIVERY`, `HOVER_PAYLOAD_DROP`, `RETURN_TO_HOME`, `EMERGENCY_LAND_NOW`).
- `timestamp`: Epoch millisecond timestamp.

## 2. Wire Serialization Format
For satellite and mesh uplink efficiency, telemetry serializes into a compact delimiter-separated string:
```
UAV_V3|<droneId>|<modelType>|<lat>|<lon>|<altAgl>|<speed>|<battery>|<payloadKg>|<heading>|<flightMode>|<timestamp>
```
Example:
```
UAV_V3|UAV-007|Matrice-350-Disaster|23.750123|90.380456|65.5|14.2|82|4.50|145.0|EN_ROUTE_DELIVERY|1732800000000
```
This reduces telemetry overhead to $< 100$ bytes, fitting inside satellite SMS and LoRa/BLE mesh frames.
