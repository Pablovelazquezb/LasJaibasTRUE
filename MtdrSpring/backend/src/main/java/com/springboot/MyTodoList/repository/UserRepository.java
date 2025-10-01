package com.springboot.MyTodoList.repository;

import com.springboot.MyTodoList.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // ===========================
    // Métodos de búsqueda básicos
    // ===========================
    
    /**
     * Buscar usuario por username
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Buscar usuario por email
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Verificar si existe un username
     */
    boolean existsByUsername(String username);
    
    /**
     * Verificar si existe un email
     */
    boolean existsByEmail(String email);
    
    /**
     * Verificar si existe username excluyendo un ID específico (para updates)
     */
    boolean existsByUsernameAndUserIdNot(String username, Long userId);
    
    /**
     * Verificar si existe email excluyendo un ID específico (para updates)
     */
    boolean existsByEmailAndUserIdNot(String email, Long userId);

    // ===========================
    // Métodos por estado/status
    // ===========================
    
    /**
     * Buscar todos los usuarios activos
     */
    @Query("SELECT u FROM User u WHERE u.status = 'ACTIVE' ORDER BY u.createdAt DESC")
    List<User> findAllActive();
    
    /**
     * Buscar usuarios por status
     */
    List<User> findByStatusOrderByCreatedAtDesc(User.UserStatus status);
    
    /**
     * Buscar usuarios activos con paginación
     */
    Page<User> findByStatus(User.UserStatus status, Pageable pageable);

    // ===========================
    // Métodos de búsqueda avanzada
    // ===========================
    
    /**
     * Búsqueda general por nombre completo, username o email
     */
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<User> searchUsers(@Param("query") String query, Pageable pageable);
    
    /**
     * Búsqueda por nombre completo
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.fullName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<User> findByFullNameContainingIgnoreCase(@Param("name") String name);
    
    /**
     * Buscar usuarios creados en un rango de fechas
     */
    @Query("SELECT u FROM User u WHERE u.createdAt BETWEEN :startDate AND :endDate ORDER BY u.createdAt DESC")
    List<User> findByCreatedAtBetween(@Param("startDate") OffsetDateTime startDate, 
                                      @Param("endDate") OffsetDateTime endDate);

    // ===========================
    // Métodos de actualización
    // ===========================
    
    /**
     * Actualizar último login
     */
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.lastLogin = :lastLogin WHERE u.userId = :userId")
    int updateLastLogin(@Param("userId") Long userId, @Param("lastLogin") OffsetDateTime lastLogin);
    
    /**
     * Actualizar status del usuario
     */
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.status = :status WHERE u.userId = :userId")
    int updateUserStatus(@Param("userId") Long userId, @Param("status") User.UserStatus status);

    // ===========================
    // Métodos estadísticos
    // ===========================
    
    /**
     * Contar usuarios por status
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.status = :status")
    long countByStatus(@Param("status") User.UserStatus status);
    
    /**
     * Contar usuarios activos
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.status = 'ACTIVE'")
    long countActiveUsers();
    
    /**
     * Contar usuarios creados hoy
     */
    @Query("SELECT COUNT(u) FROM User u WHERE DATE(u.createdAt) = CURRENT_DATE")
    long countUsersCreatedToday();

    // ===========================
    // Métodos para relaciones (COMENTADOS TEMPORALMENTE)
    // ===========================
    
    /*
    // Buscar usuarios miembros de un equipo específico
    @Query("SELECT DISTINCT u FROM User u JOIN u.teamMemberships tm WHERE tm.team.teamId = :teamId")
    List<User> findUsersByTeamId(@Param("teamId") Long teamId);
    */
}