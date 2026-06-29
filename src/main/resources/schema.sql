CREATE TABLE IF NOT EXISTS app_user(
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username           VARCHAR(50)  NOT NULL UNIQUE,
    email              VARCHAR(120) NOT NULL UNIQUE,
    password_hash      VARCHAR(100) NOT NULL,
    role               VARCHAR(30)  NOT NULL,
    gender             VARCHAR(30),
    birth_date         DATE,
    favorite_type_code VARCHAR(30),
    victory_streak     INTEGER      NOT NULL DEFAULT 0,
    last_daily_victory_date DATE,
    profile_image_path VARCHAR(255) NOT NULL DEFAULT '/img/General/imagen-perfil.png',
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE app_user ADD COLUMN IF NOT EXISTS birth_date DATE;
ALTER TABLE app_user ADD COLUMN IF NOT EXISTS favorite_type_code VARCHAR(30);
ALTER TABLE app_user ADD COLUMN IF NOT EXISTS last_daily_victory_date DATE;
ALTER TABLE app_user ADD COLUMN IF NOT EXISTS created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE app_user DROP COLUMN IF EXISTS country;

CREATE TABLE IF NOT EXISTS trainer_team_slot(
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id        BIGINT  NOT NULL,
    slot_number    INTEGER NOT NULL,
    pokemon_number INTEGER NOT NULL,

    CONSTRAINT fk_trainer_team_slot_user
        FOREIGN KEY (user_id)
            REFERENCES app_user (id)
            ON DELETE CASCADE,

    CONSTRAINT chk_trainer_team_slot_number
        CHECK (slot_number BETWEEN 1 AND 6),

    CONSTRAINT uq_trainer_team_slot
        UNIQUE (user_id, slot_number)
);

DROP TABLE IF EXISTS pokemon_move;
DROP TABLE IF EXISTS move;
DROP TABLE IF EXISTS tcg_card;
DROP TABLE IF EXISTS pokemon;
DROP TABLE IF EXISTS evolution_family;
DROP TABLE IF EXISTS type_effectiveness;
DROP TABLE IF EXISTS pokemon_type;

CREATE TABLE IF NOT EXISTS pokemon_type(
    code         VARCHAR(30) PRIMARY KEY,
    display_name VARCHAR(50)  NOT NULL,
    icon_path    VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS type_effectiveness(
    id                  BIGINT PRIMARY KEY,
    attacking_type_code VARCHAR(30) NOT NULL,
    defending_type_code VARCHAR(30) NOT NULL,
    multiplier          DECIMAL(3,2) NOT NULL,

    CONSTRAINT fk_type_effectiveness_attacking_type
        FOREIGN KEY (attacking_type_code)
            REFERENCES pokemon_type (code),

    CONSTRAINT fk_type_effectiveness_defending_type
        FOREIGN KEY (defending_type_code)
            REFERENCES pokemon_type (code),

    CONSTRAINT uq_type_effectiveness
        UNIQUE (attacking_type_code, defending_type_code)
);

CREATE TABLE IF NOT EXISTS evolution_family(
    id          BIGINT PRIMARY KEY,
    code        VARCHAR(100) NOT NULL UNIQUE,
    name        VARCHAR(100) NOT NULL,
    is_branched BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS pokemon(
    pokedex_number      INTEGER PRIMARY KEY,
    name                VARCHAR(100) NOT NULL,
    slug                VARCHAR(100) NOT NULL UNIQUE,
    image_path          VARCHAR(255) NOT NULL,
    primary_type_code   VARCHAR(30)  NOT NULL,
    secondary_type_code VARCHAR(30),

    generation          INTEGER      NOT NULL,
    description         TEXT,
    height_m            DECIMAL(5,2),
    weight_kg           DECIMAL(6,2),
    category            VARCHAR(100),
    abilities           VARCHAR(255),
    hidden_ability      VARCHAR(100),
    gender              VARCHAR(30)  NOT NULL,

    hp                  INTEGER,
    attack              INTEGER,
    defense             INTEGER,
    special_attack      INTEGER,
    special_defense     INTEGER,
    speed               INTEGER,

    evolution_family_id BIGINT,
    evolution_stage     INTEGER,

    CONSTRAINT fk_pokemon_primary_type
        FOREIGN KEY (primary_type_code)
            REFERENCES pokemon_type (code),

    CONSTRAINT fk_pokemon_secondary_type
        FOREIGN KEY (secondary_type_code)
            REFERENCES pokemon_type (code),

    CONSTRAINT fk_pokemon_evolution_family
        FOREIGN KEY (evolution_family_id)
            REFERENCES evolution_family (id)
);

CREATE TABLE IF NOT EXISTS tcg_card(
    id            VARCHAR(50) PRIMARY KEY,
    name          VARCHAR(120) NOT NULL,
    slug          VARCHAR(140) NOT NULL UNIQUE,
    image_path    VARCHAR(255) NOT NULL,
    set_id        VARCHAR(50)  NOT NULL,
    set_name      VARCHAR(120) NOT NULL,
    card_number   VARCHAR(20)  NOT NULL,
    rarity        VARCHAR(80),
    artist        VARCHAR(120),
    display_order INTEGER      NOT NULL,
    pokemon_number INTEGER,

    CONSTRAINT fk_tcg_card_pokemon
        FOREIGN KEY (pokemon_number)
            REFERENCES pokemon (pokedex_number)
);

CREATE TABLE IF NOT EXISTS move(
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    type        VARCHAR(30)  NOT NULL,
    category    VARCHAR(30)  NOT NULL,
    power       INTEGER,
    accuracy    INTEGER,
    pp          INTEGER      NOT NULL,
    description TEXT         NOT NULL,

    CONSTRAINT fk_move_type
        FOREIGN KEY (type)
            REFERENCES pokemon_type (code)
);


CREATE TABLE IF NOT EXISTS pokemon_move(
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    pokemon_number      INTEGER     NOT NULL,
    move_id             BIGINT      NOT NULL,
    generation          INTEGER     NOT NULL,
    learn_method        VARCHAR(30) NOT NULL,
    level_learned_at    INTEGER,

    CONSTRAINT fk_pokemon_move_pokemon
        FOREIGN KEY (pokemon_number)
            REFERENCES pokemon (pokedex_number),

    CONSTRAINT fk_pokemon_move_move
        FOREIGN KEY (move_id)
            REFERENCES move (id),

    CONSTRAINT uq_pokemon_move
        UNIQUE (pokemon_number, move_id, generation, learn_method, level_learned_at)
);
