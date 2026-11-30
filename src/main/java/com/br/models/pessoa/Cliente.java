package com.br.models.pessoa;

import jakarta.persistence.*;

@Entity
@Table(name = "TB_CLIENTE")
public class Cliente extends Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private Integer id;
    @Column(nullable = false, unique = true, length = 15)
    private String telefone;
    @Column(length = 150)
    private String email;
    @Column(name = "telefone_verificado", nullable = false)
    private boolean telefoneVerificado = false;

    public Cliente() {
    }

    public Cliente(String nome, String telefone, String email) {
        super(nome);
        this.telefone = telefone;
        this.email = email;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public boolean isTelefoneVerificado() { return telefoneVerificado; }
    public void setTelefoneVerificado(boolean v) { this.telefoneVerificado = v; }

    @Override
    public String getPerfil() {
        return "CLIENTE";
    }
}
