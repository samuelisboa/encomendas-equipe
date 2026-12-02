package br.edu.uniesp.encomendas.internal.cliente.service;

import br.edu.uniesp.encomendas.internal.cliente.dto.ClienteResponse;
import br.edu.uniesp.encomendas.internal.cliente.dto.CriarClienteRequest;
import br.edu.uniesp.encomendas.internal.cliente.entity.ClienteEntity;
import br.edu.uniesp.encomendas.internal.cliente.mapper.ClienteMapper;
import br.edu.uniesp.encomendas.internal.cliente.repository.ClienteRepository;
import br.edu.uniesp.encomendas.shared.exception.RecursoNaoEncontradoException;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    @Transactional
    public ClienteResponse criar(CriarClienteRequest request) {
        if (clienteRepository.existsByTelefone(request.telefone())) {
            throw new RegraNegocioException("Já existe um cliente com este telefone.");
        }
        return ClienteMapper.paraResposta(clienteRepository.save(ClienteMapper.paraEntidade(request)));
    }

    @Transactional(readOnly = true)
    public Page<ClienteResponse> listar(Pageable pageable) {
        return clienteRepository.findAll(pageable).map(ClienteMapper::paraResposta);
    }

    @Transactional(readOnly = true)
    public ClienteEntity buscarEntidadePorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }
}
