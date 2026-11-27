CREATE TABLE voting_agendas (
                                id UUID PRIMARY KEY,
                                title VARCHAR(200) NOT NULL,
                                description TEXT,
                                created_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                CONSTRAINT chk_voting_agendas_title_not_empty
                                    CHECK (LENGTH(TRIM(title)) > 0)
);
