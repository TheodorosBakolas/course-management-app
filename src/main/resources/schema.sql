create table users (
    username varchar(50) not null primary key,
    password varchar(120) not null,
    enabled boolean not null
);

create table authorities (
    username varchar(50) not null,
    authority varchar(50) not null,
    foreign key (username) references users (username)
);

create table course (
    id int not null auto_increment primary key,
    instructor varchar(50) not null,
    code varchar(20) not null,
    title varchar(60) not null,
    syllabus varchar(1000),
    study_year int not null,
    semester int not null,
    project_weight int not null,
    unique (instructor, code),
    foreign key (instructor) references users (username)
);

create table student_registration (
    id int not null auto_increment primary key,
    course_id int not null,
    student_number varchar(20) not null,
    name varchar(60) not null,
    department varchar(60),
    registration_year int not null,
    year_of_studies int not null,
    current_semester int not null,
    project_grade decimal(4, 2),
    final_exam_grade decimal(4, 2),
    unique (course_id, student_number),
    foreign key (course_id) references course (id) on delete cascade
);
