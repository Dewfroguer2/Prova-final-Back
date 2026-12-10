package org.example.Service;

import org.example.entity.Artigos;
import org.example.controller.NovoArtigo;
import org.example.repository.RepositoryAritigos;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ServiceArtigos {
    private final RepositoryAritigos repositoryAritigos;

    public ServiceArtigos(RepositoryAritigos repository) { repositoryAritigos = repository;}

    public List<Artigos> listar(){
        return repositoryAritigos.findAll();
    }

    public void deletar(Long id) {
        Artigos artigo = repositoryAritigos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Artigo não encontrado"));
        repositoryAritigos.delete(artigo);
    }

    public Artigos criar(NovoArtigo dados, String emailCriador){
        Artigos newArtigo = new Artigos();
        newArtigo.setDescricao(dados.descricao());
        newArtigo.setEmail(emailCriador);
        newArtigo.setPrioridade(dados.prioridade());
        newArtigo.setTitulos(dados.titulos());
        return repositoryAritigos.save(newArtigo);
    }
}
