package com.hr.person.dto;

import com.hr.person.entity.PersonEducation;
import com.hr.person.entity.PersonFamily;
import com.hr.person.entity.PersonWorkExp;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class PersonDetailDTO extends com.hr.person.entity.Person {
    private List<PersonEducation> educations;
    private List<PersonWorkExp> workExps;
    private List<PersonFamily> families;
}