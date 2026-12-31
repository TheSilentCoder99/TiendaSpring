package com.sepulveda.tienda.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

  //    Pedidos con estados cerrados
  public enum Status {
    PENDING,
    CONFIRMED,
    SHIPPED,
    CANCELLED
  }

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotNull
  @Column(nullable = false)
  private LocalDateTime createdAt = LocalDateTime.now();

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column
  private Status status = Status.PENDING;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false)
  private AppUser user;

  //    Al borrar un pedido se borran todas las líneas de pedido
  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<OrderItem> items = new ArrayList<>();

  public void addItem(OrderItem item) {

    //        Se añade una nueva línea de pedido a ESTAS líneas de pedido
    items.add(item);
    //        Estas líneas de pedido pertenecen a este pedido
    item.setOrder(this); // sincroniza el lado propietario
  }

//  Anotación para indicar que la propiedad devuelta por el méthodo no debe ir a la BD
  @Transient
  public BigDecimal getTotal() {
    return items.stream().map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
  }
}
