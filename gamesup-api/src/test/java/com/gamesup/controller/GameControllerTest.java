package com.gamesup.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gamesup.dto.request.GameRequest;
import com.gamesup.dto.response.GameResponse;
import com.gamesup.exception.ResourceNotFoundException;
import com.gamesup.service.GameService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration pour GameController.
 */
@WebMvcTest(GameController.class)
@DisplayName("Tests d'intégration - GameController")
class GameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private GameService gameService;

    private GameRequest gameRequest;
    private GameResponse gameResponse;

    @BeforeEach
    void setUp() {
        gameRequest = GameRequest.builder()
                .name("Catan")
                .description("Jeu de plateau stratégique")
                .price(BigDecimal.valueOf(35.99))
                .minPlayers(3)
                .maxPlayers(4)
                .minAge(10)
                .playingTime(90)
                .categoryId(1L)
                .publisherId(1L)
                .initialStock(10)
                .build();

        gameResponse = GameResponse.builder()
                .id(1L)
                .name("Catan")
                .description("Jeu de plateau stratégique")
                .price(BigDecimal.valueOf(35.99))
                .minPlayers(3)
                .maxPlayers(4)
                .minAge(10)
                .playingTime(90)
                .build();
    }

    @Test
    @DisplayName("GET /api/games - Récupération liste avec pagination")
    void getAllGames_shouldReturnPageOfGames() throws Exception {
        // Given
        Page<GameResponse> page = new PageImpl<>(Arrays.asList(gameResponse), PageRequest.of(0, 10), 1);
        when(gameService.getAllGames(any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/games")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].name").value("Catan"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /api/games/{id} - Récupération d'un jeu")
    void getGameById_shouldReturnGame() throws Exception {
        // Given
        when(gameService.getGameById(1L)).thenReturn(gameResponse);

        // When & Then
        mockMvc.perform(get("/api/games/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Catan"))
                .andExpect(jsonPath("$.price").value(35.99));
    }

    @Test
    @DisplayName("GET /api/games/{id} - Erreur 404 si jeu inexistant")
    void getGameById_shouldReturn404_whenGameNotFound() throws Exception {
        // Given
        when(gameService.getGameById(999L))
                .thenThrow(new ResourceNotFoundException("Jeu non trouvé avec l'ID: 999"));

        // When & Then
        mockMvc.perform(get("/api/games/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/games/search - Recherche par nom")
    void searchGamesByName_shouldReturnMatchingGames() throws Exception {
        // Given
        Page<GameResponse> page = new PageImpl<>(Arrays.asList(gameResponse), PageRequest.of(0, 10), 1);
        when(gameService.searchGamesByName(eq("Catan"), any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/games/search")
                        .param("name", "Catan")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Catan"));
    }

    @Test
    @DisplayName("POST /api/games - Création réussie (ADMIN)")
    @WithMockUser(roles = "ADMIN")
    void createGame_shouldReturnCreated_whenUserIsAdmin() throws Exception {
        // Given
        when(gameService.createGame(any(GameRequest.class))).thenReturn(gameResponse);

        // When & Then
        mockMvc.perform(post("/api/games")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(gameRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Catan"));
    }

    @Test
    @DisplayName("POST /api/games - Échec sans authentification")
    void createGame_shouldReturn401_whenNotAuthenticated() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/games")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(gameRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /api/games - Échec avec rôle CLIENT")
    @WithMockUser(roles = "CLIENT")
    void createGame_shouldReturn403_whenUserIsClient() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/games")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(gameRequest)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("PUT /api/games/{id} - Mise à jour réussie (ADMIN)")
    @WithMockUser(roles = "ADMIN")
    void updateGame_shouldReturnOk_whenUserIsAdmin() throws Exception {
        // Given
        when(gameService.updateGame(eq(1L), any(GameRequest.class))).thenReturn(gameResponse);

        // When & Then
        mockMvc.perform(put("/api/games/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(gameRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Catan"));
    }

    @Test
    @DisplayName("DELETE /api/games/{id} - Suppression réussie (ADMIN)")
    @WithMockUser(roles = "ADMIN")
    void deleteGame_shouldReturnNoContent_whenUserIsAdmin() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/games/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/games/{id}/availability - Vérification disponibilité")
    void checkAvailability_shouldReturnTrue_whenAvailable() throws Exception {
        // Given
        when(gameService.checkAvailability(1L, 5)).thenReturn(true);

        // When & Then
        mockMvc.perform(get("/api/games/1/availability")
                        .param("quantity", "5"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    @DisplayName("GET /api/games/category/{categoryId} - Jeux par catégorie")
    void getGamesByCategory_shouldReturnGamesInCategory() throws Exception {
        // Given
        Page<GameResponse> page = new PageImpl<>(Arrays.asList(gameResponse), PageRequest.of(0, 10), 1);
        when(gameService.getGamesByCategory(eq(1L), any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/games/category/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Catan"));
    }

    @Test
    @DisplayName("GET /api/games/top-rated - Jeux les mieux notés")
    void getTopRatedGames_shouldReturnTopRatedGames() throws Exception {
        // Given
        Page<GameResponse> page = new PageImpl<>(Arrays.asList(gameResponse), PageRequest.of(0, 10), 1);
        when(gameService.getTopRatedGames(any())).thenReturn(page);

        // When & Then
        mockMvc.perform(get("/api/games/top-rated")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Catan"));
    }
}
