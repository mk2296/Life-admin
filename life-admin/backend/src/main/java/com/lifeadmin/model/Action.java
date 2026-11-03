package com.lifeadmin.model;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.LocalDateTime;
@Entity @Getter @Setter
public class Action {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable = false) private String title;
  private boolean completed;
  private LocalDateTime completedAt;
  private LocalDateTime createdAt = LocalDateTime.now();
  @ManyToOne(fetch = FetchType.LAZY, optional = false) @JsonBackReference private Item item;
}
