package ua.edu.nuos.web_lab4_jdbc.util;

import java.sql.SQLException;

// перетворює помилки MySQL на зрозумілі повідомлення для сторінки
public class ErrorMessages {
    private ErrorMessages() {
    }

    public static String fromSql(SQLException e) {
        return switch (e.getErrorCode()) {
            case 1062 -> "Запис з таким значенням уже існує (email, шифр групи або номер квитка мають бути унікальними)!";
            case 1451 -> "Запис не можна видалити, бо на нього посилаються інші записи!";
            case 1452 -> "Вказаного пов'язаного запису не існує!";
            case 3819 -> "Значення не пройшло перевірку (наприклад, рік вступу поза межами 2000–2100)!";
            case 0 -> "Не вдалося підключитися до БД: " + e.getMessage();
            default -> "Помилка бази даних: " + e.getMessage();
        };
    }
}
