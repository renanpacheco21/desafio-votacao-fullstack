CREATE TABLE votes (
                       id UUID PRIMARY KEY,
                       agenda_id UUID NOT NULL,
                       session_id UUID NOT NULL,
                       associate_id UUID NOT NULL,
                       choice VARCHAR(3) NOT NULL,
                       created_at TIMESTAMP WITH TIME ZONE NOT NULL,

                       CONSTRAINT fk_votes_agenda
                           FOREIGN KEY (agenda_id)
                               REFERENCES voting_agendas(id)
                               ON DELETE RESTRICT,

                       CONSTRAINT fk_votes_session_agenda
                           FOREIGN KEY (session_id, agenda_id)
                               REFERENCES voting_sessions(id, agenda_id)
                               ON DELETE RESTRICT,

                       CONSTRAINT uq_votes_agenda_associate
                           UNIQUE (agenda_id, associate_id),

                       CONSTRAINT chk_votes_choice
                           CHECK (choice IN ('YES', 'NO'))
);
