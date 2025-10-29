package com.gamesup.service;

import com.gamesup.dto.request.GameRequest;
import com.gamesup.dto.response.GameResponse;
import com.gamesup.entity.*;
import com.gamesup.exception.ResourceNotFoundException;
import com.gamesup.mapper.GameMapper;
import com.gamesup.repository.CategoryRepository;
import com.gamesup.repository.GameRepository;
import com.gamesup.repository.PublisherRepository;
import com.gamesup.service.impl.GameServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour GameServiceImpl.
 */
@ExtendWith(MockitoExtension.class)
class GameServiceImplTest {

    @Mock
    private GameRepository gameRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private PublisherRepository publisherRepository;

    @Mock
    private GameMapper gameMapper;

    @InjectMocks
    private GameServiceImpl gameService;

    private GameRequest gameRequest;
    private Game game;
    private GameResponse gameResponse;
    private Category category;
    private Publisher publisher;

    @BeforeEach
    void setUp() {
        category = Category.builder()
                .id(1L)
                .name("Stratégie")
                .build();

        publisher = Publisher.builder()
                .id(1L)
                .name("Asmodee")
                .build();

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

        game = Game.builder()
                .id(1L)
                .name("Catan")
                .description("Jeu de plateau stratégique")
                .price(BigDecimal.valueOf(35.99))
                .minPlayers(3)
                .maxPlayers(4)
                .minAge(10)
                .playingTime(90)
                .category(category)
                .publisher(publisher)
                .build();

        Inventory inventory = Inventory.builder()
                .id(1L)
                .game(game)
                .quantityAvailable(10)
                .quantityReserved(0)
                .build();
        game.setInventory(inventory);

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
    void createGame_shouldCreateGameSuccessfully() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(publisherRepository.findById(1L)).thenReturn(Optional.of(publisher));
        when(gameMapper.toEntity(gameRequest)).thenReturn(game);
        when(gameRepository.save(any(Game.class))).thenReturn(game);
        when(gameMapper.toResponse(game)).thenReturn(gameResponse);

        // When
        GameResponse result = gameService.createGame(gameRequest);

        // Then
        assertNotNull(result);
        assertEquals("Catan", result.getName());
        verify(categoryRepository).findById(1L);
        verify(publisherRepository).findById(1L);
        verify(gameRepository).save(any(Game.class));
    }

    @Test
    void createGame_shouldThrowException_whenCategoryNotFound() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            gameService.createGame(gameRequest);
        });

        verify(gameRepository, never()).save(any());
    }

    @Test
    void createGame_shouldThrowException_whenPublisherNotFound() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(publisherRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            gameService.createGame(gameRequest);
        });

        verify(gameRepository, never()).save(any());
    }

    @Test
    void updateGame_shouldUpdateGameSuccessfully() {
        // Given
        when(gameRepository.findById(1L)).thenReturn(Optional.of(game));
        when(gameRepository.save(any(Game.class))).thenReturn(game);
        when(gameMapper.toResponse(any(Game.class))).thenReturn(gameResponse);

        // When
        GameResponse result = gameService.updateGame(1L, gameRequest);

        // Then
        assertNotNull(result);
        verify(gameRepository).findById(1L);
        verify(gameRepository).save(any(Game.class));
    }

    @Test
    void updateGame_shouldThrowException_whenGameNotFound() {
        // Given
        when(gameRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            gameService.updateGame(1L, gameRequest);
        });

        verify(gameRepository, never()).save(any());
    }

    @Test
    void deleteGame_shouldDeleteGameSuccessfully() {
        // Given
        when(gameRepository.existsById(1L)).thenReturn(true);

        // When
        gameService.deleteGame(1L);

        // Then
        verify(gameRepository).existsById(1L);
        verify(gameRepository).deleteById(1L);
    }

    @Test
    void deleteGame_shouldThrowException_whenGameNotFound() {
        // Given
        when(gameRepository.existsById(1L)).thenReturn(false);

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            gameService.deleteGame(1L);
        });

        verify(gameRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("getGameById - Récupération réussie")
    void getGameById_shouldReturnGame() {
        // Given
        when(gameRepository.findById(1L)).thenReturn(Optional.of(game));
        when(gameMapper.toResponse(game)).thenReturn(gameResponse);

        // When
        GameResponse result = gameService.getGameById(1L);

        // Then
        assertNotNull(result);
        assertEquals("Catan", result.getName());
        verify(gameRepository).findById(1L);
    }

    @Test
    @DisplayName("getGameById - Échec si jeu inexistant")
    void getGameById_shouldThrowException_whenGameNotFound() {
        // Given
        when(gameRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            gameService.getGameById(1L);
        });
    }

    @Test
    @DisplayName("getAllGames - Récupération avec pagination")
    void getAllGames_shouldReturnPageOfGames() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<Game> games = Arrays.asList(game);
        Page<Game> gamePage = new PageImpl<>(games, pageable, games.size());

        when(gameRepository.findAll(pageable)).thenReturn(gamePage);
        when(gameMapper.toResponse(any(Game.class))).thenReturn(gameResponse);

        // When
        Page<GameResponse> result = gameService.getAllGames(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(gameRepository).findAll(pageable);
    }

    @Test
    @DisplayName("searchGamesByName - Recherche réussie")
    void searchGamesByName_shouldReturnMatchingGames() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<Game> games = Arrays.asList(game);
        Page<Game> gamePage = new PageImpl<>(games, pageable, games.size());

        when(gameRepository.searchByName("Catan", pageable)).thenReturn(gamePage);
        when(gameMapper.toResponse(any(Game.class))).thenReturn(gameResponse);

        // When
        Page<GameResponse> result = gameService.searchGamesByName("Catan", pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(gameRepository).searchByName("Catan", pageable);
    }

    @Test
    @DisplayName("getGamesByCategory - Récupération par catégorie")
    void getGamesByCategory_shouldReturnGamesInCategory() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<Game> games = Arrays.asList(game);
        Page<Game> gamePage = new PageImpl<>(games, pageable, games.size());

        when(categoryRepository.existsById(1L)).thenReturn(true);
        when(gameRepository.findByCategoryId(1L, pageable)).thenReturn(gamePage);
        when(gameMapper.toResponse(any(Game.class))).thenReturn(gameResponse);

        // When
        Page<GameResponse> result = gameService.getGamesByCategory(1L, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(categoryRepository).existsById(1L);
        verify(gameRepository).findByCategoryId(1L, pageable);
    }

    @Test
    @DisplayName("checkAvailability - Jeu disponible")
    void checkAvailability_shouldReturnTrue_whenStockSufficient() {
        // Given
        when(gameRepository.findById(1L)).thenReturn(Optional.of(game));

        // When
        boolean result = gameService.checkAvailability(1L, 5);

        // Then
        assertTrue(result);
        verify(gameRepository).findById(1L);
    }

    @Test
    @DisplayName("checkAvailability - Jeu non disponible")
    void checkAvailability_shouldReturnFalse_whenStockInsufficient() {
        // Given
        when(gameRepository.findById(1L)).thenReturn(Optional.of(game));

        // When
        boolean result = gameService.checkAvailability(1L, 20);

        // Then
        assertFalse(result);
        verify(gameRepository).findById(1L);
    }

    // TODO: Finir ce test plus tard
    // @Test
    // void testGetGamesWithComplexFilters() {
    //     // Test complexe avec plusieurs filtres combinés
    //     // À implémenter quand on aura le temps
    // }
}
