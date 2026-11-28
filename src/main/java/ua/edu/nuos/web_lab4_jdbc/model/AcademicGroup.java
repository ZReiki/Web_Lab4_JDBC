package ua.edu.nuos.web_lab4_jdbc.model;

import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AcademicGroup {
    private long groupId;
    private String name;
    private int admissionYear;
    private String specialtyCode;
    private String departmentName;
    private long curatorTeacherId;
    private String curatorName; // ПІБ куратора
}
