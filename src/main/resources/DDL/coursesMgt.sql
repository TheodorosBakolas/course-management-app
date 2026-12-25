CREATE DATABASE  IF NOT EXISTS `secure_course_directory_with_users`;
USE `secure_course_directory_with_users`;

DROP TABLE IF EXISTS `student_registration`;
DROP TABLE IF EXISTS `course`;
DROP TABLE IF EXISTS `authorities`;
DROP TABLE IF EXISTS `users`;

create table `users` (
    username varchar(50) not null primary key,
    password varchar(120) not null,
    enabled boolean not null
)ENGINE=InnoDB;

create table `authorities` (
    username varchar(50) not null,
    authority varchar(50) not null,
    foreign key (username) references users (username)
)ENGINE=InnoDB;


CREATE TABLE `course` (
  `courseID` int(11) NOT NULL AUTO_INCREMENT,
  `title` varchar(45) DEFAULT NULL,
  `description` varchar(300) DEFAULT NULL,
  `year` int(45) DEFAULT NULL,
  `semester` int(45) DEFAULT NULL,
  `username` varchar(50) not null,
  
  PRIMARY KEY (`courseID`)
  -- FOREIGN KEY (`username`) REFERENCES users(username) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=latin1;


CREATE TABLE `student_registration` (
  `studentID` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(45) DEFAULT NULL,
  `department` varchar(45) DEFAULT NULL,
  `year_of_studies` int(45) DEFAULT NULL,
  `current_semester` int(45) DEFAULT NULL,
  `project_grade` float DEFAULT NULL,
  `final_exam_grade` float DEFAULT NULL,
  `courseID` int(11) NOT NULL,
  
  PRIMARY KEY (`studentID`),
  FOREIGN KEY (`courseID`) REFERENCES course(`courseID`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=latin1;

--
-- Data for `users`
--

insert into users(username, password, enabled)values('teacher1','{noop}teacher1',true);
insert into users(username, password, enabled)values('teacher2','{noop}teacher2',true);
insert into users(username, password, enabled)values('admin','{noop}admin',true);

 
insert into authorities(username,authority)values('admin','ROLE_ADMIN');
insert into authorities(username,authority)values('admin','ROLE_USER');
insert into authorities(username,authority)values('teacher1','ROLE_USER');
insert into authorities(username,authority)values('teacher2','ROLE_USER');
	
INSERT INTO `course` (`title`, `description`, `year`, `semester`, `username`) VALUES
	('Linear Algebra','Elements of Set Theory, equivalence relations, transformations, mathematical induction.', 1, 1,'teacher1'),
	('Software Engineering','This course focuses on issues related to software lifecycle in general and to the individual phases that constitute the software lifecycle', 4 , 8,'admin'),
	('Microprocessors','Introduction, design issues, registers, arithmetic-logic unit (ALU), control unit, instruction fetch and execution, instruction look-ahead.', 5, 9,'teacher1'),
	('Systems Programming','The C programming language; essential C (basic data types, expressions, operators, flow control, functions)', 3, 5,'teacher1'),
	('Optimization','Introduction. Optimality Conditions. Algorithms and convergence. One dimensional optimization. Quadric models.', 3, 6,'teacher1'),
  ('Digital Design II','Design entry with CAD tools, Elementary Digital-Arithmetic Circuits, RTL Design, Design of Digital Circuits with VHDL', 2, 4,'teacher2'),
  ('Operating Systems','Introduction and history of computer systems, processes, threads, synchronization, deadlock, processor scheduling, memory management, virtual memory, device management, file systems, security.', 3, 6,'teacher2'),
  ('Discrete Mathematics II','Elements of number theory: Divisibility. Primality. Sieve of Eratosthenes. b-ary representations of numbers.', 2, 3,'teacher2');


INSERT INTO `student_registration` (`name`,`department`,`year_of_studies`,`current_semester`,`project_grade`,`final_exam_grade`,`courseID`)
VALUES
  ("Nash Henry","Computer Science Department",1,10,"9.64","7.40",3),
  ("Brady Long","Mathematics",6,10,"7.83","8.61",3),
  ("Lila Hale","Chemistry",5,12,"7.72","9.20",5),
  ("Whitney Middleton","Computer Science Department",6,9,"8.95","4.73",7),
  ("Tatum Hinton","Mathematics",4,15,"5.73","6.33",5),
  ("Britanney Hickman","Chemistry",2,8,"7.05","8.32",7),
  ("Macaulay White","Mathematics",4,6,"3.41","9.26",8),
  ("Acton Jennings","Biology",6,5,"9.90","2.90",4),
  ("Hamish Roman","Computer Science Department",5,11,"2.53","7.24",6),
  ("Maxine Gomez","Mathematics",4,9,"3.57","4.50",7),
  ("Reagan Bentley","Chemistry",3,2,"8.42","2.35",7),
  ("Josiah Cole","Biology",7,11,"8.57","9.41",6),
  ("Caesar Velazquez","Mathematics",4,10,"3.79","8.88",1),
  ("Mark Farmer","Chemistry",8,2,"4.77","2.07",5),
  ("Walter Gill","Mathematics",3,5,"6.57","5.59",2),
  ("Quamar Castillo","Chemistry",7,15,"4.63","6.15",1),
  ("Lenore Lindsey","Computer Science Department",6,16,"8.24","7.46",4),
  ("MacKensie Cobb","Biology",8,10,"3.00","3.15",1),
  ("Tasha Winters","Mathematics",6,5,"2.81","4.50",4),
  ("Dolan Frye","Chemistry",8,1,"9.18","7.58",4),
  ("Giacomo Mcgowan","Mathematics",2,16,"8.62","2.93",4),
  ("Clarke Haney","Biology",8,9,"7.60","3.64",8),
  ("Janna Foley","Chemistry",6,2,"9.22","9.54",3),
  ("Cally Savage","Biology",4,6,"9.77","2.97",6),
  ("Daniel Hall","Computer Science Department",6,8,"4.57","5.12",6),
  ("Hop Sutton","Computer Science Department",2,5,"5.89","5.49",8),
  ("Kevyn Bentley","Mathematics",4,5,"3.12","3.82",1),
  ("Brennan Mclaughlin","Chemistry",6,12,"9.09","4.43",7),
  ("Kyle Joyce","Chemistry",7,14,"3.18","8.27",1),
  ("Xander Morin","Mathematics",8,15,"9.76","5.27",4),
  ("Zachery Good","Biology",1,2,"8.27","6.75",4),
  ("Noelani Walter","Chemistry",7,13,"3.54","3.71",3),
  ("Willow Fowler","Chemistry",2,9,"7.64","3.44",4),
  ("Eric Chapman","Chemistry",3,6,"9.75","6.73",3),
  ("Maryam Talley","Chemistry",3,16,"4.96","8.14",3),
  ("Nehru Potts","Chemistry",7,16,"7.24","3.30",2),
  ("Davis Mcgee","Mathematics",6,11,"7.91","5.53",5),
  ("Leandra Steele","Mathematics",7,15,"3.13","7.64",3),
  ("Ian Melendez","Mathematics",3,2,"6.65","7.83",2),
  ("Sybill Norton","Chemistry",6,1,"4.71","3.58",1),
  ("Regina Collier","Biology",2,9,"8.59","7.31",4),
  ("Gary Calderon","Biology",4,8,"2.79","8.10",2),
  ("Maggie Harmon","Computer Science Department",5,5,"8.11","2.16",4),
  ("Perry Gonzalez","Biology",3,13,"7.69","4.14",4),
  ("Myra Wagner","Biology",2,5,"2.14","9.69",5),
  ("Kennan Hopkins","Mathematics",7,7,"9.51","8.76",1),
  ("Mercedes Ayala","Computer Science Department",5,8,"2.03","8.85",3),
  ("Serina Lowery","Computer Science Department",5,2,"5.59","3.96",6),
  ("Peter Rodriguez","Computer Science Department",3,1,"3.79","9.19",2),
  ("Fredericka Sampson","Biology",1,12,"9.13","7.40",4);
INSERT INTO `student_registration` (`name`,`department`,`year_of_studies`,`current_semester`,`project_grade`,`final_exam_grade`,`courseID`)
VALUES
  ("Ashely Galloway","Mathematics",6,6,"5.45","8.22",4),
  ("Nigel Maxwell","Computer Science Department",6,14,"7.13","2.21",5),
  ("Aretha Beck","Mathematics",7,3,"9.90","3.79",4),
  ("Irene Mccarty","Biology",4,13,"3.80","3.47",6),
  ("Reece Downs","Biology",3,3,"9.41","5.81",2),
  ("Colt Mckenzie","Biology",4,8,"4.94","6.56",2),
  ("Oleg Cross","Biology",1,2,"3.07","3.27",4),
  ("Elmo Gibbs","Mathematics",5,3,"4.48","2.34",5),
  ("Giacomo Chan","Computer Science Department",2,12,"8.04","7.05",5),
  ("Chelsea Woodward","Biology",5,14,"7.68","3.02",6),
  ("Addison Haney","Computer Science Department",2,15,"3.58","2.23",2),
  ("Patrick Elliott","Chemistry",1,15,"9.18","7.78",4),
  ("Nero Walters","Biology",4,3,"7.48","8.07",5),
  ("Steel Bright","Computer Science Department",7,7,"9.93","8.12",2),
  ("Channing Robles","Mathematics",6,15,"7.79","6.12",3),
  ("Gareth Webster","Computer Science Department",5,3,"4.37","5.10",3),
  ("Lucius Cantrell","Biology",2,15,"5.50","6.63",3),
  ("Dane Miles","Computer Science Department",5,15,"2.53","3.48",2),
  ("Cassidy Webster","Mathematics",7,7,"6.99","9.78",6),
  ("Hall Mason","Mathematics",4,8,"7.64","3.19",5),
  ("Kevyn Hardy","Computer Science Department",3,2,"6.71","6.45",6),
  ("Bell Contreras","Mathematics",2,15,"3.45","2.76",4),
  ("Shelley Phelps","Computer Science Department",4,14,"2.66","7.25",6),
  ("Ulric Harvey","Mathematics",7,7,"4.78","5.19",3),
  ("Quinn Holden","Chemistry",1,7,"3.76","2.45",2),
  ("Kane Dalton","Computer Science Department",5,10,"7.53","4.31",8),
  ("Neil Crosby","Chemistry",6,8,"5.20","9.22",7),
  ("Macy Espinoza","Chemistry",8,12,"4.61","6.98",2),
  ("Amir Patrick","Computer Science Department",3,3,"8.29","5.18",5),
  ("Barrett Sweeney","Biology",6,3,"5.60","7.52",5),
  ("Quon Oneal","Mathematics",5,13,"5.96","8.13",2),
  ("Montana Parsons","Mathematics",5,12,"9.64","8.61",1),
  ("Madison Hammond","Mathematics",3,8,"9.88","2.07",6),
  ("Audra Castillo","Chemistry",3,7,"9.09","6.99",7),
  ("Salvador Duke","Mathematics",3,9,"3.96","7.57",7),
  ("Iola Moses","Mathematics",3,11,"7.93","2.90",6),
  ("Nathaniel Preston","Chemistry",6,6,"4.06","7.00",3),
  ("Keaton Payne","Chemistry",7,15,"8.61","9.69",5),
  ("Mara Hahn","Biology",5,9,"7.61","9.66",2),
  ("Marah Clay","Chemistry",4,8,"9.47","6.90",4),
  ("David Mclaughlin","Chemistry",6,10,"5.32","8.57",7),
  ("Desiree Sampson","Biology",8,10,"4.85","6.21",5),
  ("Britanney Houston","Biology",3,12,"8.23","5.90",3),
  ("Abel Vazquez","Mathematics",2,8,"2.16","3.53",2),
  ("Castor Scott","Computer Science Department",3,11,"9.47","9.33",7),
  ("Quintessa Foreman","Mathematics",7,9,"4.83","5.18",2),
  ("Destiny Johns","Computer Science Department",3,13,"8.58","6.07",6),
  ("Michael Franklin","Biology",5,9,"4.69","5.30",8),
  ("Maryam Doyle","Biology",3,7,"7.69","7.26",6),
  ("Vincent Herrera","Computer Science Department",6,6,"5.66","9.94",1);
