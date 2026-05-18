package cn.edu.swu.je.model;
import lombok.*;
import jakarta.persistence.*;
import cn.edu.swu.je.enums.CoachStatus;


@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "coach_profiles")
public class CoachProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id" , nullable = false)
    private User user;//关联User

    @ManyToOne
    @JoinColumn(name = "level_id" )
    private CoachLevel level;//关联CoachLevel

    private String bio;//教练简介
    private String expertise;//教练专业领域
    private String certificate;//教练证书

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private CoachStatus status = CoachStatus.ACTIVE;

    @Column(name = "total_points")
    @Builder.Default
    private int totalPoints = 0;  
}
