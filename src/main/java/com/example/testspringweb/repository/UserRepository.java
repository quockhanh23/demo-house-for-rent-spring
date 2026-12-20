package com.example.testspringweb.repository;

import com.example.testspringweb.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    User findUserByUsernameAndPassword(String username, String password);

    User findUserByUsername(String username);

    @Query("select u.username from User u where u.id = :id")
    Optional<String> findUsernameById(@Param("id") Long id);

    @Query(value = "select * from user where (username like CONCAT('%', :searchText, '%')) or (full_name like CONCAT('%', :searchText, '%'))", nativeQuery = true)
    List<User> findAllUser(@Param("searchText") String searchText);
}
