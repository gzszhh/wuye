package com.wuye.fee.domian;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PropertyFee {
     public int mainid;
     public String id;
     public int grosscost;
     public String paystate;
     public String ctime;
     public String etime;
     public int managementcost;
     public int watercost;
     public int electriccost;
}
