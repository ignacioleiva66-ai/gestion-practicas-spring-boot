package com.coelgio.gestion.practicas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coelgio.gestion.practicas.model.Empresa;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {
}
