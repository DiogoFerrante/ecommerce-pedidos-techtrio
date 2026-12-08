package com.techtrio.ecommerce.entidade;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(name = "pagamentos")
public class PagamentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false, unique = true)
    private PedidoEntity pedido;

    @Column(nullable = false, length = 30)
    private String tipo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private LocalDate dataDoPagamento;

    @Column(nullable = false, length = 30)
    private String situacao;

    @Column(length = 255)
    private String comprovante;

    @Column(length = 100)
    private String detalhe;

    public PagamentoEntity() {
    }

    public Long getId() {
        return id;
    }

    public PedidoEntity getPedido() {
        return pedido;
    }

    public String getTipo() {
        return tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getDataDoPagamento() {
        return dataDoPagamento;
    }

    public String getSituacao() {
        return situacao;
    }

    public String getComprovante() {
        return comprovante;
    }

    public String getDetalhe() {
        return detalhe;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setPedido(PedidoEntity pedido) {
        this.pedido = pedido;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public void setDataDoPagamento(LocalDate dataDoPagamento) {
        this.dataDoPagamento = dataDoPagamento;
    }

    public void setSituacao(String situacao) {
        this.situacao = situacao;
    }

    public void setComprovante(String comprovante) {
        this.comprovante = comprovante;
    }

    public void setDetalhe(String detalhe) {
        this.detalhe = detalhe;
    }
}