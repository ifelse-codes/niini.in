package com.minishop.springgateway.config;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
import io.opentelemetry.context.propagation.ContextPropagators;
import io.opentelemetry.context.propagation.TextMapPropagator;
import io.opentelemetry.exporter.otlp.metrics.OtlpGrpcMetricExporter;
import io.opentelemetry.exporter.otlp.trace.OtlpGrpcSpanExporter;
import io.opentelemetry.extension.trace.propagation.B3Propagator;
import io.opentelemetry.instrumentation.spring.webflux.v5_3.SpringWebfluxTelemetry;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.export.PeriodicMetricReader;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import io.opentelemetry.semconv.ResourceAttributes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.server.WebFilter;

import java.util.concurrent.TimeUnit;

@Configuration
public class OpenTelemetryConfig {

        @Value("${otel.exporter.otlp.endpoint:http://otel-collector:4317}")
        private String endpoint;

        @Bean
        public OpenTelemetry openTelemetry() {
                Resource resource = Resource.getDefault()
                                .merge(Resource.create(Attributes.of(
                                                ResourceAttributes.SERVICE_NAME, "spring-gateway",
                                                ResourceAttributes.SERVICE_VERSION, "1.0.0",
                                                ResourceAttributes.DEPLOYMENT_ENVIRONMENT, "development")));

                SdkTracerProvider sdkTracerProvider = SdkTracerProvider.builder()
                                .addSpanProcessor(BatchSpanProcessor.builder(
                                                OtlpGrpcSpanExporter.builder()
                                                                .setEndpoint(endpoint)
                                                                .build())
                                                .build())
                                .setResource(resource)
                                .build();

                SdkMeterProvider sdkMeterProvider = SdkMeterProvider.builder()
                                .registerMetricReader(PeriodicMetricReader.builder(
                                                OtlpGrpcMetricExporter.builder()
                                                                .setEndpoint(endpoint)
                                                                .build())
                                                .setInterval(10, TimeUnit.SECONDS)
                                                .build())
                                .setResource(resource)
                                .build();

                ContextPropagators contextPropagators = ContextPropagators.create(
                                TextMapPropagator.composite(
                                                W3CTraceContextPropagator.getInstance(),
                                                B3Propagator.injectingSingleHeader(),
                                                B3Propagator.injectingMultiHeaders()));

                return OpenTelemetrySdk.builder()
                                .setTracerProvider(sdkTracerProvider)
                                .setMeterProvider(sdkMeterProvider)
                                .setPropagators(contextPropagators)
                                .build();
        }

        @Bean
        public WebFilter webFilter(OpenTelemetry openTelemetry) {
                SpringWebfluxTelemetry webfluxTelemetry = SpringWebfluxTelemetry.create(openTelemetry);
                return webfluxTelemetry.createWebFilter();
        }
}