package com.example.game.domain.impl;

import com.example.game.domain.model.Board;
import com.example.game.domain.model.Game;
import com.example.game.datasource.repository.GameRepository;
import com.example.game.domain.service.GameService;
import com.example.game.web.model.LeaderboardEntry;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class GameServiceImpl implements GameService {

    private final GameRepository repository;
    private static final int PLAYER_SYMBOL = 1;
    private static final int COMPUTER_SYMBOL = -1;

    public GameServiceImpl(GameRepository repository) {
        this.repository = repository;
    }

    @Override
    public Game createGame(UUID creatorId, boolean vsComputer) {
        Game game = new Game(UUID.randomUUID(), creatorId, vsComputer);
        return repository.save(game);
    }

    @Override
    public Game joinGame(UUID gameId, UUID playerId) {
        Game game = repository.findById(gameId)
                .orElseThrow(() -> new NoSuchElementException("Game not found"));

        if (game.getState() != Game.GameState.WAITING) {
            throw new IllegalStateException("Game is not waiting for players (Status: " + game.getState() + ")");
        }
        if (game.getPlayer1Id().equals(playerId)) {
            throw new IllegalStateException("You are already the creator of this game");
        }

        game.setPlayer2Id(playerId);
        game.setPlayer2Symbol(-1);
        game.setState(Game.GameState.PLAYER_1_TURN);
        return repository.save(game);
    }

    @Override
    public Iterable<Game> getAvailableGames() {
        return repository.findByState(Game.GameState.WAITING);
    }

    @Override
    public Game getGameById(UUID gameId) {
        return repository.findById(gameId)
                .orElseThrow(() -> new NoSuchElementException("Game with ID " + gameId + " not found"));
    }

    @Override
    public Game makeMove(UUID gameId, UUID playerId, int x, int y) {
        Game game = repository.findById(gameId)
                .orElseThrow(() -> new NoSuchElementException("Game not found"));

        if (game.getState() == Game.GameState.WAITING) {
            throw new IllegalStateException("Game has not started yet. Wait for second player.");
        }
        if (isGameOver(game.getState())) {
            throw new IllegalStateException("Game is already over. Result: " + game.getState());
        }

        boolean isPlayer1Turn = game.getState() == Game.GameState.PLAYER_1_TURN;
        UUID currentPlayerId = isPlayer1Turn ? game.getPlayer1Id() : game.getPlayer2Id();
        int currentSymbol = isPlayer1Turn ? game.getPlayer1Symbol() : game.getPlayer2Symbol();

        if (!currentPlayerId.equals(playerId)) {
            throw new IllegalStateException("It is not your turn. Current turn: " + (isPlayer1Turn ? "Player 1" : "Player 2"));
        }

        Board board = game.getBoard();

        if (board.getCell(x, y) != 0) {
            throw new IllegalArgumentException("Cell (" + x + "," + y + ") is already occupied");
        }

        board.setCell(x, y, currentSymbol);
        game.setBoard(board);

        Game.GameState resultState = checkGameState(board, currentSymbol);

        if (resultState != null) {
            game.setState(resultState);
            return repository.save(game);
        }

        if (game.getPlayer2Id() == null) {
            game = makeComputerMove(game);
        } else {
            game.setState(isPlayer1Turn ? Game.GameState.PLAYER_2_TURN : Game.GameState.PLAYER_1_TURN);
        }

        return repository.save(game);
    }

    public Game makeComputerMove(Game game) {
        Board board = game.getBoard();
        int[] bestMove = minimax(board, COMPUTER_SYMBOL);

        if (bestMove == null || bestMove[0] == -1) {
            game.setState(Game.GameState.DRAW);
            return game;
        }

        Board newBoard = new Board(board.getGrid());
        newBoard.setCell(bestMove[0], bestMove[1], COMPUTER_SYMBOL);
        game.setBoard(newBoard);

        Game.GameState resultState = checkGameState(newBoard, COMPUTER_SYMBOL);

        if (resultState != null) {
            game.setState(resultState);
        } else {
            game.setState(Game.GameState.PLAYER_1_TURN);
        }

        return game;
    }

    private Game.GameState checkGameState(Board board, int lastPlayerSymbol) {
        if (checkWin(board, lastPlayerSymbol)) {
            if (lastPlayerSymbol == 1) return Game.GameState.PLAYER_1_WIN;
            else return Game.GameState.PLAYER_2_WIN;
        }
        if (isDraw(board)) {
            return Game.GameState.DRAW;
        }
        return null;
    }

    private boolean isGameOver(Game.GameState state) {
        return state == Game.GameState.DRAW ||
                state == Game.GameState.PLAYER_1_WIN ||
                state == Game.GameState.PLAYER_2_WIN;
    }

    private int[] minimax(Board board, int player) {
        if (checkWin(board, 1)) return new int[]{-1, -1, 10};
        if (checkWin(board, -1)) return new int[]{-1, -1, -10};
        if (isDraw(board)) return new int[]{-1, -1, 0};

        int bestScore = player == -1 ? Integer.MAX_VALUE : Integer.MIN_VALUE;
        int[] bestMove = null;

        for (int i = 0; i < board.getSize(); i++) {
            for (int j = 0; j < board.getSize(); j++) {
                if (board.getCell(i, j) == 0) {
                    board.setCell(i, j, player);
                    int[] result = minimax(board, player == -1 ? 1 : -1);
                    board.setCell(i, j, 0);

                    int score = result[2];
                    if (player == -1) {
                        if (score < bestScore) { bestScore = score; bestMove = new int[]{i, j, score}; }
                    } else {
                        if (score > bestScore) { bestScore = score; bestMove = new int[]{i, j, score}; }
                    }
                }
            }
        }
        return bestMove != null ? bestMove : new int[]{-1, -1, 0};
    }

    private boolean checkWin(Board board, int player) {
        int size = board.getSize();
        for (int i = 0; i < size; i++) {
            if (board.getCell(i, 0) == player && board.getCell(i, 1) == player && board.getCell(i, 2) == player) return true;
            if (board.getCell(0, i) == player && board.getCell(1, i) == player && board.getCell(2, i) == player) return true;
        }
        if (board.getCell(0, 0) == player && board.getCell(1, 1) == player && board.getCell(2, 2) == player) return true;
        if (board.getCell(0, 2) == player && board.getCell(1, 1) == player && board.getCell(2, 0) == player) return true;
        return false;
    }

    private boolean isDraw(Board board) {
        for (int i = 0; i < board.getSize(); i++)
            for (int j = 0; j < board.getSize(); j++)
                if (board.getCell(i, j) == 0) return false;
        return true;
    }

    @Override
    public String determineResult(Game game) {
        Game.GameState state = game.getState();

        if (state == Game.GameState.DRAW) return "DRAW";
        if (state == Game.GameState.PLAYER_1_WIN) return "PLAYER_1_WIN";
        if (state == Game.GameState.PLAYER_2_WIN) return "PLAYER_2_WIN";

        return null;
    }
    @Override
    public boolean isGameOver(Game game) {
        Game.GameState state = game.getState();
        return state == Game.GameState.DRAW ||
                state == Game.GameState.PLAYER_1_WIN ||
                state == Game.GameState.PLAYER_2_WIN;
    }
    @Override public Optional<Game> getStoredGame(UUID id) { return repository.findById(id); }

    @Override
    public List<Game> getFinishedGames(UUID userId) {
        return repository.findFinishedGamesByUser(userId);
    }

    @Override
    public List<LeaderboardEntry> getTopPlayers(int limit) {
        List<Object[]> results = repository.getTopPlayers(limit);
        return results.stream()
                .map(row -> new LeaderboardEntry(
                        (UUID) row[0],
                        (String) row[1],
                        row[2] != null ? ((Number) row[2]).doubleValue() : 0.0
                ))
                .collect(Collectors.toList());
    }
}