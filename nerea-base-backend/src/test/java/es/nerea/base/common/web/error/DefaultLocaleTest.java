package es.nerea.base.common.web.error;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(properties = "nerea.i18n.default-locale=en")
@ActiveProfiles("test")
class DefaultLocaleTest {

    @ParameterizedTest
    @ValueSource(strings = {"", "de-DE"})
    void usesConfiguredDefault(String language, @Autowired MockMvc mvc) throws Exception {
        var request = get("/missing");
        if (!language.isEmpty()) {
            request.header("Accept-Language", language);
        }
        mvc.perform(request)
                .andExpect(status().isNotFound())
                .andExpect(header().string("Content-Language", "en"))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("The requested resource was not found."));
    }
}
