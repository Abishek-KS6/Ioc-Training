USE normalization_demo;
DROP TABLE IF EXISTS Student;
DROP TABLE IF EXISTS Department;

CREATE TABLE Department (
 department_id INT PRIMARY KEY,
 department_name VARCHAR(50) NOT NULL,
 department_office VARCHAR(50)
);
CREATE TABLE Student (
 student_id INT PRIMARY KEY,
 student_name VARCHAR(50) NOT NULL,
 department_id INT,
 FOREIGN KEY (department_id) REFERENCES Department(department_id)
);

INSERT INTO Department VALUES
(101,'CSE','Block A'),(102,'ECE','Block B');
INSERT INTO Student VALUES
(1,'Arun',101),(2,'Bala',101),(3,'Charan',102);

SELECT s.student_id, s.student_name, d.department_name, d.department_office
FROM Student s
JOIN Department d ON s.department_id = d.department_id;
