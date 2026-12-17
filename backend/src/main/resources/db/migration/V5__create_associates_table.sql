CREATE TABLE associates (
                            id UUID PRIMARY KEY,
                            cpf VARCHAR(11) NOT NULL,
                            created_at TIMESTAMP WITH TIME ZONE NOT NULL,

                            CONSTRAINT uq_associates_cpf UNIQUE (cpf),
                            CONSTRAINT chk_associates_cpf_length
                                CHECK (LENGTH(cpf) = 11)
);