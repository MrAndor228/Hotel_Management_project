package pl.pollub.hotel_management_project.room;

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
class RoomControllerIntegrationTest {

    private static final String DOUBLE_ROOM_JSON = """
            {
              "roomNumber": "101",
              "type": "DOUBLE",
              "capacity": 2,
              "pricePerNight": 250.00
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
    void createRoom_shouldReturnCreatedRoom() throws Exception {
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DOUBLE_ROOM_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.roomNumber").value("101"))
                .andExpect(jsonPath("$.type").value("DOUBLE"))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void createRoom_shouldReturnConflict_whenRoomNumberAlreadyExists() throws Exception {
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DOUBLE_ROOM_JSON))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DOUBLE_ROOM_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
    @Test
    void createRoom_shouldReturnBadRequest_whenDataIsInvalid() throws Exception {
        String invalidRoomJson = """
                {
                  "roomNumber": "",
                  "type": "DOUBLE",
                  "capacity": 0,
                  "pricePerNight": 250.00
                }
                """;

        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRoomJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.roomNumber").exists())
                .andExpect(jsonPath("$.validationErrors.capacity").exists());
    }

    @Test
    void getRoomById_shouldReturnNotFound_whenRoomDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/rooms/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getRooms_shouldReturnOnlyRoomsOfGivenType() throws Exception {
        String suiteJson = """
                {
                  "roomNumber": "301",
                  "type": "SUITE",
                  "capacity": 4,
                  "pricePerNight": 600.00
                }
                """;
        mockMvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON).content(DOUBLE_ROOM_JSON));
        mockMvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON).content(suiteJson));

        mockMvc.perform(get("/api/rooms").param("type", "SUITE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].roomNumber").value("301"));
    }
}