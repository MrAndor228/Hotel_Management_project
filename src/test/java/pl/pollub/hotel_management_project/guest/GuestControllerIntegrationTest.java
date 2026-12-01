package pl.pollub.hotel_management_project.guest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class GuestControllerIntegrationTest {

    private static final String GUEST_JSON = """
            {
              "firstName": "Jan",
              "lastName": "Kowalski",
              "email": "jan@example.com",
              "phoneNumber": "+48 123 456 789",
              "documentNumber": "ABC123456"
            }
            """;

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void createGuest_shouldReturnCreatedGuest() throws Exception {
        mockMvc.perform(post("/api/guests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GUEST_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.lastName").value("Kowalski"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void createGuest_shouldReturnBadRequest_whenEmailIsInvalid() throws Exception {
        String invalidGuestJson = """
                {
                  "firstName": "Jan",
                  "lastName": "Kowalski",
                  "email": "not-an-email",
                  "phoneNumber": "+48 123 456 789",
                  "documentNumber": "ABC123456"
                }
                """;

        mockMvc.perform(post("/api/guests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidGuestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.email").exists());
    }

    @Test
    void createGuest_shouldReturnConflict_whenEmailAlreadyExists() throws Exception {
        mockMvc.perform(post("/api/guests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GUEST_JSON))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/guests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GUEST_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void getGuests_shouldFindGuestByPartOfLastName() throws Exception {
        mockMvc.perform(post("/api/guests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(GUEST_JSON));

        mockMvc.perform(get("/api/guests").param("lastName", "kowal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("jan@example.com"));
    }

    @Test
    void deleteGuest_shouldRemoveGuest() throws Exception {
        String guestLocation = mockMvc.perform(post("/api/guests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GUEST_JSON))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        mockMvc.perform(delete(guestLocation))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(guestLocation))
                .andExpect(status().isNotFound());
    }
}
