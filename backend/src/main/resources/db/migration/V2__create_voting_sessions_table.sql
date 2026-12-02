CREATE TABLE voting_sessions (
                                 id UUID PRIMARY KEY,
                                 agenda_id UUID NOT NULL,
                                 starts_at TIMESTAMP WITH TIME ZONE NOT NULL,
                                 ends_at TIMESTAMP WITH TIME ZONE NOT NULL,
                                 status VARCHAR(15) NOT NULL DEFAULT 'NOT_STARTED',
                                 created_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                 CONSTRAINT fk_voting_sessions_agenda
                                     FOREIGN KEY (agenda_id)
                                         REFERENCES voting_agendas(id)
                                         ON DELETE RESTRICT,

                                 CONSTRAINT chk_voting_sessions_valid_period
                                     CHECK (ends_at > starts_at),

                                 CONSTRAINT chk_voting_sessions_status
                                     CHECK (status IN ('NOT_STARTED', 'OPEN', 'CLOSED')),

                                 CONSTRAINT uq_voting_sessions_id_agenda
                                     UNIQUE (id, agenda_id)
);

CREATE UNIQUE INDEX uq_voting_sessions_one_open_per_agenda
    ON voting_sessions (agenda_id)
    WHERE status = 'OPEN';
