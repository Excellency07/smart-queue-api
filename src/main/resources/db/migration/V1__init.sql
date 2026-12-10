CREATE TABLE customers
(
    id           UUID                        NOT NULL,
    name         VARCHAR(50)                 NOT NULL,
    created_at   TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    status       VARCHAR(20) NOT NULL,
    CONSTRAINT pk_customers PRIMARY KEY (id)
);

CREATE INDEX idx_customers_queue
    ON customers (status, created_at, id);

CREATE TABLE queue_lock (
    id INTEGER PRIMARY KEY
);

INSERT INTO queue_lock (id) VALUES (1);
