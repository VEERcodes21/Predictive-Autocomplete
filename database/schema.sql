CREATE DATABASE IF NOT EXISTS autocomplete_db;

USE autocomplete_db;

CREATE TABLE IF NOT EXISTS dictionary (
    id INT NOT NULL AUTO_INCREMENT,
    word VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY word (word)
);

CREATE TABLE IF NOT EXISTS search_frequency (
    id INT NOT NULL AUTO_INCREMENT,
    search_term VARCHAR(255) NOT NULL,
    frequency INT DEFAULT 0,
    last_searched TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY search_term (search_term)
);

CREATE TABLE IF NOT EXISTS search_history (
    id INT NOT NULL AUTO_INCREMENT,
    search_term VARCHAR(255) NOT NULL,
    searched_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);