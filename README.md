# Course Management App

A web application for teachers. They log in, manage their courses and students, enter grades and see how the class did. Built with Java, Spring Boot and Thymeleaf.

This was the project of the [Software Engineering](https://www.cse.uoi.gr/course/software-engineering/?lang=en) course at the Department of Computer Science and Engineering, University of Ioannina. Anastasios Kontos and I built it as a team. The first commit holds our version from May 2022, which had the login, the courses, and the students with their two grades. In December 2026 I came back to finish it: I added the overall grades and the statistics, moved it to a current version of Spring Boot, and rewrote the parts that weren't safe.

<p>
<picture>
  <source media="(prefers-color-scheme: dark)" srcset="images/statistics-dark.webp">
  <img alt="The statistics page of a course: a chart of the overall grades, and a table with the average, median, percentiles and more" src="images/statistics-light.webp" width="100%">
</picture>
</p>

## What it does

- **Courses:** each teacher adds, edits and deletes their own courses, and can't see anyone else's.
- **Students and grades:** a list for each course that can be searched and sorted, with a project grade and an exam grade. The app works out the overall grade, and the teacher chooses how much the project counts.
- **Statistics:** ten numbers for each kind of grade, from the average to the skewness, and a chart of the overall grades.
- **Help:** a page that explains how grades are calculated and what each statistic means.

<p>
<picture>
  <source media="(prefers-color-scheme: dark)" srcset="images/students-dark.webp">
  <img alt="The students of a course with their grades. Passing grades are green and failing ones are red" src="images/students-light.webp" width="100%">
</picture>
</p>

## Run it

You need a Java JDK, version 17 or newer. From the project folder:

```
./mvnw spring-boot:run
```

On Windows, write `.\mvnw` instead of `./mvnw`. The first start downloads the libraries. Then open http://localhost:8080 and log in as `maria` or `nikos`, both with the password `demo`.

The app starts with sample data in a database in memory, so every start is fresh. The people and grades are made up. The settings for MySQL, the database we used in class, are in `application-mysql.properties`. I have only tested this version with the database in memory.

## What changed since 2022

- **Two teachers at once:** the server remembered only the last teacher who logged in, so two of them could end up in each other's courses. Now every request looks up who is asking.
- **Private courses:** anyone who was logged in could open or delete any course by changing the address. Now that answers "not found".
- **Deleting:** a plain link could delete a course. Now it takes a form that other websites can't fake.
- **Checks on what is typed:** a grade of 11, a course without a title or the same student twice is refused, with a message next to the field.
- **Exact grades:** the app calculates with decimal numbers, so a grade exactly between two others always rounds up.

## How it is built

| Package | What is in it |
|---|---|
| `controller` | Receives the requests and picks the page to show |
| `service` | The rules, such as who may see which course |
| `dao` | Reads and writes the database |
| `domain` | Courses and students, and the calculation of the overall grade |
| `statistics` | One small object for each statistic. To add one, add a line to `StatisticsConfig` |
| `config` | Login and security |

The statistics come from Apache Commons Math, but only the `statistics` package knows that, so the library can be replaced without touching the rest.

## Tests

```
./mvnw test
```

94 tests check the app at four levels and run 99% of its lines:

| Level | What is checked |
|---|---|
| `domain`, `statistics` | The calculations, without a database |
| `dao` | What is saved in the database and how it is found |
| `service` | The rules, such as who may see which course |
| `controller` | Every page and form, the way a browser uses them |
