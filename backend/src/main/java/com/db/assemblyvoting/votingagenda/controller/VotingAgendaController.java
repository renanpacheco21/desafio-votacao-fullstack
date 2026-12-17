package com.db.assemblyvoting.votingagenda.controller;

import com.db.assemblyvoting.common.dto.PageResponse;
import com.db.assemblyvoting.votingagenda.dto.CreateVotingAgendaRequest;
import com.db.assemblyvoting.votingagenda.dto.UpdateVotingAgendaRequest;
import com.db.assemblyvoting.votingagenda.dto.VotingAgendaResponse;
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

        return votingAgendaService.createAgenda(request);
    }

    @GetMapping("/{id}")
    public VotingAgendaResponse getAgendaById(@PathVariable UUID id) {

        return votingAgendaService.getAgendaById(id);
    }

    @GetMapping
    public PageResponse<VotingAgendaResponse> getAllAgendas(
            @RequestParam(defaultValue = "0") @PositiveOrZero(message = "Page number cannot be negative") int page,
            @RequestParam(defaultValue = "10") @Positive(message = "Page size must be greater than zero") int size) {

        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt"));

        return votingAgendaService.getAllAgendas(pageable);
    }

    @PutMapping("/{id}")
    public VotingAgendaResponse updateAgenda(@PathVariable UUID id, @Valid @RequestBody UpdateVotingAgendaRequest request) {

        return votingAgendaService.updateAgenda(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAgenda(@PathVariable UUID id) {

        votingAgendaService.deleteAgenda(id);
    }
}