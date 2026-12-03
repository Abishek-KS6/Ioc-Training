CREATE DATABASE IF NOT EXISTS normalization_demo;
USE normalization_demo;

DROP TABLE IF EXISTS StudentCourse;
DROP TABLE IF EXISTS InstructorCourse;
DROP TABLE IF EXISTS Teaching;
DROP TABLE IF EXISTS Student;
DROP TABLE IF EXISTS Department;
DROP TABLE IF EXISTS StudentDepartment;
CREATE TABLE StudentDepartment (
 student_id INT PRIMARY KEY,
 student_name VARCHAR(50),
 department_id INT,
 department_name VARCHAR(50),
 department_office VARCHAR(50)
);
INSERT INTO StudentDepartment VALUES
(1,'Arun',101,'CSE','Block A'),
(2,'Bala',101,'CSE','Block A'),
(3,'Charan',102,'ECE','Block B');
CREATE TABLE Teaching (
 student_id INT,
 course_id INT,
 instructor_id INT,
 PRIMARY KEY (student_id, course_id)
);
INSERT INTO Teaching VALUES
(1,10,501),(2,10,501),(1,20,502),(3,20,502);
