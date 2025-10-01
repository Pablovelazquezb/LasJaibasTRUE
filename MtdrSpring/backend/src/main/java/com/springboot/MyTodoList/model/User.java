package com.springboot.MyTodoList.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import javax.persistence.*;
import java.time.OffsetDateTime;
// import java.util.Set;  // Comentado temporalmente

/*
    Representación de la tabla APP_USER del esquema de base de datos
    
    CREATE TABLE APP_USER (
        user_id       NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
        username      VARCHAR2(60)  NOT NULL,
        email         VARCHAR2(150) NOT NULL,
        full_name     VARCHAR2(120),
        password_hash VARCHAR2(200) NOT NULL,
        phone         VARCHAR2(30),
        status        VARCHAR2(20)  DEFAULT 'active' NOT NULL, -- active|inactive|invited|suspended
        created_at    TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
        last_login    TIMESTAMP
    );
*/

@Entity
@Table(name = "APP_USER")
public class User {
    
    // Enumeración para el estado del usuario (debe coincidir con la BD)
    public enum UserStatus {
        ACTIVE("active"), 
        INACTIVE("inactive"), 
        INVITED("invited"), 
        SUSPENDED("suspended");
        
        private final String dbValue;
        
        UserStatus(String dbValue) {
            this.dbValue = dbValue;
        }
        
        public String getDbValue() {
            return dbValue;
        }
        
        public static UserStatus fromDbValue(String dbValue) {
            for (UserStatus status : values()) {
                if (status.dbValue.equals(dbValue)) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Unknown database value: " + dbValue);
        }
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "username", length = 60, nullable = false, unique = true)
    private String username;
    
    @Column(name = "email", length = 150, nullable = false, unique = true)
    private String email;
    
    @Column(name = "full_name", length = 120)
    private String fullName;
    
    @Column(name = "password_hash", length = 200, nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // Solo escritura, no se expone en JSON
    private String passwordHash;
    
    @Column(name = "phone", length = 30)
    private String phone;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private UserStatus status = UserStatus.ACTIVE;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;
    
    @Column(name = "last_login")
    private OffsetDateTime lastLogin;
    
    // ===========================
    // RELACIONES COMENTADAS TEMPORALMENTE
    // (Descomenta cuando crees las otras entidades)
    // ===========================
    /*
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<TeamMember> teamMemberships;
    
    @OneToMany(mappedBy = "createdBy", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<Team> createdTeams;
    
    @OneToMany(mappedBy = "createdBy", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<Project> createdProjects;
    
    @OneToMany(mappedBy = "createdBy", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<Sprint> createdSprints;
    
    @OneToMany(mappedBy = "createdBy", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<UserStory> createdStories;
    
    @OneToMany(mappedBy = "assignedUser", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<Task> assignedTasks;
    */
    
    // Constructores
    public User() {
        this.status = UserStatus.ACTIVE;
        this.createdAt = OffsetDateTime.now();
    }
    
    public User(String username, String email, String passwordHash) {
        this();
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }
    
    public User(String username, String email, String passwordHash, String fullName) {
        this(username, email, passwordHash);
        this.fullName = fullName;
    }
    
    // Métodos de callback para manejo automático de timestamps
    @PrePersist
    protected void onCreate() {
        this.createdAt = OffsetDateTime.now();
        if (this.status == null) {
            this.status = UserStatus.ACTIVE;
        }
    }
    
    // Getters y Setters
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public UserStatus getStatus() {
        return status;
    }
    
    public void setStatus(UserStatus status) {
        this.status = status;
    }
    
    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public OffsetDateTime getLastLogin() {
        return lastLogin;
    }
    
    public void setLastLogin(OffsetDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }
    
    // ===========================
    // GETTERS/SETTERS DE RELACIONES COMENTADOS
    // (Descomenta cuando crees las otras entidades)
    // ===========================
    /*
    public Set<TeamMember> getTeamMemberships() {
        return teamMemberships;
    }
    
    public void setTeamMemberships(Set<TeamMember> teamMemberships) {
        this.teamMemberships = teamMemberships;
    }
    
    public Set<Team> getCreatedTeams() {
        return createdTeams;
    }
    
    public void setCreatedTeams(Set<Team> createdTeams) {
        this.createdTeams = createdTeams;
    }
    
    public Set<Project> getCreatedProjects() {
        return createdProjects;
    }
    
    public void setCreatedProjects(Set<Project> createdProjects) {
        this.createdProjects = createdProjects;
    }
    
    public Set<Sprint> getCreatedSprints() {
        return createdSprints;
    }
    
    public void setCreatedSprints(Set<Sprint> createdSprints) {
        this.createdSprints = createdSprints;
    }
    
    public Set<UserStory> getCreatedStories() {
        return createdStories;
    }
    
    public void setCreatedStories(Set<UserStory> createdStories) {
        this.createdStories = createdStories;
    }
    
    public Set<Task> getAssignedTasks() {
        return assignedTasks;
    }
    
    public void setAssignedTasks(Set<Task> assignedTasks) {
        this.assignedTasks = assignedTasks;
    }
    */
    
    // Métodos de utilidad
    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }
    
    public boolean isInvited() {
        return status == UserStatus.INVITED;
    }
    
    public boolean isSuspended() {
        return status == UserStatus.SUSPENDED;
    }
    
    public boolean isInactive() {
        return status == UserStatus.INACTIVE;
    }
    
    public void updateLastLogin() {
        this.lastLogin = OffsetDateTime.now();
    }
    
    public void activate() {
        this.status = UserStatus.ACTIVE;
    }
    
    public void deactivate() {
        this.status = UserStatus.INACTIVE;
    }
    
    public void suspend() {
        this.status = UserStatus.SUSPENDED;
    }
    
    public void invite() {
        this.status = UserStatus.INVITED;
    }
    
    // equals y hashCode basados en username y email (campos únicos)
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        User user = (User) obj;
        return username != null && username.equals(user.username) ||
               email != null && email.equals(user.email);
    }
    
    @Override
    public int hashCode() {
        return username != null ? username.hashCode() : 
               (email != null ? email.hashCode() : 0);
    }
    
    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", lastLogin=" + lastLogin +
                '}';
    }
}