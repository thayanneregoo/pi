package com.br.services;

import com.br.dtos.CupomDTO;
import com.br.exceptions.ConflitoException;
import com.br.exceptions.RecursoNaoEncontradoException;
import com.br.models.pedido.Cupom;
import com.br.repositories.CupomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CupomService {

    private final CupomRepository repository;

    public CupomService(CupomRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Cupom criar(CupomDTO.Request dto) {
        if (repository.findByCodigoIgnoreCase(dto.codigo()).isPresent()) {
            throw new ConflitoException("Cupom " + dto.codigo() + " já existe.");
        }
        return repository.save(new Cupom(dto.codigo().toUpperCase(), dto.percentual()));
    }

    @Transactional(readOnly = true)
    public List<Cupom> listar() {
        return repository.findAll();
    }

    @Transactional
    public Cupom alterarAtivo(Integer id, boolean ativo) {
        Cupom c = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cupom " + id + " não encontrado."));
        c.setAtivo(ativo);
        return repository.save(c);
    }
}
