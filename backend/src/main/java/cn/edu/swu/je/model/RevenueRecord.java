package cn.edu.swu.je.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "revenue_records")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "coach_user_id", nullable = false)
    private Long coachUserId;

    @Column(name = "order_id")
    private Long orderId;

    @Column(nullable = false)
    private java.math.BigDecimal amount;

    @Column(nullable = false, length = 30)
    private String type;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}