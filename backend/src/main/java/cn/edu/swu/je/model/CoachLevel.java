package cn.edu.swu.je.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "coach_levels")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CoachLevel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    // 等级阈值
    @Column(name = "points_threshold")
    private Integer pointsThreshold;//不同于int Integer 是一个包装类，而 int 是一个基本类型，Integer 可以为 null，而 int 不能为 null

    //抽成比例
    @Column(name = "commission_rate")
    private BigDecimal commissionRate;//对SQL Server而言，Decimal可用来保存具有小数点而且数值确定的数值，它不像float和real是用来保存近似值。

    private String benefits;
}
