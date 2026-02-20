package com.restaurante.menu.menu.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "plato_detalles")
public class PlatoDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ingrediente;
    private String cantidad;

    @ManyToOne
    @JoinColumn(name = "plato_id")
    private Plato plato;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIngrediente() { return ingrediente; }
    public void setIngrediente(String ingrediente) { this.ingrediente = ingrediente; }
    public String getCantidad() { return cantidad; }
    public void setCantidad(String cantidad) { this.cantidad = cantidad; }
    public Plato getPlato() { return plato; }
    public void setPlato(Plato plato) { this.plato = plato; }
}
