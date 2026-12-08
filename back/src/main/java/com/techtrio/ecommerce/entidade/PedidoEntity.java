package com.techtrio.ecommerce.entidade;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(name = "pedidos")
public class PedidoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private ClienteEntity cliente;

    @Column(nullable = false)
    private LocalDate data;

    @Column(nullable = false, length = 30)
    private String situacao;

    public PedidoEntity() {
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public ClienteEntity getCliente() {
        return cliente;
    }

    public LocalDate getData() {
        return data;
    }

    public String getSituacao() {
        return situacao;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public void setCliente(ClienteEntity cliente) {
        this.cliente = cliente;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public void setSituacao(String situacao) {
        this.situacao = situacao;
    }
}