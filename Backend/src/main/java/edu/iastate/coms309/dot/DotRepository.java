package edu.iastate.coms309.dot;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DotRepository extends JpaRepository<MapDot, Long> {
    Optional<MapDot> findById(Long id);

}
