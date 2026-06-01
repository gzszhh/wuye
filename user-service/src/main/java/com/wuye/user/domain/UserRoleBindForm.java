package com.wuye.user.domain;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRoleBindForm {


    private String username;
    // 仅包含前端需要传递的用户ID（无需主键userRoleId）
    @JsonProperty("user_id")
    private Integer userId;
    // 仅包含前端需要传递的角色ID（无其他冗余字段）
    @JsonProperty("role_id")
    private Integer roleId;


}
