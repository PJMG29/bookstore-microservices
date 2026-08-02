CREATE TABLE order_table (
                             id          BIGSERIAL PRIMARY KEY,
                             book_id     BIGINT NOT NULL,
                             quantity    INT NOT NULL CHECK (quantity > 0),
                             total_price DOUBLE PRECISION NOT NULL,
                             status      VARCHAR(20) NOT NULL,
                             created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);