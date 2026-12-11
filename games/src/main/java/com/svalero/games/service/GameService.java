package com.svalero.games.service;

import com.svalero.games.domain.Game;
import com.svalero.games.domain.User;
import com.svalero.games.exception.GameExistsAlreadyException;
import com.svalero.games.exception.GameNotFoundException;
import com.svalero.games.exception.UserNotFoundException;
import com.svalero.games.repository.GameRepository;
import com.svalero.games.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class GameService {

    @Autowired
    private GameRepository gameRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ModelMapper modelMapper;

    public List<Game> getGames(Integer rate, String publisher, Integer maxUsers) {
        List<Game> games = gameRepository.findWithFilters(rate, publisher, maxUsers);
        return games;
    }

    public Game getGame(long gameId) throws GameNotFoundException {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(GameNotFoundException::new);
        return game;
    }

    public Game addGame(Game game) throws GameExistsAlreadyException {
        Game oldGame = gameRepository.findByTitle(game.getTitle());
        if (oldGame != null) {
            throw new GameExistsAlreadyException();
        }

        game.setRegisteredDate(LocalDate.now());
        Game newGame = gameRepository.save(game);
        return newGame;
    }

    public void deleteGame(long gameId) throws GameNotFoundException {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(GameNotFoundException::new);
        gameRepository.delete(game);
    }

    public Game updateGame(long gameId, Game game) throws GameNotFoundException, GameExistsAlreadyException {
        Game oldGame = gameRepository.findById(gameId)
                .orElseThrow(GameNotFoundException::new);

        Game newGame = gameRepository.findByTitle(game.getTitle());
        if (newGame != null && !oldGame.getTitle().equals(game.getTitle())) {
            throw new GameExistsAlreadyException("The new title exists already");
        }

        modelMapper.map(game, oldGame);
        Game updatedGame = gameRepository.save(oldGame);
        return updatedGame;
    }

    public void addUser(long gameId, long userId) throws GameNotFoundException, UserNotFoundException {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(GameNotFoundException::new);
        User user = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        game.getUsers().add(user);
        gameRepository.save(game);
    }
}
