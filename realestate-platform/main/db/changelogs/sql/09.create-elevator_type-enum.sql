CREATE TYPE elevator_type AS ENUM (
    'NONE',            -- нет лифта
    'PASSENGER',       -- только пассажирский
    'CARGO',           -- только грузовой
    'BOTH'             -- есть оба
);