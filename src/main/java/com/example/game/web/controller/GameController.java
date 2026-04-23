package com.example.game.web.controller;

import com.example.game.domain.model.Game;
import com.example.game.domain.model.User;
import com.example.game.domain.service.GameService;
import com.example.game.datasource.repository.UserRepository;
import com.example.game.web.mapper.WebGameMapper;
import com.example.game.web.model.LeaderboardEntry;
import com.example.game.web.model.MoveRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/game")
public class GameController {

    private final GameService gameService;
    private final UserRepository userRepository;
    private final WebGameMapper mapper = new WebGameMapper();

    public GameController(GameService gameService, UserRepository userRepository) {
        this.gameService = gameService;
        this.userRepository = userRepository;
    }

    @PostMapping("/create")
    public ResponseEntity<?> createGame(@RequestParam boolean vsComputer, HttpServletRequest request) {
        UUID userId = getUserIdFromContext();
        Game game = gameService.createGame(userId, vsComputer);
        return ResponseEntity.ok(mapper.toResponse(game, isGameOver(game), getResult(game)));
    }

    @GetMapping("/available")
    public ResponseEntity<?> getAvailableGames() {
        return ResponseEntity.ok(gameService.getAvailableGames());
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<?> joinGame(@PathVariable UUID id, HttpServletRequest request) {
        try {
            UUID userId = getUserIdFromContext();

            Game game = gameService.joinGame(id, userId);

            return ResponseEntity.ok(mapper.toResponse(game, isGameOver(game), getResult(game)));

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(404).body("Game not found");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error joining game: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getGame(@PathVariable UUID id) {
        try {
            Game game = gameService.getGameById(id);

            boolean gameOver = isGameOver(game);
            String result = getResult(game);

            return ResponseEntity.ok(mapper.toResponse(game, gameOver, result));

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(404).body("Game not found");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error fetching game: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/move")
    public ResponseEntity<?> makeMove(@PathVariable UUID id,
                                      @RequestBody MoveRequest moveRequest,
                                      HttpServletRequest request) {
        try {
            UUID userId = getUserIdFromContext();
            int x = moveRequest.getX();
            int y = moveRequest.getY();

            Game game = gameService.makeMove(id, userId, x, y);

            return ResponseEntity.ok(mapper.toResponse(game, isGameOver(game), getResult(game)));

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(404).body("Game not found");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error making move: " + e.getMessage());
        }
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<?> getUserInfo(@PathVariable UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        Map<String, Object> response = new HashMap<>();
        response.put("id", user.getId());
        response.put("login", user.getLogin());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<?> getHistory(HttpServletRequest request) {
        UUID userId = getUserIdFromContext();
        List<Game> games = gameService.getFinishedGames(userId);
        return ResponseEntity.ok(games);
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<?> getLeaderboard(@RequestParam(defaultValue = "10") int limit, HttpServletRequest request) {
        List<LeaderboardEntry> topPlayers = gameService.getTopPlayers(limit);
        return ResponseEntity.ok(topPlayers);
    }

    private UUID getUserIdFromContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new SecurityException("User not authenticated");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof UUID) {
            return (UUID) principal;
        }

        if (principal instanceof String) {
            try {
                return UUID.fromString((String) principal);
            } catch (IllegalArgumentException e) {
                throw new SecurityException("Invalid UUID format in principal", e);
            }
        }

        throw new SecurityException("Unexpected principal type: " + (principal != null ? principal.getClass().getName() : "null"));
    }

    private boolean isGameOver(Game game) {
        return gameService.isGameOver(game);
    }

    private String getResult(Game game) {
        return gameService.determineResult(game);
    }
}