package modelo;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "q13_fretes")
public class Frete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cliente", length = 100)
    private String cliente;

    @Column(name = "peso")
    private Double peso;

    @Column(name = "modalidade", length = 20)
    private String modalidade;

    @Column(name = "valor", precision = 10, scale = 2)
    private BigDecimal valor;

    public Frete() {
    }

    public Frete(String cliente, Double peso, String modalidade, BigDecimal valor) {
        this.cliente = cliente;
        this.peso = peso;
        this.modalidade = modalidade;
        this.valor = valor;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public Double getPeso() { return peso; }
    public void setPeso(Double peso) { this.peso = peso; }

    public String getModalidade() { return modalidade; }
    public void setModalidade(String modalidade) { this.modalidade = modalidade; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
}
