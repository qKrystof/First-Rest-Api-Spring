package pl.edu.vistula.firstrestapispring;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FirstRestApiSpringApplicationTests {

    private static final String URL = "/api/v1/products";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createReadUpdateAndDeleteProduct() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(content().json("[]", true));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"First product\"}"))
                .andExpect(status().isCreated())
                .andExpect(content().json("{\"id\":1,\"name\":\"First product\"}", true));

        mockMvc.perform(put(URL + "/1").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Updated\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(get(URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"id\":1,\"name\":\"Updated\"}", true));

        mockMvc.perform(delete(URL + "/1")).andExpect(status().isNoContent());
        mockMvc.perform(get(URL + "/1")).andExpect(status().isNotFound());
    }

    @Test
    void missingProductReturns404WithMessage() throws Exception {
        String error = "{\"message\":\"Product with 999 not found\"}";

        mockMvc.perform(get(URL + "/999")).andExpect(status().isNotFound()).andExpect(content().json(error));
        mockMvc.perform(put(URL + "/999").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"x\"}"))
                .andExpect(status().isNotFound()).andExpect(content().json(error));
        mockMvc.perform(delete(URL + "/999")).andExpect(status().isNotFound()).andExpect(content().json(error));
    }

    @Test
    void swaggerDocumentationIsAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Products API for Vistula"));
    }
}
