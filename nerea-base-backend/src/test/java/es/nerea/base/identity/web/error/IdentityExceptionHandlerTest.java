package es.nerea.base.identity.web.error;

import es.nerea.base.common.web.error.GlobalExceptionHandler;
import es.nerea.base.identity.application.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(IdentityExceptionHandlerTest.ProbeController.class)
@Import({IdentityExceptionHandlerTest.ProbeController.class, IdentityExceptionHandler.class,
        GlobalExceptionHandler.class})
@ActiveProfiles("test")
class IdentityExceptionHandlerTest {

    @RestController
    static class ProbeController {

        @GetMapping("/test/users/missing")
        void missing() {
            throw new UserNotFoundException(java.util.Map.of("email", "private-marker"));
        }

        @GetMapping("/test/users/failure")
        void failure() {
            throw new IllegalStateException();
        }
    }

    @Test
    @ExtendWith(OutputCaptureExtension.class)
    void localizesIdentityWithoutExposingContext(@Autowired MockMvc mvc, CapturedOutput output) throws Exception {
        mvc.perform(get("/test/users/missing").header("Accept-Language", "en-GB"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("Content-Language", "en"))
                .andExpect(header().string("Vary", containsString("Accept-Language")))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("The user was not found."))
                .andExpect(jsonPath("$.code").value("USER_NOT_FOUND"))
                .andExpect(jsonPath("$.context").doesNotExist())
                .andExpect(content().string(not(containsString("private-marker"))));
        org.junit.jupiter.api.Assertions.assertTrue(output.getAll().contains("email=\"text,blank=false"));
        org.junit.jupiter.api.Assertions.assertFalse(output.getAll().contains("private-marker"));
        org.junit.jupiter.api.Assertions.assertFalse(output.getAll().contains("UserNotFoundException"));
    }

    @Test
    void specificAdviceWinsAndOtherErrorsReachFallback(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(get("/test/users/missing"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value("No encontrado"))
                .andExpect(jsonPath("$.detail").value("El usuario no existe."))
                .andExpect(jsonPath("$.instance").value("/test/users/missing"))
                .andExpect(jsonPath("$.code").value("USER_NOT_FOUND"));

        mvc.perform(get("/test/users/failure"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"));
    }
}
