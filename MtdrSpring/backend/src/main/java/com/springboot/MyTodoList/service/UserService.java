package com.springboot.MyTodoList.service;

import com.springboot.MyTodoList.model.User;
import com.springboot.MyTodoList.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // ===========================
    // Métodos de búsqueda básicos
    // ===========================

    /**
     * Obtener todos los usuarios con paginación
     */
    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    /**
     * Obtener todos los usuarios activos
     */
    public List<User> findAllActive() {
        return userRepository.findAllActive();
    }

    /**
     * Obtener usuario por ID
     */
    public User getUserById(Long id) throws Exception {
        Optional<User> user = userRepository.findById(id);
        if (user.isPresent()) {
            return user.get();
        } else {
            throw new Exception("User not found with ID: " + id);
        }
    }

    /**
     * Obtener usuario por username
     */
    public User getUserByUsername(String username) throws Exception {
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isPresent()) {
            return user.get();
        } else {
            throw new Exception("User not found with username: " + username);
        }
    }

    /**
     * Obtener usuario por email
     */
    public User getUserByEmail(String email) throws Exception {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isPresent()) {
            return user.get();
        } else {
            throw new Exception("User not found with email: " + email);
        }
    }

    // ===========================
    // Métodos CRUD principales
    // ===========================

    /**
     * Crear nuevo usuario
     * @param user - Usuario con datos básicos (password en texto plano)
     * @return Usuario creado
     */
    public User createUser(User user) throws Exception {
        // Validaciones básicas
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new Exception("Username is required");
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new Exception("Email is required");
        }
        if (user.getPasswordHash() == null || user.getPasswordHash().trim().isEmpty()) {
            throw new Exception("Password is required");
        }

        // Validar longitudes
        if (user.getUsername().length() < 3 || user.getUsername().length() > 60) {
            throw new Exception("Username must be between 3 and 60 characters");
        }
        if (user.getEmail().length() > 150) {
            throw new Exception("Email must not exceed 150 characters");
        }
        if (user.getPasswordHash().length() < 8) {
            throw new Exception("Password must be at least 8 characters");
        }

        // Validar formato de email básico
        if (!user.getEmail().contains("@") || !user.getEmail().contains(".")) {
            throw new Exception("Invalid email format");
        }

        // Validar que username y email sean únicos
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new Exception("Username already exists: " + user.getUsername());
        }
        
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new Exception("Email already exists: " + user.getEmail());
        }

        // Configurar usuario para creación
        String plainPassword = user.getPasswordHash(); // Asumimos que viene en texto plano
        user.setPasswordHash(passwordEncoder.encode(plainPassword));
        user.setStatus(User.UserStatus.ACTIVE);
        user.setCreatedAt(OffsetDateTime.now());

        // Validar campos opcionales
        if (user.getFullName() != null && user.getFullName().length() > 120) {
            throw new Exception("Full name must not exceed 120 characters");
        }
        if (user.getPhone() != null && user.getPhone().length() > 30) {
            throw new Exception("Phone must not exceed 30 characters");
        }

        // Guardar en base de datos
        return userRepository.save(user);
    }

    /**
     * Actualizar usuario existente
     */
    public User updateUser(Long id, User userToUpdate) throws Exception {
        Optional<User> optionalUser = userRepository.findById(id);
        if (!optionalUser.isPresent()) {
            throw new Exception("User not found with ID: " + id);
        }

        User existingUser = optionalUser.get();

        // Validar email único si se está cambiando
        if (userToUpdate.getEmail() != null && !userToUpdate.getEmail().equals(existingUser.getEmail())) {
            if (userRepository.existsByEmailAndUserIdNot(userToUpdate.getEmail(), id)) {
                throw new Exception("Email already exists: " + userToUpdate.getEmail());
            }
            // Validar formato
            if (!userToUpdate.getEmail().contains("@") || !userToUpdate.getEmail().contains(".")) {
                throw new Exception("Invalid email format");
            }
            if (userToUpdate.getEmail().length() > 150) {
                throw new Exception("Email must not exceed 150 characters");
            }
            existingUser.setEmail(userToUpdate.getEmail());
        }

        // Actualizar campos opcionales
        if (userToUpdate.getFullName() != null) {
            if (userToUpdate.getFullName().length() > 120) {
                throw new Exception("Full name must not exceed 120 characters");
            }
            existingUser.setFullName(userToUpdate.getFullName());
        }
        
        if (userToUpdate.getPhone() != null) {
            if (userToUpdate.getPhone().length() > 30) {
                throw new Exception("Phone must not exceed 30 characters");
            }
            existingUser.setPhone(userToUpdate.getPhone());
        }

        // Actualizar password si se proporciona (asumimos texto plano)
        if (userToUpdate.getPasswordHash() != null && !userToUpdate.getPasswordHash().trim().isEmpty()) {
            if (userToUpdate.getPasswordHash().length() < 8) {
                throw new Exception("Password must be at least 8 characters");
            }
            existingUser.setPasswordHash(passwordEncoder.encode(userToUpdate.getPasswordHash()));
        }

        // Actualizar status si se proporciona
        if (userToUpdate.getStatus() != null) {
            existingUser.setStatus(userToUpdate.getStatus());
        }

        // Guardar cambios
        return userRepository.save(existingUser);
    }

    /**
     * Actualizar status del usuario
     */
    public User updateUserStatus(Long id, User.UserStatus status) throws Exception {
        Optional<User> optionalUser = userRepository.findById(id);
        if (!optionalUser.isPresent()) {
            throw new Exception("User not found with ID: " + id);
        }

        User user = optionalUser.get();
        user.setStatus(status);
        return userRepository.save(user);
    }

    /**
     * Actualizar último login
     */
    public void updateLastLogin(Long id) throws Exception {
        Optional<User> optionalUser = userRepository.findById(id);
        if (!optionalUser.isPresent()) {
            throw new Exception("User not found with ID: " + id);
        }

        User user = optionalUser.get();
        user.updateLastLogin();
        userRepository.save(user);
    }

    /**
     * Desactivar usuario (soft delete)
     */
    public boolean deactivateUser(Long id) throws Exception {
        Optional<User> optionalUser = userRepository.findById(id);
        if (!optionalUser.isPresent()) {
            throw new Exception("User not found with ID: " + id);
        }

        User user = optionalUser.get();
        user.setStatus(User.UserStatus.INACTIVE);
        userRepository.save(user);
        return true;
    }

    /**
     * Eliminar usuario permanentemente
     */
    public boolean deleteUserPermanently(Long id) throws Exception {
        if (!userRepository.existsById(id)) {
            throw new Exception("User not found with ID: " + id);
        }

        userRepository.deleteById(id);
        return true;
    }

    // ===========================
    // Métodos de búsqueda avanzada
    // ===========================

    /**
     * Buscar usuarios por query
     */
    public Page<User> searchUsers(String query, Pageable pageable) {
        return userRepository.searchUsers(query, pageable);
    }

    /**
     * Obtener usuarios por status
     */
    public List<User> getUsersByStatus(User.UserStatus status) {
        return userRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    /**
     * Buscar usuarios creados en un período
     */
    public List<User> getUsersCreatedBetween(OffsetDateTime startDate, OffsetDateTime endDate) {
        return userRepository.findByCreatedAtBetween(startDate, endDate);
    }

    // ===========================
    // Métodos de validación
    // ===========================

    /**
     * Verificar disponibilidad de username
     */
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    /**
     * Verificar disponibilidad de email
     */
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }

    /**
     * Validar password de un usuario
     */
    public boolean validateUserPassword(Long userId, String rawPassword) throws Exception {
        Optional<User> optionalUser = userRepository.findById(userId);
        if (!optionalUser.isPresent()) {
            throw new Exception("User not found with ID: " + userId);
        }

        User user = optionalUser.get();
        return passwordEncoder.matches(rawPassword, user.getPasswordHash());
    }

    /**
     * Validar password general
     */
    public boolean validatePassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    // ===========================
    // Métodos estadísticos
    // ===========================

    /**
     * Contar usuarios por status
     */
    public long countUsersByStatus(User.UserStatus status) {
        return userRepository.countByStatus(status);
    }

    /**
     * Contar usuarios activos
     */
    public long countActiveUsers() {
        return userRepository.countActiveUsers();
    }

    /**
     * Contar usuarios creados hoy
     */
    public long countUsersCreatedToday() {
        return userRepository.countUsersCreatedToday();
    }

    /**
     * Obtener estadísticas generales de usuarios
     */
    public Map<String, Object> getUserStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalUsers", userRepository.count());
        stats.put("activeUsers", countActiveUsers());
        stats.put("inactiveUsers", countUsersByStatus(User.UserStatus.INACTIVE));
        stats.put("suspendedUsers", countUsersByStatus(User.UserStatus.SUSPENDED));
        stats.put("invitedUsers", countUsersByStatus(User.UserStatus.INVITED));
        stats.put("usersCreatedToday", countUsersCreatedToday());
        
        return stats;
    }

    // ===========================
    // Métodos para relaciones (COMENTADOS TEMPORALMENTE)
    // ===========================

    /*
    // Obtener usuarios de un equipo
    public List<User> getUsersByTeam(Long teamId) {
        return userRepository.findUsersByTeamId(teamId);
    }
    
    // Obtener usuarios que han creado proyectos
    public List<User> getUsersWhoCreatedProjects() {
        List<User> users = userRepository.findUsersWhoCreatedProjects();
        return users;
    }
    
    // Obtener usuarios con tareas asignadas
    public List<User> getUsersWithAssignedTasks() {
        List<User> users = userRepository.findUsersWithAssignedTasks();
        return users;
    }
    */

    // ===========================
    // Métodos de utilidad
    // ===========================

    /**
     * Encriptar password
     */
    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    /**
     * Generar username disponible basado en nombre
     */
    public String generateAvailableUsername(String baseName) {
        String cleanBase = baseName.toLowerCase()
                .replaceAll("[^a-zA-Z0-9]", "_")
                .replaceAll("_+", "_")
                .replaceAll("^_|_$", "");
        
        if (cleanBase.length() < 3) {
            cleanBase = "user_" + cleanBase;
        }
        
        String username = cleanBase;
        int counter = 1;
        
        while (!isUsernameAvailable(username)) {
            username = cleanBase + "_" + counter;
            counter++;
            if (counter > 999) break; // Evitar bucle infinito
        }
        
        return username;
    }

    /**
     * Validar formato de email
     */
    public boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        return email.matches(emailRegex);
    }

    /**
     * Validar fortaleza de password
     */
    public boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = password.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.chars().anyMatch(ch -> "!@#$%^&*()_+-=[]{}|;:,.<>?".indexOf(ch) >= 0);
        
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }
}