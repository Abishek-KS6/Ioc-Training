USE normalization_demo;
DROP TABLE IF EXISTS StudentCourse;
DROP TABLE IF EXISTS InstructorCourse;

CREATE TABLE InstructorCourse (
 instructor_id INT PRIMARY KEY,
 course_id INT NOT NULL
);
CREATE TABLE StudentCourse (
 student_id INT,
 instructor_id INT,
 PRIMARY KEY (student_id, instructor_id),
 FOREIGN KEY (instructor_id) REFERENCES InstructorCourse(instructor_id)
);

INSERT INTO InstructorCourse VALUES (501,10),(502,20);
INSERT INTO StudentCourse VALUES
(1,501),(2,501),(1,502),(3,502);
SELECT sc.student_id, ic.course_id, sc.instructor_id
FROM StudentCourse sc
JOIN InstructorCourse ic ON sc.instructor_id = ic.instructor_id;
