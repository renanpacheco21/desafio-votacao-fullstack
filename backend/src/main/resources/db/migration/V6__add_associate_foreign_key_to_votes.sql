ALTER TABLE votes
    ADD CONSTRAINT fk_votes_associate
        FOREIGN KEY (associate_id)
            REFERENCES associates(id)
            ON DELETE RESTRICT;