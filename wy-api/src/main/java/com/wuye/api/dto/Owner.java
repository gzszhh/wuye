package com.wuye.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Owner extends Common{
    private String id;
//    @JsonIgnore
    private String pwd;
    private String ownName;
    private String ownSex;
    private Integer ownAge;
    private String phone;
    private Date ownCheckintime;

}
