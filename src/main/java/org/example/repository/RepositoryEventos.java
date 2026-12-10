package org.example.repository;

import org.example.entity.Eventos;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryEventos extends JpaRepository<Eventos, Long> {
}
