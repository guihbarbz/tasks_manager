CREATE TABLE tasks (
                       id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
                       title VARCHAR(255) NOT NULL,
                       description TEXT,
                       deadline TIMESTAMP NOT NULL,
                       status VARCHAR(50) NOT NULL,
                       is_pinned BOOLEAN DEFAULT FALSE,

    -- Chaves Estrangeiras relacionando com a tabela users
                       created_by_id UUID NOT NULL,
                       assigned_to_id UUID NOT NULL,

                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- Definindo as restrições (Constraints) de relacionamento
                       CONSTRAINT fk_task_creator FOREIGN KEY (created_by_id) REFERENCES users(id),
                       CONSTRAINT fk_task_assignee FOREIGN KEY (assigned_to_id) REFERENCES users(id)
);