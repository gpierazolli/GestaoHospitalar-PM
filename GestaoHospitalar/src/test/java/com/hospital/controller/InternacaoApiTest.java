package com.hospital.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.hospital.enums.TipoQuarto;
import com.hospital.exception.QuartoSemVagasException;
import com.hospital.model.Internacao;
import com.hospital.model.Paciente;
import com.hospital.model.Profissional;
import com.hospital.model.Quarto;
import com.hospital.service.InternacaoService;
import com.hospital.service.PacienteService;
import com.hospital.service.ProfissionalService;
import com.hospital.service.QuartoService;
import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:internacoes_api;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@WithMockUser
class InternacaoApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired InternacaoService internacoes;
    @Autowired PacienteService pacientes;
    @Autowired ProfissionalService profissionais;
    @Autowired QuartoService quartos;

    @Test
    void registraAltaLiberaVagaEMantemHistoricoPelaApi () throws Exception {
        Long paciente = cadastrar("/pacientes", """
                {"nome":"Paciente de teste"}
                """);
        Long profissional = cadastrar("/profissionais", """
                {"tipo":"clinico","nome":"Médico de teste","registroProfissional":"200","uf":"MG"}
                """);
        Long quarto = cadastrar("/quartos", """
                {"numero":"201","tipo":"ENFERMARIA","capacidade":1}
                """);
        Long internacao = cadastrar("/internacoes", dadosInternacao(paciente, profissional, quarto, "A"));
        Long outroPaciente = cadastrar("/pacientes", """
                {"nome":"Outro paciente de teste"}
                """);

        mvc.perform(get("/quartos/{id}", quarto))
                .andExpect(status().isOk()).andExpect(jsonPath("$.vagas").value(0));
        mvc.perform(post("/internacoes").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(dadosInternacao(outroPaciente, profissional, quarto, "B")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Quarto sem vagas"));

        mvc.perform(patch("/internacoes/{id}/alta", internacao).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dataSaida":"2025-01-11"}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ENCERRADA"));

        mvc.perform(get("/internacoes/{id}", internacao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quarto.numero").value("201"))
                .andExpect(jsonPath("$.dataEntrada").value("2025-01-10"))
                .andExpect(jsonPath("$.dataSaida").value("2025-01-11"));
        mvc.perform(get("/quartos/{id}", quarto))
                .andExpect(status().isOk()).andExpect(jsonPath("$.vagas").value(1));
        mvc.perform(get("/quartos/disponiveis"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[?(@.numero == '201')].vagas").value(1));
        mvc.perform(get("/indicadores").param("inicio", "2025-01-10").param("fim", "2025-01-11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.consultasRealizadas").value(0))
                .andExpect(jsonPath("$.quartosDisponiveis").isNumber());
    }

    @Test
    void prontuarioReuneOsAtendimentosDoPacienteComObservacoesEAltas () throws Exception {
        Long paciente = cadastrar("/pacientes", """
                {"nome":"Paciente do prontuário","endereco":"Rua Um, 15","email":"paciente@example.test"}
                """);
        Long outroPaciente = cadastrar("/pacientes", """
                {"nome":"Paciente de outro prontuário"}
                """);
        Long medico = cadastrar("/profissionais", """
                {"tipo":"clinico","nome":"Médico do prontuário","registroProfissional":"314","uf":"MG"}
                """);
        Long quarto = cadastrar("/quartos", """
                {"numero":"315","andar":3,"tipo":"ENFERMARIA","capacidade":2}
                """);
        mvc.perform(get("/pacientes/{id}", paciente)).andExpect(status().isOk())
                .andExpect(jsonPath("$.endereco").value("Rua Um, 15"))
                .andExpect(jsonPath("$.email").value("paciente@example.test"));
        mvc.perform(put("/quartos/{id}", quarto).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("""
                {"numero":"315","andar":0,"tipo":"ENFERMARIA","capacidade":2}
                """)).andExpect(status().isOk()).andExpect(jsonPath("$.andar").value(0));

        Long consulta = cadastrar("/consultas", dadosConsulta(paciente, medico, "09:00", "CONCLUIDA"));
        cadastrar("/consultas", dadosConsulta(paciente, medico, "10:00", "AGENDADA"));
        cadastrar("/consultas", dadosConsulta(outroPaciente, medico, "11:00", "CONCLUIDA"));
        mvc.perform(delete("/consultas/{id}", consulta).with(csrf())).andExpect(status().isConflict());

        ObjectNode dados = (ObjectNode) json.readTree(dadosInternacao(paciente, medico, quarto, "A"));
        dados.put("dataPrevistaAlta", "2025-01-13");
        dados.put("status", "ALTA_PREVISTA");
        dados.put("observacoes", "Acompanhamento na enfermaria.");
        Long internacao = cadastrar("/internacoes", dados.toString());
        cadastrar("/internacoes", dadosInternacao(outroPaciente, medico, quarto, "B"));
        mvc.perform(patch("/internacoes/{id}/alta", internacao).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("""
                {"dataSaida":"2025-01-12"}
                """)).andExpect(status().isOk());

        mvc.perform(get("/pacientes/{id}/historico", paciente)).andExpect(status().isOk())
                .andExpect(jsonPath("$.consultas.length()").value(1))
                .andExpect(jsonPath("$.consultas[0].id").value(consulta.intValue()))
                .andExpect(jsonPath("$.consultas[0].motivo").value("Retorno"))
                .andExpect(jsonPath("$.consultas[0].observacoes").value("Conferir exames."))
                .andExpect(jsonPath("$.internacoes.length()").value(1))
                .andExpect(jsonPath("$.internacoes[0].andar").value(0))
                .andExpect(jsonPath("$.internacoes[0].dataPrevistaAlta").value("2025-01-13"))
                .andExpect(jsonPath("$.internacoes[0].dataSaida").value("2025-01-12"))
                .andExpect(jsonPath("$.internacoes[0].status").value("ENCERRADA"))
                .andExpect(jsonPath("$.internacoes[0].observacoes").value("Acompanhamento na enfermaria."));
        mvc.perform(get("/pacientes/{id}/historico", Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    void exigeMedicoResponsavelEValidaDataPrevistaDeAlta () throws Exception {
        Long paciente = cadastrar("/pacientes", """
                {"nome":"Paciente para validação"}
                """);
        Long medico = cadastrar("/profissionais", """
                {"tipo":"clinico","nome":"Médico para validação","registroProfissional":"415","uf":"MG"}
                """);
        Long quarto = cadastrar("/quartos", """
                {"numero":"415","andar":4,"tipo":"ENFERMARIA","capacidade":1}
                """);
        ObjectNode dados = (ObjectNode) json.readTree(dadosInternacao(paciente, medico, quarto, "A"));
        var responsavel = dados.remove("medicoResponsavel");
        mvc.perform(post("/internacoes").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(dados.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Informe o médico responsável pela internação."));

        dados.set("medicoResponsavel", responsavel);
        dados.put("status", "ALTA_PREVISTA");
        mvc.perform(post("/internacoes").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(dados.toString()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value("Informe a data prevista de alta."));

        dados.put("dataPrevistaAlta", "2025-01-09");
        mvc.perform(post("/internacoes").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(dados.toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("A data prevista de alta não pode ser anterior à entrada."));
    }

    @Test
    void admiteApenasUmPacienteQuandoDuasRequisicoesDisputamAUltimaVaga () throws Exception {
        Quarto quarto = new Quarto();
        quarto.setNumero("C1");
        quarto.setTipo(TipoQuarto.ENFERMARIA);
        quarto.setCapacidade(1);
        Quarto salvo = quartos.cadastrar(quarto);
        Paciente primeiro = pacientes.cadastrar(new Paciente(null, "Primeiro paciente", null, null, null));
        Paciente segundo = pacientes.cadastrar(new Paciente(null, "Segundo paciente", null, null, null));
        Long profissionalId = cadastrar("/profissionais", """
                {"tipo":"clinico","nome":"Médico das internações concorrentes","registroProfissional":"501","uf":"MG"}
                """);
        Profissional medico = profissionais.buscar(profissionalId);

        CountDownLatch inicio = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(2);
        try {
            var a = executor.submit(() -> tentarInternar(inicio, salvo, primeiro, medico, "A"));
            var b = executor.submit(() -> tentarInternar(inicio, salvo, segundo, medico, "B"));
            inicio.countDown();

            assertEquals(1, a.get(10, TimeUnit.SECONDS) + b.get(10, TimeUnit.SECONDS));
            assertEquals(0, quartos.ocupacao(salvo.getId()).vagas());
        } finally {
            executor.shutdownNow();
        }
    }

    private int tentarInternar (CountDownLatch inicio, Quarto quarto, Paciente paciente, Profissional medico, String leito)
            throws InterruptedException {
        inicio.await();
        Internacao item = new Internacao();
        item.setQuarto(quarto);
        item.setPaciente(paciente);
        item.setMedicoResponsavel(medico);
        item.setLeito(leito);
        item.setDataEntrada(LocalDate.of(2025, 1, 10));
        try {
            internacoes.cadastrar(item);
            return 1;
        } catch (QuartoSemVagasException e) {
            return 0;
        }
    }

    private Long cadastrar (String rota, String dados) throws Exception {
        String resposta = mvc.perform(post(rota).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(dados))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(resposta).get("id").longValue();
    }

    private String dadosInternacao (Long paciente, Long medico, Long quarto, String leito) {
        return """
                {
                    "paciente": {"id": %d},
                    "medicoResponsavel": {"id": %d, "tipo":"clinico"},
                    "quarto": {"id": %d},
                    "leito": "%s",
                    "dataEntrada": "2025-01-10"
                }
                """.formatted(paciente, medico, quarto, leito);
    }

    private String dadosConsulta (Long paciente, Long medico, String horario, String statusConsulta) {
        return """
                {
                    "tipo":"rotina", "paciente":{"id":%d}, "profissional":{"id":%d,"tipo":"clinico"},
                    "data":"2025-01-10", "horario":"%s", "status":"%s",
                    "motivo":"Retorno", "observacoes":"Conferir exames."
                }
                """.formatted(paciente, medico, horario, statusConsulta);
    }
}
