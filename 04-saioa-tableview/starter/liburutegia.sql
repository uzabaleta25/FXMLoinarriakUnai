-- Liburutegiko datu-basea (4. saioa).
-- Exekutatu MySQL Workbench-en (edo mysql bezeroan) aplikazioa abiarazi aurretik.
-- KONTUZ: script-ak "liburua" taula ezabatu eta berriz sortzen du; aurreko datuak galtzen dira.

CREATE DATABASE IF NOT EXISTS liburutegia CHARACTER SET utf8mb4;
USE liburutegia;

DROP TABLE IF EXISTS liburua;

CREATE TABLE liburua (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    izenburua   VARCHAR(150) NOT NULL,
    egilea      VARCHAR(100) NOT NULL,
    urtea       INT          NOT NULL,
    generoa     VARCHAR(30)  NOT NULL DEFAULT 'Eleberria',  -- bilaketako ComboBox-aren balioak
    formatua    VARCHAR(20)  NOT NULL DEFAULT 'Paperean',   -- 'Paperean' edo 'Digitala' (RadioButton-ak)
    eskuragarri BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Adibide-datuak. Formatua eta eskuragarri asmatutakoak dira, probetarako.
INSERT INTO liburua (izenburua, egilea, urtea, generoa, formatua, eskuragarri) VALUES
    ('Garoa',                           'Txomin Agirre',         1912, 'Eleberria', 'Paperean', TRUE),
    ('Bide barrijak',                   'Lauaxeta',              1931, 'Poesia',    'Paperean', FALSE),
    ('Leturiaren egunkari ezkutua',     'Txillardegi',           1957, 'Eleberria', 'Paperean', TRUE),
    ('Harri eta herri',                 'Gabriel Aresti',        1964, 'Poesia',    'Digitala', TRUE),
    ('100 metro',                       'Ramon Saizarbitoria',   1976, 'Eleberria', 'Paperean', TRUE),
    ('Ni ez naiz hemengoa',             'Joseba Sarrionandia',   1985, 'Saiakera',  'Paperean', FALSE),
    ('Maus',                            'Art Spiegelman',        1991, 'Komikia',   'Paperean', TRUE),
    ('Obabakoak',                       'Bernardo Atxaga',       1988, 'Eleberria', 'Digitala', TRUE),
    ('Espainolak eta euskaldunak',      'Joxe Azurmendi',        1992, 'Saiakera',  'Paperean', TRUE),
    ('Gizona bere bakardadean',         'Bernardo Atxaga',       1993, 'Eleberria', 'Paperean', FALSE),
    ('Persepolis',                      'Marjane Satrapi',       2000, 'Komikia',   'Digitala', TRUE),
    ('Bitartean heldu eskutik',         'Kirmen Uribe',          2001, 'Poesia',    'Paperean', TRUE),
    ('Bilbao-New York-Bilbao',          'Kirmen Uribe',          2008, 'Eleberria', 'Digitala', TRUE),
    ('Twist',                           'Harkaitz Cano',         2011, 'Eleberria', 'Paperean', TRUE),
    ('Martutene',                       'Ramon Saizarbitoria',   2012, 'Eleberria', 'Paperean', FALSE);
