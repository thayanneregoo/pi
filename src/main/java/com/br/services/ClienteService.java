package com.br.services;

import com.br.dtos.ClienteDTO;
import com.br.exceptions.ConflitoException;
import com.br.exceptions.RecursoNaoEncontradoException;
import com.br.exceptions.RegraNegocioException;
import com.br.interfaces.InterfaceCrud;
import com.br.models.pessoa.Cliente;
import com.br.repositories.ClienteRepository;
import com.br.repositories.EnderecoRepository;
import com.br.repositories.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ClienteService implements InterfaceCrud<Cliente, Integer> {

    private record Otp(String codigo, LocalDateTime expiraEm) {
    }

    private final Map<Integer, Otp> otps = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    private final ClienteRepository repository;
    private final EnderecoRepository enderecoRepository;
    private final PedidoRepository pedidoRepository;
    private final NotificacaoService notificacao;

    public ClienteService(ClienteRepository repository, EnderecoRepository enderecoRepository,
                          PedidoRepository pedidoRepository, NotificacaoService notificacao) {
        this.repository = repository;
        this.enderecoRepository = enderecoRepository;
        this.pedidoRepository = pedidoRepository;
        this.notificacao = notificacao;
    }

    @Override
    @Transactional
    public Cliente inserir(Cliente cliente) {
        if (repository.existsByTelefone(cliente.getTelefone())) {
            throw new ConflitoException("Já existe cliente com o telefone " + cliente.getTelefone() + ".");
        }
        cliente.setTelefoneVerificado(false);
        return repository.save(cliente);
    }

    @Override
    @Transactional(readOnly = true)
    public Cliente buscar(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente " + id + " não encontrado."));
    }

    /** Permite completar o cadastro depois do primeiro pedido (e-mail, nome). Trocar o telefone exige nova verificação. */
    @Override
    @Transactional
    public Cliente editar(Integer id, Cliente novo) {
        Cliente c = buscar(id);
        if (!c.getTelefone().equals(novo.getTelefone())) {
            if (repository.existsByTelefone(novo.getTelefone())) {
                throw new ConflitoException("Já existe cliente com o telefone " + novo.getTelefone() + ".");
            }
            c.setTelefone(novo.getTelefone());
            c.setTelefoneVerificado(false);
        }
        c.setNome(novo.getNome());
        c.setEmail(novo.getEmail());
        return repository.save(c);
    }

    /**
     * LGPD: exclusão sob solicitação do titular. Com pedidos no histórico, os dados pessoais
     * são anonimizados (preserva a integridade dos pedidos); sem pedidos, o registro é removido.
     */
    @Override
    @Transactional
    public void deletar(Integer id) {
        Cliente c = buscar(id);
        if (pedidoRepository.existsByClienteId(id)) {
            c.setNome("ANONIMIZADO");
            c.setTelefone("ANON" + id);
            c.setEmail(null);
            c.setTelefoneVerificado(false);
            repository.save(c);
        } else {
            enderecoRepository.deleteByClienteId(id);
            repository.delete(c);
        }
        otps.remove(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cliente> listarTodos() {
        return repository.findAll();
    }

    // ---------- OTP ----------

    public ClienteDTO.OtpResponse solicitarOtp(Integer id) {
        Cliente c = buscar(id);
        String codigo = String.format("%06d", random.nextInt(1_000_000));
        otps.put(id, new Otp(codigo, LocalDateTime.now().plusMinutes(5)));
        notificacao.notificarCliente(c.getTelefone(), "Seu código de verificação é " + codigo);
        return new ClienteDTO.OtpResponse("Código enviado (válido por 5 minutos).", codigo);
    }

    @Transactional
    public ClienteDTO.Response verificarOtp(Integer id, String codigo) {
        Cliente c = buscar(id);
        Otp otp = otps.get(id);
        if (otp == null || otp.expiraEm().isBefore(LocalDateTime.now())) {
            throw new RegraNegocioException("Código expirado ou não solicitado. Solicite um novo código.");
        }
        if (!otp.codigo().equals(codigo)) {
            throw new RegraNegocioException("Código inválido.");
        }
        otps.remove(id);
        c.setTelefoneVerificado(true);
        return ClienteDTO.Response.de(repository.save(c));
    }
}
