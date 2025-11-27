package com.example.ticketmanager.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    
    /**
     * Find a valid (not used and not expired) token by token string
     */
    @Query("SELECT t FROM PasswordResetToken t WHERE t.token = :token AND t.used = false AND t.expiresAt > :now")
    Optional<PasswordResetToken> findValidToken(@Param("token") String token, @Param("now") Instant now);
    
    /**
     * Find token by token string (regardless of validity)
     */
    Optional<PasswordResetToken> findByToken(String token);
    
    /**
     * Mark all tokens for a user as used
     */
    @Modifying
    @Transactional
    @Query("UPDATE PasswordResetToken t SET t.used = true WHERE t.user.id = :userId")
    void markAllTokensAsUsedForUser(@Param("userId") Long userId);
    
    /**
     * Delete expired tokens
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM PasswordResetToken t WHERE t.expiresAt < :now")
    void deleteExpiredTokens(@Param("now") Instant now);
    
    /**
     * Find all tokens for a user
     */
    @Query("SELECT t FROM PasswordResetToken t WHERE t.user.id = :userId ORDER BY t.expiresAt DESC")
    java.util.List<PasswordResetToken> findByUserId(@Param("userId") Long userId);
}