package com.wuye.api.dto;



import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class Admin extends Common {

    private Integer userId;
    @NotBlank(message = "员工账号不能为空")
    private String username;
    @Pattern(regexp = "^\\S{1,10}$")
    private String admName;

    private String pwd;
    private String admSex;
    private int admAge;
    private String admPhone;
    private String admMemo;
    private String avatar;
    private String salt;

    private String roleName;
    private Integer roleId;


    // 正确的Setter方法（对应userId）
    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    // 正确的Getter方法
    public Integer getUserId() {
        return this.userId;
    }

}
