//package ar.edu.itba.paw.models.db;
//
//
//import org.hibernate.annotations.Entity;
//
//import javax.persistence.*;
//
//import java.time.LocalDateTime;
//
//@Entity
//public class VerificationToken {
//
//    private static final int EXPIRATION_HOURS = 24;
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @Column(nullable = false)
//    private String token;
//
//    @OneToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "user_id", nullable = false)
//    private User user;
//
//    @Column(nullable = false)
//    private LocalDateTime expiryDate;
//
//    public VerificationToken() {
//        this.expiryDate = calculateExpiryDate();
//    }
//
//    public VerificationToken(User user, String token) {
//        this.user = user;
//        this.token = token;
//        this.expiryDate = calculateExpiryDate();
//    }
//
//    private LocalDateTime calculateExpiryDate() {
//        return LocalDateTime.now().plusHours(VerificationToken.EXPIRATION_HOURS);
//    }
//
//    // Getters and setters
//
//    public Long getId() {
//        return id;
//    }
//
//    public void setId(Long id) {
//        this.id = id;
//    }
//
//    public String getToken() {
//        return token;
//    }
//
//    public void setToken(String token) {
//        this.token = token;
//    }
//
//    public User getUser() {
//        return user;
//    }
//
//    public void setUser(User user) {
//        this.user = user;
//    }
//
//    public LocalDateTime getExpiryDate() {
//        return expiryDate;
//    }
//
//    public void setExpiryDate(LocalDateTime expiryDate) {
//        this.expiryDate = expiryDate;
//    }
//}
