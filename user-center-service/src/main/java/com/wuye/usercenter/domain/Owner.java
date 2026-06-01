package com.wuye.usercenter.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

@EqualsAndHashCode(callSuper = false)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Owner extends Common{
    private String id;
    @JsonIgnore
    private String pwd;
    private String ownName;
    private String ownSex;
    private Integer ownAge;
    private String phone;
    private Date ownCheckintime;

}
