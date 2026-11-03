package com.lifeadmin.model;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter; import lombok.Setter;
import java.time.*; import java.util.*;
@Entity @Getter @Setter
public class Item {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @NotBlank @Size(max = 120) private String name;
  @NotBlank @Size(max = 60) private String category;
  @NotNull private LocalDate purchaseDate;
  private LocalDate warrantyEnd;
  private LocalDate returnDeadline;
  @Size(max = 120) private String receiptRef;
  @Size(max = 1000) @Column(length = 1000) private String notes;
  private boolean resolved;
  private LocalDateTime createdAt = LocalDateTime.now();
  @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("id") @JsonManagedReference private List<Action> actions = new ArrayList<>();
  @Transient private StatusInfo status;
}
