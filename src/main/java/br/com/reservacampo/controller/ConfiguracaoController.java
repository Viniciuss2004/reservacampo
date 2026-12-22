package br.com.reservacampo.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/configuracao")
public class ConfiguracaoController {

    @Value("${app.demonstracao}")
    private boolean demonstracao;

    // O front-end usa este valor para mostrar o aviso de demonstração
    @GetMapping
    public Configuracao buscar() {
        return new Configuracao(demonstracao);
    }

    public record Configuracao(boolean demonstracao) {
    }
}
