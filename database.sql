CREATE TABLE APP.PROFILE (
    studentID    VARCHAR(20)  NOT NULL PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    programme    VARCHAR(100),
    email        VARCHAR(100),
    hobbies      VARCHAR(255),
    introduction VARCHAR(500)
);