CREATE TABLE task_reports (
                              id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
                              task_id UUID NOT NULL UNIQUE,
                              content TEXT NOT NULL,
                              created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                              CONSTRAINT fk_report_task FOREIGN KEY (task_id) REFERENCES tasks(id)
);