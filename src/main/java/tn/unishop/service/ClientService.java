package tn.unishop.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.unishop.dto.ClientRequestDTO;
import tn.unishop.dto.ClientResponseDTO;
import tn.unishop.exception.BusinessException;
import tn.unishop.exception.ResourceNotFoundException;
import tn.unishop.mapper.ClientMapper;
import tn.unishop.model.Client;
import tn.unishop.repository.ClientRepository;
import tn.unishop.repository.CommandeRepository;

import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final CommandeRepository commandeRepository;
    private final ClientMapper mapper;

    public ClientService(ClientRepository clientRepository,
                         CommandeRepository commandeRepository,
                         ClientMapper mapper) {
        this.clientRepository = clientRepository;
        this.commandeRepository = commandeRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<ClientResponseDTO> findAll() {
        return clientRepository.findAll().stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientResponseDTO findById(Long id) {
        return mapper.toResponse(getClient(id));
    }

    @Transactional
    public ClientResponseDTO create(ClientRequestDTO dto) {
        Client client = mapper.toEntity(dto);
        long id = clientRepository.insert(client);
        client.setId((int) id);
        return mapper.toResponse(client);
    }

    @Transactional
    public ClientResponseDTO update(Long id, ClientRequestDTO dto) {
        Client client = getClient(id);
        mapper.copy(dto, client);
        clientRepository.update(id, client);
        return mapper.toResponse(client);
    }

    @Transactional
    public void delete(Long id) {
        Client client = getClient(id);

        if (commandeRepository.existsByClientId(id)) {
            throw new BusinessException(
                    "Impossible de supprimer ce client : des commandes lui sont rattachées");
        }

        clientRepository.deleteById(id);
    }

    private Client getClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Client introuvable avec l'id " + id));
    }
}
