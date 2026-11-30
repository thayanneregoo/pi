package com.br.models.pessoa;

import com.br.models.enums.Papel;
import jakarta.persistence.*;

@Entity
@Table(name = "TB_FUNCIONARIO")
public class Funcionario extends Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_funcionario")
    private Integer id;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Papel papel;

    public Funcionario() {
    }

    public Funcionario(String nome, Papel papel) {
        super(nome);
        this.papel = papel;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Papel getPapel() { return papel; }
    public void setPapel(Papel papel) { this.papel = papel; }

    @Override
    public String getPerfil() {
        return papel.name();
    }
}
