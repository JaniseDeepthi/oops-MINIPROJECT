CREATE DATABASE IF NOT EXISTS recruitment_db;
USE recruitment_db;

CREATE TABLE IF NOT EXISTS candidates (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100),
  email VARCHAR(100),
  position VARCHAR(100),
  status VARCHAR(100)
);

INSERT INTO candidates (name,email,position,status)
VALUES ('Amit Sharma','amit@gmail.com','Software Engineer','Interview Scheduled'),
       ('Priya Rao','priya@gmail.com','Data Analyst','Pending');
