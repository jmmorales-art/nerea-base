package es.nerea.base.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "nerea.app")
public record NereaAppProperties(
        String name,
        String version
) {
}