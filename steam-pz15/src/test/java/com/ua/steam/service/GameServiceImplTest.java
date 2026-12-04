package com.ua.steam.service;

import com.ua.steam.domain.Game;
import com.ua.steam.exception.GameNotFoundException;
import com.ua.steam.repository.GameRepository;
import com.ua.steam.service.mapper.GameMapper;
import com.ua.steam.web.dto.GameCardDto;
import com.ua.steam.web.dto.GameDetailDto;
import com.ua.steam.web.dto.GameRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GameServiceImplTest {

    private GameRepository repository;
    private GameMapper mapper;
    private GameServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(GameRepository.class);
        mapper = mock(GameMapper.class);
        service = new GameServiceImpl(repository, mapper);
    }

    @Test
    void findAllWithoutGenreReturnsAllMappedCards() {
        Game g1 = sampleGame(1L, "The Witcher 3: Wild Hunt", "RPG");
        Game g2 = sampleGame(2L, "Hades", "Roguelike");
        GameCardDto c1 = new GameCardDto(1L, "The Witcher 3: Wild Hunt", "CD Projekt Red", new BigDecimal("39.99"), "/covers/w3.jpg");
        GameCardDto c2 = new GameCardDto(2L, "Hades", "Supergiant Games", new BigDecimal("24.99"), "/covers/hades.jpg");

        when(repository.findAll()).thenReturn(List.of(g1, g2));
        when(mapper.toCard(g1)).thenReturn(c1);
        when(mapper.toCard(g2)).thenReturn(c2);

        List<GameCardDto> result = service.findAll(null);

        assertThat(result).containsExactly(c1, c2);
        verify(repository).findAll();
        verify(repository, never()).findByGenre(any());
    }

    @Test
    void findAllWithBlankGenreReturnsAllMappedCards() {
        Game g1 = sampleGame(1L, "The Witcher 3: Wild Hunt", "RPG");
        GameCardDto c1 = new GameCardDto(1L, "The Witcher 3: Wild Hunt", "CD Projekt Red", new BigDecimal("39.99"), "/covers/w3.jpg");

        when(repository.findAll()).thenReturn(List.of(g1));
        when(mapper.toCard(g1)).thenReturn(c1);

        List<GameCardDto> result = service.findAll("   ");

        assertThat(result).containsExactly(c1);
        verify(repository).findAll();
        verify(repository, never()).findByGenre(any());
    }

    @Test
    void findAllWithGenreFiltersViaRepository() {
        Game rpg = sampleGame(1L, "The Witcher 3: Wild Hunt", "RPG");
        GameCardDto card = new GameCardDto(1L, "The Witcher 3: Wild Hunt", "CD Projekt Red", new BigDecimal("39.99"), "/covers/w3.jpg");

        when(repository.findByGenre("RPG")).thenReturn(List.of(rpg));
        when(mapper.toCard(rpg)).thenReturn(card);

        List<GameCardDto> result = service.findAll("RPG");

        assertThat(result).containsExactly(card);
        verify(repository).findByGenre("RPG");
        verify(repository, never()).findAll();
    }

    @Test
    void findByIdExistingReturnsDetailDto() {
        Game game = sampleGame(1L, "The Witcher 3: Wild Hunt", "RPG");
        GameDetailDto detail = sampleDetail(1L, "The Witcher 3: Wild Hunt", "RPG");

        when(repository.findById(1L)).thenReturn(Optional.of(game));
        when(mapper.toDetail(game)).thenReturn(detail);

        GameDetailDto result = service.findById(1L);

        assertThat(result).isEqualTo(detail);
        verify(repository).findById(1L);
        verify(mapper).toDetail(game);
    }

    @Test
    void findByIdNotExistingThrowsGameNotFoundException() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(GameNotFoundException.class)
                .hasMessageContaining("999");

        verify(mapper, never()).toDetail(any());
    }

    @Test
    void createSavesAndReturnsDetailWithAssignedId() {
        GameRequest request = new GameRequest(
                "Hollow Knight", "Team Cherry", new BigDecimal("14.99"),
                2017, "Metroidvania", "/covers/hk.jpg", "Підземна пригода."
        );
        Game mapped = new Game(99L, "Hollow Knight", "Team Cherry", new BigDecimal("14.99"),
                2017, "/covers/hk.jpg", "Підземна пригода.", "Metroidvania");
        Game saved = new Game(6L, "Hollow Knight", "Team Cherry", new BigDecimal("14.99"),
                2017, "/covers/hk.jpg", "Підземна пригода.", "Metroidvania");
        GameDetailDto expected = new GameDetailDto(6L, "Hollow Knight", "Team Cherry", new BigDecimal("14.99"),
                2017, "/covers/hk.jpg", "Підземна пригода.", "Metroidvania");

        when(mapper.toDomain(request)).thenReturn(mapped);
        when(repository.save(mapped)).thenReturn(saved);
        when(mapper.toDetail(saved)).thenReturn(expected);

        GameDetailDto result = service.create(request);

        assertThat(result.id()).isEqualTo(6L);
        assertThat(result).isEqualTo(expected);
        assertThat(mapped.getId()).isNull();
        verify(repository).save(mapped);
    }

    @Test
    void updateExistingSavesWithPathIdAndReturnsDetailDto() {
        Game existing = sampleGame(1L, "The Witcher 3: Wild Hunt", "RPG");
        GameRequest request = new GameRequest(
                "The Witcher 3: Complete Edition", "CD Projekt Red", new BigDecimal("49.99"),
                2015, "RPG", "/covers/w3-complete.jpg", "Повне видання."
        );
        Game toSave = new Game(null, "The Witcher 3: Complete Edition", "CD Projekt Red", new BigDecimal("49.99"),
                2015, "/covers/w3-complete.jpg", "Повне видання.", "RPG");
        Game saved = new Game(1L, "The Witcher 3: Complete Edition", "CD Projekt Red", new BigDecimal("49.99"),
                2015, "/covers/w3-complete.jpg", "Повне видання.", "RPG");
        GameDetailDto expected = new GameDetailDto(1L, "The Witcher 3: Complete Edition", "CD Projekt Red", new BigDecimal("49.99"),
                2015, "/covers/w3-complete.jpg", "Повне видання.", "RPG");

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(mapper.toDomain(request)).thenReturn(toSave);
        when(repository.save(toSave)).thenReturn(saved);
        when(mapper.toDetail(saved)).thenReturn(expected);

        GameDetailDto result = service.update(1L, request);

        assertThat(result).isEqualTo(expected);
        assertThat(toSave.getId()).isEqualTo(1L);
        verify(repository).save(toSave);
    }

    @Test
    void updateNotExistingThrowsGameNotFoundExceptionAndDoesNotSave() {
        GameRequest request = new GameRequest(
                "Unknown", "Studio", new BigDecimal("19.99"),
                2024, "RPG", "/covers/x.jpg", "Опис"
        );
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(999L, request))
                .isInstanceOf(GameNotFoundException.class)
                .hasMessageContaining("999");

        verify(repository, never()).save(any());
        verify(mapper, never()).toDomain(any());
    }

    @Test
    void deleteExistingCallsRepositoryDeleteById() {
        when(repository.deleteById(2L)).thenReturn(true);

        service.delete(2L);

        verify(repository).deleteById(2L);
    }

    @Test
    void deleteNotExistingThrowsGameNotFoundException() {
        when(repository.deleteById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(GameNotFoundException.class)
                .hasMessageContaining("999");

        verify(repository).deleteById(999L);
    }

    private Game sampleGame(Long id, String title, String genre) {
        return new Game(id, title, "CD Projekt Red", new BigDecimal("39.99"),
                2015, "/covers/w3.jpg", "Опис гри", genre);
    }

    private GameDetailDto sampleDetail(Long id, String title, String genre) {
        return new GameDetailDto(id, title, "CD Projekt Red", new BigDecimal("39.99"),
                2015, "/covers/w3.jpg", "Опис гри", genre);
    }
}
