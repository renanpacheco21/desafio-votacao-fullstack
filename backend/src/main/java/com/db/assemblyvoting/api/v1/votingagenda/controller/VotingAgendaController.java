package com.db.assemblyvoting.api.v1.votingagenda.controller;

import com.db.assemblyvoting.api.v1.votingagenda.dto.CreateVotingAgendaRequest;
import com.db.assemblyvoting.api.v1.votingagenda.dto.UpdateVotingAgendaRequest;
import com.db.assemblyvoting.api.v1.votingagenda.dto.VotingAgendaResponse;
import com.db.assemblyvoting.common.dto.PageResponse;
import com.db.assemblyvoting.votingagenda.application.command.CreateVotingAgendaCommand;
import com.db.assemblyvoting.votingagenda.application.command.UpdateVotingAgendaCommand;
import com.db.assemblyvoting.votingagenda.service.VotingAgendaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/agendas")
@RequiredArgsConstructor
@Validated
public class VotingAgendaController {

    private final VotingAgendaService votingAgendaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VotingAgendaResponse createAgenda(@Valid @RequestBody CreateVotingAgendaRequest request) {
        var command = new CreateVotingAgendaCommand(request.title(), request.description());

        return VotingAgendaResponse.fromResult(votingAgendaService.createAgenda(command));
    }

    @GetMapping("/{id}")
    public VotingAgendaResponse getAgendaById(@PathVariable UUID id) {
        return VotingAgendaResponse.fromResult(votingAgendaService.getAgendaById(id));
    }

    @GetMapping
    public PageResponse<VotingAgendaResponse> getAllAgendas(
            @RequestParam(defaultValue = "0") @PositiveOrZero(message = "Page number cannot be negative") int page,
            @RequestParam(defaultValue = "10") @Positive(message = "Page size must be greater than zero") int size) {

        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt"));

        return PageResponse.from(
                votingAgendaService.getAllAgendas(pageable)
                        .map(VotingAgendaResponse::fromResult)
        );
    }

    @PutMapping("/{id}")
    public VotingAgendaResponse updateAgenda(@PathVariable UUID id, @Valid @RequestBody UpdateVotingAgendaRequest request) {
        var command = new UpdateVotingAgendaCommand(request.title(), request.description());

        return VotingAgendaResponse.fromResult(votingAgendaService.updateAgenda(id, command));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAgenda(@PathVariable UUID id) {
        votingAgendaService.deleteAgenda(id);
    }
}