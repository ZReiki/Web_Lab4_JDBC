package ua.edu.nuos.web_lab4_jdbc.model;

import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Student {
    private long studentId;
    private long groupId;
    private String lastName;
    private String firstName;
    private String middleName;
    private String email;
    private String studentCardNo;
    private boolean headman;
    private String groupName;

    public String getFullName() {
        return lastName + " " + firstName + (middleName == null || middleName.isBlank() ? "" : " " + middleName);
    }
}
