package es.nerea.base.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("nerea.logging")
public record LoggingProperties(
        @DefaultValue("MASKED") ContextPolicy contextPolicy,
        @DefaultValue("SANITIZED") StacktracePolicy stacktracePolicy) {

    public enum ContextPolicy { FULL, MASKED, OMITTED }
    public enum StacktracePolicy { FULL, SANITIZED }
}
