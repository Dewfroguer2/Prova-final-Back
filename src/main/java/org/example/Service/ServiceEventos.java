package org.example.Service;

import org.example.entity.Eventos;
import org.example.repository.RepositoryEventos;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ServiceEventos {
    private final RepositoryEventos repositoryEventos;

    public ServiceEventos(RepositoryEventos repository) { repositoryEventos = repository;}

    public List<Eventos> listar(){
        return repositoryEventos.findAll();
    }

    public void deletar(Long id) {
        Eventos evento = repositoryEventos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Artigo não encontrado"));
        repositoryEventos.delete(evento);
    }

    public Eventos criar(Eventos dados, String emailCriador){
        Eventos newEveto = new Eventos();
        newEveto.setDescricao(dados.getDescricao());
        newEveto.setEmail(emailCriador);
        newEveto.setTitulos(dados.getTitulos());
        newEveto.setData(dados.getData());
        newEveto.setLocal(dados.getLocal());
        return repositoryEventos.save(newEveto);
    }
}
