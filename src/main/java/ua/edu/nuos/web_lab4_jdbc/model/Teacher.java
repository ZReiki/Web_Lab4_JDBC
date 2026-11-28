package ua.edu.nuos.web_lab4_jdbc.model;

import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Teacher {
    private long teacherId;
    private String lastName;
    private String firstName;
    private String middleName;
    private String email;
    private String academicTitle;
    private String degree;

    // повне ПІБ для таблиць і випадних списків
    public String getFullName() {
        return lastName + " " + firstName + (middleName == null || middleName.isBlank() ? "" : " " + middleName);
    }
}
