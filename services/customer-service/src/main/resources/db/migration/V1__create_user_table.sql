CREATE TABLE users
(
    id         VARCHAR(255) PRIMARY KEY,
    first_name VARCHAR(255)        NOT NULL,
    last_name  VARCHAR(255)        NOT NULL,
    email      VARCHAR(255) UNIQUE NOT NULL,
    role       VARCHAR(50)         NOT NULL,
    enabled    BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP           NOT NULL,
    updated_at TIMESTAMP
);

CREATE TABLE profile
(
    id            SERIAL PRIMARY KEY,
    user_id       VARCHAR(255) UNIQUE NOT NULL REFERENCES users (id),
    phone_number  VARCHAR(20) UNIQUE,
    date_of_birth VARCHAR(10),
    avatar_url   VARCHAR(255),
    created_at    TIMESTAMP           NOT NULL,
    updated_at    TIMESTAMP
);

CREATE TABLE address
(
    id         SERIAL PRIMARY KEY,
    user_id    VARCHAR(255) UNIQUE NOT NULL REFERENCES users (id),
    province   VARCHAR(50),
    district   VARCHAR(50),
    commune    VARCHAR(50),
    created_at TIMESTAMP           NOT NULL,
    updated_at TIMESTAMP
);
