package tn.unishop.mapper;

import org.springframework.stereotype.Component;
import tn.unishop.dto.ClientRequestDTO;
import tn.unishop.dto.ClientResponseDTO;
import tn.unishop.model.Client;

@Component
public class ClientMapper {

    public Client toEntity(ClientRequestDTO dto) {
        Client client = new Client();
        copy(dto, client);
        return client;
    }

    public void copy(ClientRequestDTO dto, Client client) {
        client.setNom(dto.nom().trim());
        client.setEmail(dto.email().trim());
    }

    public ClientResponseDTO toResponse(Client client) {
        return new ClientResponseDTO(
                (long) client.getId(),
                client.getNom(),
                client.getEmail());
    }
}
