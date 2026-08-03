CREATE TABLE author (
                        id   BIGSERIAL PRIMARY KEY,
                        name VARCHAR(150) NOT NULL
);

CREATE TABLE book (
                      id             BIGSERIAL PRIMARY KEY,
                      title          VARCHAR(200) NOT NULL,
                      author_id      BIGINT NOT NULL REFERENCES author(id),
                      isbn           VARCHAR(20) UNIQUE,
                      price          DOUBLE PRECISION NOT NULL,
                      stock          INT NOT NULL CHECK (stock >= 0),
                      cover_url      VARCHAR(500),
                      published_date DATE,
                      version        BIGINT NOT NULL DEFAULT 0,
                      created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_book_title ON book (title);
CREATE INDEX idx_book_author_id ON book (author_id);