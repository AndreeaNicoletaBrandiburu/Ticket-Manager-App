package com.example.ticketmanager.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByEmail(String email);
  Optional<User> findByEmailIgnoreCase(String email);
  boolean existsByEmailIgnoreCase(String email);

  @Query("""
    select u from User u
    where lower(u.email) like concat('%', :q, '%')
       or lower(u.name) like concat('%', :q, '%')
  """)
  List<User> search(@Param("q") String q);
}
