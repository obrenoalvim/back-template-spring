package com.example.backtemplate.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.resource.NoResourceFoundException;

class GlobalExceptionHandlerTest {

  private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

  @Test
  void mapsApiExceptionToErrorShape() {
    ApiException ex = ApiException.notFound("Note not found");

    ResponseEntity<ErrorResponse> response = handler.handleApiException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    assertThat(response.getBody().error().code()).isEqualTo("NOT_FOUND");
    assertThat(response.getBody().error().message()).isEqualTo("Note not found");
  }

  @RestController
  static class SampleController {
    @GetMapping("/items/{id}")
    UUID get(@PathVariable UUID id) {
      return id;
    }

    @PostMapping("/items")
    Map<String, String> create(@RequestBody Map<String, String> body) {
      return body;
    }

    @GetMapping("/missing")
    void missing() throws NoResourceFoundException {
      throw new NoResourceFoundException(HttpMethod.GET, "missing");
    }

    @GetMapping("/bug")
    void bug() {
      throw new IllegalStateException("secret detail");
    }
  }

  private final MockMvc mvc =
      MockMvcBuilders.standaloneSetup(new SampleController()).setControllerAdvice(handler).build();

  @Test
  void clientMistakesAreNotServerErrors() throws Exception {
    mvc.perform(get("/items/abc"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error.code").value("BAD_REQUEST"));
    mvc.perform(post("/items").contentType(MediaType.APPLICATION_JSON).content("{oops"))
        .andExpect(status().isBadRequest());
    mvc.perform(post("/items").contentType(MediaType.TEXT_PLAIN).content("x"))
        .andExpect(status().isUnsupportedMediaType());
    mvc.perform(delete("/items"))
        .andExpect(status().isMethodNotAllowed())
        .andExpect(header().string("Allow", "POST"));
    mvc.perform(get("/missing"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
  }

  @Test
  void aBugIsStillAServerErrorWithoutDetails() throws Exception {
    mvc.perform(get("/bug"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.error.message").value("Unexpected error"));
  }
}
