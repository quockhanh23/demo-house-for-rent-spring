package com.example.testspringweb.repository;

import com.example.testspringweb.models.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> getAllByIdHouse(Long idHouse);

    Optional<Review> findFirstByIdUserAndIdHouse(Long idUser, Long idHouse);
}
