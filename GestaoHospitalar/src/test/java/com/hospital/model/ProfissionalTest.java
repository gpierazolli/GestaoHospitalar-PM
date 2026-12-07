package com.hospital.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Tipos de profissionais (polimorfismo de atende/habilitadoPara)")
class ProfissionalTest {

    @Test
    @DisplayName("médico clínico atende apenas Clínica Geral")
    void clinicoAtendeClinicaGeral () {
        MedicoClinico clinico = new MedicoClinico();

        assertTrue(clinico.atende("Clínica Geral"));
        assertTrue(clinico.atende("clinica geral"));
        assertFalse(clinico.atende("Cardiologia"));
    }

    @Test
    @DisplayName("especialista atende apenas a própria especialidade")
    void especialistaAtendeSuaEspecialidade () {
        MedicoEspecialista especialista = new MedicoEspecialista();
        especialista.setEspecialidade("Cardiologia");

        assertTrue(especialista.atende("cardiologia"));
        assertFalse(especialista.atende("Ortopedia"));
        assertFalse(new MedicoEspecialista().atende("Ortopedia"));
    }

    @Test
    @DisplayName("cirurgião guarda várias áreas e continua aceitando o campo antigo areaCirurgica")
    void cirurgiaoComVariasAreas () {
        Cirurgiao cirurgiao = new Cirurgiao();
        cirurgiao.setAreasCirurgicas(List.of("Cardiovascular", "Torácica", "cardiovascular", " "));
        cirurgiao.setAreaCirurgica("Plástica");

        assertEquals(List.of("Cardiovascular", "Torácica", "Plástica"), cirurgiao.getAreasCirurgicas());
        assertEquals("Cardiovascular", cirurgiao.getAreaCirurgica());
        assertTrue(cirurgiao.habilitadoPara("TORACICA"));
        assertTrue(cirurgiao.atende("Plástica"));
        assertFalse(cirurgiao.habilitadoPara("Ortopédica"));
        assertFalse(cirurgiao.habilitadoPara(null));
    }

    @Test
    @DisplayName("cirurgião sem áreas não está habilitado em nada")
    void cirurgiaoSemAreas () {
        Cirurgiao cirurgiao = new Cirurgiao();

        assertNull(cirurgiao.getAreaCirurgica());
        assertFalse(cirurgiao.habilitadoPara("Cardiovascular"));
    }

    @Test
    @DisplayName("registrarProcedimento vincula o procedimento ao cirurgião")
    void registrarProcedimento () {
        Cirurgiao cirurgiao = new Cirurgiao();
        ProcedimentoCirurgico procedimento = new ProcedimentoCirurgico();

        cirurgiao.registrarProcedimento(procedimento);

        assertEquals(cirurgiao, procedimento.getCirurgiao());
        assertEquals(1, cirurgiao.getProcedimentos().size());
    }
}
