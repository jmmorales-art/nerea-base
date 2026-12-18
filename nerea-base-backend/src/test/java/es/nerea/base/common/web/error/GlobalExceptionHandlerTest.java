package es.nerea.base.common.web.error;

import es.nerea.base.common.application.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GlobalExceptionHandlerTest.ProbeController.class)
@Import(GlobalExceptionHandlerTest.ProbeController.class)
@ActiveProfiles("test")
class GlobalExceptionHandlerTest {

    @ResponseStatus(value = HttpStatus.NOT_FOUND, reason = "private-marker")
    static class MissingException extends RuntimeException {
    }

    @Autowired
    MockMvc mvc;

    @RestController
    static class ProbeController {

        @GetMapping("/test/annotated")
        void annotated() {
            throw new MissingException();
        }

        @GetMapping("/test/status/{value}")
        void statusError(@PathVariable int value) {
            throw new ResponseStatusException(value, "private-marker", null);
        }

        @GetMapping("/test/unmapped")
        void unmapped() {
            throw new BusinessException(CommonErrorCode.INVALID_REQUEST,
                    java.util.Map.of("email", "private-marker")) {};
        }

        @GetMapping("/test/unexpected")
        String unexpected() {
            throw new IllegalStateException("private-marker");
        }

        @GetMapping("/test/internal")
        String internal() {
            throw new IllegalArgumentException("private-marker");
        }

        @GetMapping(value = "/test/number", produces = MediaType.APPLICATION_JSON_VALUE)
        int number(@RequestParam int value) {
            return value;
        }

        @PostMapping(value = "/test/body", consumes = MediaType.APPLICATION_JSON_VALUE)
        void body(@RequestBody Map<String, String> body) {
            throw new IllegalStateException("private-marker " + body);
        }
    }

    private ResultActions problem(ResultActions result, int statusCode, String code) throws Exception {
        return result.andExpect(status().is(statusCode))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(statusCode))
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").isNotEmpty())
                .andExpect(jsonPath("$.detail").isNotEmpty())
                .andExpect(jsonPath("$.instance").value(result.andReturn().getRequest().getRequestURI()))
                .andExpect(jsonPath("$.code").value(code))
                .andExpect(content().string(not(containsString("private-marker"))));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "es|es", "es-MX|es", "en|en", "en-US|en", "fr|es",
            "fr, en;q=0.8|en", "es;q=0.4, en;q=0.9|en", "en-GB, es;q=0.2|en"
    })
    void negotiatesLanguage(String accept, String expected) throws Exception {
        boolean english = expected.equals("en");
        problem(mvc.perform(get("/test/unexpected").header("Accept-Language", accept)), 500, "INTERNAL_ERROR")
                .andExpect(header().string("Content-Language", expected))
                .andExpect(header().string("Vary", containsString("Accept-Language")))
                .andExpect(jsonPath("$.title").value(english ? "Internal Server Error" : "Error interno del servidor"))
                .andExpect(jsonPath("$.detail").value(english ? "An unexpected error occurred."
                        : "Se ha producido un error inesperado."));
    }

    @Test
    void unmappedBusinessErrorsAreSanitized() throws Exception {
        problem(mvc.perform(get("/test/unmapped")), 500, "INTERNAL_ERROR")
                .andExpect(jsonPath("$.context").doesNotExist());
    }

    @Test
    void respectsAnnotatedStatusWithoutPublishingReason() throws Exception {
        problem(mvc.perform(get("/test/annotated")), 404, "RESOURCE_NOT_FOUND")
                .andExpect(jsonPath("$.title").value("No encontrado"));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "en|Conflict|The request conflicts with the current state of the resource.",
            "es|Conflicto|La solicitud entra en conflicto con el estado actual del recurso."
    })
    void localizesConflictWithoutPublishingReason(String language, String title, String detail) throws Exception {
        problem(mvc.perform(get("/test/status/409").header("Accept-Language", language)), 409, "CONFLICT")
                .andExpect(header().string("Content-Language", language))
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.detail").value(detail));
    }

    @Test
    void unknownStatusUsesRequestedLanguageAndNeutralCode() throws Exception {
        problem(mvc.perform(get("/test/status/499").header("Accept-Language", "en")), 499, "HTTP_ERROR")
                .andExpect(header().string("Content-Language", "en"))
                .andExpect(jsonPath("$.title").value("Error"))
                .andExpect(jsonPath("$.detail").value("The request could not be completed."));
    }

    @ParameterizedTest
    @CsvSource({
            "401, UNAUTHORIZED", "403, FORBIDDEN", "408, REQUEST_TIMEOUT", "410, GONE",
            "412, PRECONDITION_FAILED", "422, UNPROCESSABLE_CONTENT", "429, TOO_MANY_REQUESTS",
            "502, INTERNAL_ERROR", "503, INTERNAL_ERROR", "504, INTERNAL_ERROR"
    })
    void preservesSpringStatus(int status, String code) throws Exception {
        problem(mvc.perform(get("/test/status/{status}", status).header("Accept-Language", "en")), status, code)
                .andExpect(header().string("Content-Language", "en"));
    }

    @Test
    void returnsRealServerError() throws Exception {
        problem(mvc.perform(get("/test/unexpected")), 500, "INTERNAL_ERROR")
                .andExpect(jsonPath("$.detail").value("Se ha producido un error inesperado."));
    }

    @Test
    void malformedJson() throws Exception {
        problem(mvc.perform(post("/test/body").contentType(MediaType.APPLICATION_JSON)
                .content("{invalid")), 400, "MALFORMED_REQUEST");
    }

    @Test
    void missingParameter() throws Exception {
        problem(mvc.perform(get("/test/number")), 400, "MISSING_PARAMETER");
    }

    @Test
    void invalidParameter() throws Exception {
        problem(mvc.perform(get("/test/number?value=private-marker")), 400, "INVALID_PARAMETER");
    }

    @Test
    void missingRoute() throws Exception {
        problem(mvc.perform(get("/test/unknown")), 404, "RESOURCE_NOT_FOUND");
    }

    @Test
    void preservesAllowedMethods() throws Exception {
        problem(mvc.perform(post("/test/number")), 405, "METHOD_NOT_ALLOWED")
                .andExpect(header().string("Allow", containsString("GET")));
    }

    @Test
    void preservesSupportedMediaTypes() throws Exception {
        problem(mvc.perform(post("/test/body").contentType(MediaType.TEXT_PLAIN)
                .content("text")), 415, "UNSUPPORTED_MEDIA_TYPE")
                .andExpect(header().string("Accept", containsString("application/json")));
    }

    @Test
    void incompatibleRepresentation() throws Exception {
        problem(mvc.perform(get("/test/number?value=1").accept(MediaType.APPLICATION_PROBLEM_JSON)),
                406, "NOT_ACCEPTABLE");
    }

    @Test
    void internalArgumentErrorIsNotAClientError() throws Exception {
        problem(mvc.perform(get("/test/internal")), 500, "INTERNAL_ERROR");
    }

    @Test
    @ExtendWith(OutputCaptureExtension.class)
    void protectsResponseAndLogs(CapturedOutput output) throws Exception {
        problem(mvc.perform(post("/test/body?token=private-marker")
                .header("Authorization", "Bearer private-marker")
                .header("Cookie", "session=private-marker")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\":\"private-marker\"}")), 500, "INTERNAL_ERROR")
                .andExpect(jsonPath("$.exception").doesNotExist())
                .andExpect(jsonPath("$.trace").doesNotExist())
                .andExpect(jsonPath("$.stackTrace").doesNotExist())
                .andExpect(jsonPath("$.cause").doesNotExist())
                .andExpect(jsonPath("$.rejectedValue").doesNotExist())
                .andExpect(content().string(not(containsString("IllegalStateException"))));
        assertTrue(output.getAll().contains("code=INTERNAL_ERROR exception=java.lang.IllegalStateException"));
        assertTrue(output.getAll().contains("handler=body"));
        assertFalse(output.getAll().contains("private-marker"));
    }
}
