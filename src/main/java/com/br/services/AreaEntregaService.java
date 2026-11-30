package com.br.services;

import com.br.exceptions.ConflitoException;
import com.br.exceptions.RecursoNaoEncontradoException;
import com.br.interfaces.InterfaceCrud;
import com.br.models.pessoa.AreaEntrega;
import com.br.repositories.AreaEntregaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AreaEntregaService implements InterfaceCrud<AreaEntrega, Integer> {

    private final AreaEntregaRepository repository;

    public AreaEntregaService(AreaEntregaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public AreaEntrega inserir(AreaEntrega area) {
        if (repository.findByBairroIgnoreCase(area.getBairro()).isPresent()) {
            throw new ConflitoException("Bairro " + area.getBairro() + " já está cadastrado na área de entrega.");
        }
        return repository.save(area);
    }

    @Override
    @Transactional(readOnly = true)
    public AreaEntrega buscar(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Área de entrega " + id + " não encontrada."));
    }

    @Override
    @Transactional
    public AreaEntrega editar(Integer id, AreaEntrega nova) {
        AreaEntrega a = buscar(id);
        a.setBairro(nova.getBairro());
        a.setTaxaEntrega(nova.getTaxaEntrega());
        a.setPedidoMinimo(nova.getPedidoMinimo());
        return repository.save(a);
    }

    @Override
    @Transactional
    public void deletar(Integer id) {
        repository.delete(buscar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AreaEntrega> listarTodos() {
        return repository.findAll();
    }
}
