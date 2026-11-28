# Web_Lab4_JakartaEE-DB

Лабораторна робота №4 з дисципліни «Web-технології та Web-дизайн».
Вебзастосунок на Jakarta EE (сервлети + JSP + JSTL + JDBC) для роботи з БД MySQL `thesis_flow_lab4`.
Таблиці та оформлення взято з курсової роботи (вебсистема розподілу тем ThesisFlow).

## База даних

| Таблиця | Призначення | Зв'язок |
|---|---|---|
| `teachers` | викладачі (куратори груп) | — |
| `academic_groups` | академічні групи | N : 1 з `teachers` (`curator_teacher_id`, on delete restrict) |
| `students` | студенти | N : 1 з `academic_groups` (`group_id`, on delete restrict) |

## Можливості

- CRUD для кожної з трьох таблиць: додавання, перегляд списку, пошук за ID, редагування та видалення.
- Фільтр студентів за групою.
- Сторінка «Запити»: 6 запитів із параметрами, результат у таблиці та текст SQL-запиту.

## Запуск

1. Виконати `sql/schema.sql`, потім `sql/data.sql` (MySQL Workbench або консоль).
2. Скопіювати `src/main/resources/db.properties.example` у `db.properties` і вказати свій пароль.
3. Зібрати `war` (`mvn package`) і розгорнути на Payara Server 7 (Jakarta EE 11),
   або запустити з IntelliJ IDEA через конфігурацію Payara Server.
4. Відкрити `http://localhost:8080/Web_Lab4_JakartaEE-DB-1.0-SNAPSHOT/`.

## Структура

```
sql/                    schema.sql, data.sql, queries.sql
src/main/java/ua/edu/nuos/web_lab4/
  config/DatabaseConfig  підключення до БД з db.properties
  model/                 Teacher, AcademicGroup, Student, GroupStats
  dao/                   CrudDao<T>, TeacherDao, GroupDao, StudentDao (JDBC, PreparedStatement)
  servlet/               HomeServlet, TeacherServlet, GroupServlet, StudentServlet, QueryServlet
  util/                  ErrorMessages, FormUtils, Flash
src/main/webapp/
  css/app.css, js/app.js, js/queries.js
  WEB-INF/views/         header.jspf, footer.jspf, index, teachers, groups, students, queries (JSP)
```
