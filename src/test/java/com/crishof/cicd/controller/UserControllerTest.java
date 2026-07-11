package com.crishof.cicd.controller;

import com.crishof.cicd.dto.UserResponse;
import com.crishof.cicd.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@DisplayName("UserController — Tests REST")
class UserControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private UserService userService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    @DisplayName("POST /api/users debe retornar 201 Created")
    void should_return_201_on_create() throws Exception {
        UserResponse response = new UserResponse(
                1L, "alice", "alice@test.com", true, LocalDateTime.now());
        when(userService.create(any())).thenReturn(response);

        String body = """
                {"username":"alice","email":"alice@test.com"}
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.username").value("alice"));
    }

    @Test
    @DisplayName("POST /api/users con datos inválidos debe retornar 400")
    void should_return_400_on_invalid_data() throws Exception {
        String body = """
                {"username":"","email":"not-an-email"}
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/build debe retornar información del build")
    void should_return_build_info() throws Exception {
        mockMvc.perform(get("/api/build"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.app").isNotEmpty())
                .andExpect(jsonPath("$.version").isNotEmpty());
    }
}
