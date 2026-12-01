-- Crear la tabla de salas
CREATE TABLE rooms (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- Crear la tabla de usuarios
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(6) NOT NULL,
    email VARCHAR(150) NOT NULL,
    dni VARCHAR(15) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'SUPERADMIN')),
    room_id BIGINT NOT NULL REFERENCES rooms(id),
    CONSTRAINT uq_users_email UNIQUE (email)
);

CREATE INDEX ix_users_room_id ON users(room_id);
INSERT INTO rooms (name) VALUES ('Sala 1'), ('Sala 2');
