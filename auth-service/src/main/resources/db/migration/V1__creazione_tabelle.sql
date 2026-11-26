CREATE TABLE user_table (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(25),
    surname VARCHAR(25),
    date_born VARCHAR(25)
);

CREATE TABLE user_credential (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_name VARCHAR(25),
    password VARCHAR(25),
    user_id BIGINT,
    FOREIGN KEY (user_id) REFERENCES user_table(id)
);