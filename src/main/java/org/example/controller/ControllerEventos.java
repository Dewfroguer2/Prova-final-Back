package org.example.controller;

import jakarta.validation.Valid;
import org.example.Service.ServiceEventos;
import org.example.entity.Eventos;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/Eventos")
public class ControllerEventos {
    private final ServiceEventos service;
    private final String emailClaim;

    public ControllerEventos(ServiceEventos service, @Value("${auth0.audience}") String audience){
        this.service = service;
        this.emailClaim = audience + "/email";
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Eventos criar(@Valid @RequestBody Eventos evento, @AuthenticationPrincipal Jwt jwt){
        String criador = jwt.getClaimAsString(emailClaim);
        if (criador == null || criador.isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Token sem e-mail do criador");
        }
        return service.criar(evento, criador);
    }

    @GetMapping
    public List<Eventos> listar (){ return service.listar();}

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id){ service.deletar(id);}
}
