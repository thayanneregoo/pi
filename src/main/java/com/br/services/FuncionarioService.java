package com.br.services;

import com.br.dtos.FuncionarioDTO;
import com.br.exceptions.AcessoNegadoException;
import com.br.exceptions.RecursoNaoEncontradoException;
import com.br.models.enums.Papel;
import com.br.models.pessoa.Funcionario;
import com.br.repositories.FuncionarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FuncionarioService {

    private final FuncionarioRepository repository;

    public FuncionarioService(FuncionarioRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Funcionario criar(FuncionarioDTO.Request dto) {
        return repository.save(new Funcionario(dto.nome(), dto.papel()));
    }

    @Transactional(readOnly = true)
    public List<Funcionario> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Funcionario buscar(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcionário " + id + " não encontrado."));
    }

    /** Apenas o papel "gestor" pode criar, editar ou pausar produtos (Estória 3). */
    @Transactional(readOnly = true)
    public Funcionario exigirGestor(Integer id) {
        Funcionario f = buscar(id);
        if (f.getPapel() != Papel.GESTOR) {
            throw new AcessoNegadoException("Somente o papel GESTOR pode realizar esta operação.");
        }
        return f;
    }
}
