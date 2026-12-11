package com.svalero.games.repository;

import com.svalero.games.domain.Game;
import com.svalero.games.domain.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GameRepository extends CrudRepository<Game, Long> {

    List<Game> findAll();
    Game findByTitle(String title);
    List<Game> findByPublisher(String publisher);
    List<Game> findByPublisherAndPrice(String publisher, float price);

    @Query("""
SELECT game
FROM Game game
WHERE (:rate IS NULL OR game.rate = :rate)
AND (:publisher IS NULL OR game.publisher = :publisher)
AND (:maxUsers IS NULL OR game.maxUsers = :maxUsers)
""")
    List<Game> findWithFilters(@Param("rate") Integer rate, @Param("publisher") String publisher, @Param("maxUsers") Integer maxUsers);
}
