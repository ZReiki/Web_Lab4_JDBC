package ua.edu.nuos.web_lab4_jdbc.model;

import lombok.*;

@Getter
@AllArgsConstructor
public class GroupStats {
    private String groupName;
    private int admissionYear;
    private String curator;
    private int studentsCount;
    private String headman;
}
