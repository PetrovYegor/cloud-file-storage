CREATE TABLE Users (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       username varchar(30) NOT NULL,
                       password varchar(60) NOT NULL

);

CREATE UNIQUE INDEX IF NOT EXISTS idx_unique_login ON users (lower(username));

INSERT INTO Users (username, password) VALUES ('test1','test');
INSERT INTO Users (username, password) VALUES ('test2','test');