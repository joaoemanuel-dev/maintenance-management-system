package com.joao.empresa.controller;

import com.joao.empresa.dto.manutencao.FinalizarManutencaoRequest;
import com.joao.empresa.dto.manutencao.ManutencaoRequest;
import com.joao.empresa.dto.manutencao.ManutencaoResponse;
import com.joao.empresa.model.Manutencao;
import com.joao.empresa.service.ManutencaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/manutencoes")
@RequiredArgsConstructor
@Tag(
        name = "Manutenções",
        description = "Gerenciamento de manutenções"
)
public class ManutencaoController {

    private final ManutencaoService manutencaoService;

    @Operation(summary = "Lista todas as manutenções")
    @GetMapping
    public ResponseEntity<List<ManutencaoResponse>> listar() {

        List<ManutencaoResponse> manutencoes =
                manutencaoService.listar()
                        .stream()
                        .map(ManutencaoResponse::from)
                        .toList();

        // vou devolver uma resposta http 200 ok e colocar a lista de manutencoes dentro do corpo da resposta.
        return ResponseEntity.ok(manutencoes);
    }

    @Operation(summary = "Busca uma manutenção pelo ID")
    @GetMapping("/{id}")
    public ResponseEntity<ManutencaoResponse> buscarPorId(@PathVariable Integer id, Authentication authentication) {

        Manutencao manutencao = manutencaoService.buscarPorIdAutorizado(id, authentication);

        return ResponseEntity.ok(ManutencaoResponse.from(manutencao));
    }

    @Operation(summary = "Lista as manutenções em andamento")
    @GetMapping("/ativas")
    public ResponseEntity<List<ManutencaoResponse>> listarAtivas() {

        List<ManutencaoResponse> manutencoes =
                manutencaoService.listarAtivas()
                        .stream()
                        .map(ManutencaoResponse::from)
                        .toList();

        return ResponseEntity.ok(manutencoes);
    }

    @Operation(summary = "Lista as manutenções concluídas")
    @GetMapping("/concluidas")
    public ResponseEntity<List<ManutencaoResponse>> listarConcluidas() {

        List<ManutencaoResponse> manutencoes =
                manutencaoService.listarConcluidas()
                        .stream()
                        .map(ManutencaoResponse::from)
                        .toList();

        return ResponseEntity.ok(manutencoes);
    }

    @Operation(summary = "Lista as manutenções canceladas")
    @GetMapping("/canceladas")
    public ResponseEntity<List<ManutencaoResponse>> listarCanceladas() {

        List<ManutencaoResponse> manutencoes =
                manutencaoService.listarCanceladas()
                        .stream()
                        .map(ManutencaoResponse::from)
                        .toList();

        return ResponseEntity.ok(manutencoes);
    }

    @Operation(summary = "Lista as manutenções de um equipamento")
    @GetMapping("/equipamento/{equipamentoId}")
    public ResponseEntity<List<ManutencaoResponse>> listarPorEquipamento(
            @PathVariable Integer equipamentoId
    ) {

        List<ManutencaoResponse> manutencoes =
                manutencaoService
                        .listarPorEquipamento(equipamentoId)
                        .stream()
                        .map(ManutencaoResponse::from)
                        .toList();

        return ResponseEntity.ok(manutencoes);
    }

    @Operation(summary = "Lista as manutenções atribuídas a um técnico")
    @GetMapping("/tecnico/{tecnicoId}")
    public ResponseEntity<List<ManutencaoResponse>> listarPorTecnico(
            @PathVariable Integer tecnicoId
    ) {

        List<ManutencaoResponse> manutencoes =
                manutencaoService
                        .listarPorTecnico(tecnicoId)
                        .stream()
                        .map(ManutencaoResponse::from)
                        .toList();

        return ResponseEntity.ok(manutencoes);
    }

    @Operation(summary = "Cadastra uma nova manutenção")
    @PostMapping
    public ResponseEntity<ManutencaoResponse> cadastrar(
            @Valid @RequestBody ManutencaoRequest request
    ){

        Manutencao manutencao =
                manutencaoService.cadastrar(
                        request.tipoManutencao(),
                        request.descricao(),
                        request.dataInicio(),
                        request.equipamentoId(),
                        request.tecnicoId()
                );

        URI location = URI.create("/api/manutencoes/" + manutencao.getId());

        // Retorna um HTTP 201 Created, informa onde esse novo recurso está no header, e manda no body o
        // JSON da manutenção criada.

        return ResponseEntity
                .created(location)
                .body(ManutencaoResponse.from(manutencao));

    }

    @Operation(summary = "Atualiza uma manutenção em andamento")
    @PutMapping("/{id}")
    public ResponseEntity<ManutencaoResponse> atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ManutencaoRequest request
    ) {

        Manutencao manutencao =
                manutencaoService.atualizar(
                        id,
                        request.tipoManutencao(),
                        request.descricao(),
                        request.dataInicio(),
                        request.equipamentoId(),
                        request.tecnicoId()
                );

        return ResponseEntity.ok(ManutencaoResponse.from(manutencao));

    }

    // Patch -> não estamos substituindo a manutenção inteira, só status, custo e data
    @Operation(summary = "Finaliza uma manutenção")
    @PatchMapping("/{id}/finalizar")
    public ResponseEntity<ManutencaoResponse> finalizar(
            @PathVariable Integer id,
            @Valid @RequestBody FinalizarManutencaoRequest request,
            Authentication authentication
    ) {

        Manutencao manutencao =
                manutencaoService.finalizarAutorizado(
                        id,
                        request.custo(),
                        authentication
                );

        return ResponseEntity.ok(ManutencaoResponse.from(manutencao));
    }

    @Operation(summary = "Cancela uma manutenção")
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<ManutencaoResponse> cancelar(
            @PathVariable Integer id
    ) {

        Manutencao manutencao =
                manutencaoService.cancelar(id);

        return ResponseEntity.ok(
                ManutencaoResponse.from(manutencao)
        );
    }

    @Operation(summary = "Exclui uma manutenção encerrada")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {

        manutencaoService.excluir(id);

        // delete = deu tudo certo mas não tenho nada pra mandar no body
        return ResponseEntity.noContent().build();

    }

    @Operation(summary = "Lista as próprias manutenções") // do técnico
    @GetMapping("/minhas")
    public ResponseEntity<List<ManutencaoResponse>> listarMinhas(
            Authentication authentication
    ) {

        List<ManutencaoResponse> manutencoes =
                manutencaoService.listarMinhas(authentication)
                        .stream()
                        .map(ManutencaoResponse::from)
                        .toList();

        return ResponseEntity.ok(manutencoes);
    }

}
