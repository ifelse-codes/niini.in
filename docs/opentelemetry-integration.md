# OpenTelemetry Integration Guide

## Overview

This document describes the OpenTelemetry integration in the MiniShop microservices architecture. OpenTelemetry provides a unified observability framework for collecting traces, metrics, and logs from all services, regardless of their implementation language.

## Architecture

![OpenTelemetry Architecture](../docs/images/otel-architecture.png)

The OpenTelemetry integration follows a collector-based architecture:

1. **Service Instrumentation**: Each service is instrumented with OpenTelemetry SDKs specific to its language
2. **Data Collection**: The OpenTelemetry Collector receives telemetry data from all services
3. **Data Export**: The collector exports data to observability backends (Jaeger, Prometheus)

## OpenTelemetry Collector

The OpenTelemetry Collector is deployed as a central component that receives, processes, and exports telemetry data.

### Configuration

The collector is configured in `infra/docker/otel-collector/config.yaml` with the following components:

- **Receivers**: OTLP (gRPC and HTTP)
- **Processors**: Batch processing and memory limiting
- **Exporters**: Jaeger, Prometheus, and logging
- **Extensions**: Health check, pprof, and zpages

### Ports

- **4317**: OTLP gRPC receiver
- **4318**: OTLP HTTP receiver
- **8889**: Prometheus metrics exporter
- **13133**: Health check extension
- **1777**: pprof extension
- **55679**: zpages extension

## Service Instrumentation

### Java Services (User Service, Order Service, Spring Gateway)

Java services use the OpenTelemetry Java agent and Spring Boot integration:

```xml
<!-- OpenTelemetry Dependencies -->
<dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-api</artifactId>
</dependency>
<dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-sdk</artifactId>
</dependency>
<dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-exporter-otlp</artifactId>
</dependency>
<dependency>
    <groupId>io.opentelemetry.instrumentation</groupId>
    <artifactId>opentelemetry-spring-boot-starter</artifactId>
</dependency>
```

Configuration is provided in `otel.properties` and `application.yml`/`application.properties`.

### Go Service (Product Service)

The Product Service uses the OpenTelemetry Go SDK and Gin instrumentation:

```go
import (
    "go.opentelemetry.io/otel"
    "go.opentelemetry.io/otel/exporters/otlp/otlptrace/otlptracegrpc"
    "go.opentelemetry.io/otel/sdk/resource"
    "go.opentelemetry.io/otel/sdk/trace"
    "go.opentelemetry.io/contrib/instrumentation/github.com/gin-gonic/gin/otelgin"
)
```

The telemetry setup is implemented in `config/telemetry.go`.

### Python Service (Payment Service)

The Payment Service uses the OpenTelemetry Python SDK with FastAPI instrumentation:

```python
from opentelemetry import trace
from opentelemetry.sdk.trace import TracerProvider
from opentelemetry.exporter.otlp.proto.grpc.trace_exporter import OTLPSpanExporter
from opentelemetry.instrumentation.fastapi import FastAPIInstrumentor
```

The telemetry setup is implemented in `app/telemetry.py`.

### Node.js Service (Notification Service)

The Notification Service uses the OpenTelemetry Node.js SDK with Express instrumentation:

```javascript
const opentelemetry = require('@opentelemetry/api');
const { NodeSDK } = require('@opentelemetry/sdk-node');
const { getNodeAutoInstrumentations } = require('@opentelemetry/auto-instrumentations-node');
const { OTLPTraceExporter } = require('@opentelemetry/exporter-trace-otlp-proto');
```

The telemetry setup is implemented in `src/telemetry.js`.

## Viewing Telemetry Data

### Traces

Distributed traces can be viewed in Jaeger UI:

- URL: http://localhost:16686
- Select a service from the dropdown
- View trace details, spans, and service dependencies

### Metrics

Metrics can be viewed in Grafana:

- URL: http://localhost:3000 (admin/admin)
- OpenTelemetry metrics are available in the Prometheus data source

## Troubleshooting

### Common Issues

1. **No traces appearing in Jaeger**
   - Verify the OpenTelemetry Collector is running: `docker-compose ps otel-collector`
   - Check collector logs: `docker-compose logs otel-collector`
   - Ensure services are configured with the correct collector endpoint

2. **Missing spans in traces**
   - Verify the service instrumentation is correctly configured
   - Check service logs for OpenTelemetry-related errors

3. **High resource usage**
   - Adjust batch processor settings in the collector configuration
   - Consider sampling for high-volume services

## References

- [OpenTelemetry Documentation](https://opentelemetry.io/docs/)
- [OpenTelemetry Collector Configuration](https://opentelemetry.io/docs/collector/configuration/)
- [Language-Specific Instrumentation](https://opentelemetry.io/docs/instrumentation/)