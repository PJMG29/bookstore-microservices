CREATE TABLE payment (
                         id         BIGSERIAL PRIMARY KEY,
                         order_id   BIGINT NOT NULL,
                         amount     DOUBLE PRECISION NOT NULL,
                         status     VARCHAR(20) NOT NULL,
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);