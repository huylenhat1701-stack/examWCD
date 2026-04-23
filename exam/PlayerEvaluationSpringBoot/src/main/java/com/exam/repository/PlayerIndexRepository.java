package com.exam.repository;

import com.exam.model.PlayerIndex;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlayerIndexRepository extends JpaRepository<PlayerIndex, Integer> {
    
    @Query(value = "SELECT pi.id as pi_id, p.player_id, p.name as player_name, p.age, " +
                   "i.index_id, i.name as index_name, pi.value " +
                   "FROM player_index pi " +
                   "JOIN player p ON pi.player_id = p.player_id " +
                   "JOIN indexer i ON pi.index_id = i.index_id " +
                   "ORDER BY p.player_id ASC, i.index_id ASC", nativeQuery = true)
    List<Object[]> findAllPlayerIndexes();

    @Query(value = "SELECT pi.id as pi_id, p.player_id, p.name as player_name, p.age, " +
                   "i.index_id, i.name as index_name, pi.value " +
                   "FROM player_index pi " +
                   "JOIN player p ON pi.player_id = p.player_id " +
                   "JOIN indexer i ON pi.index_id = i.index_id " +
                   "WHERE pi.id = ?1", nativeQuery = true)
    List<Object[]> findDTOById(Integer id);
}
