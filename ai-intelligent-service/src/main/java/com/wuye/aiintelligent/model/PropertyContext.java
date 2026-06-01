package com.wuye.aiintelligent.model;


import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class PropertyContext {
    /**
     * 会话ID
     */
    private String sessionId;

    /**
     * 用户房号
     */
    private String roomNumber;

    /**
     * 用户姓名
     */
    private String userName;

    /**
     * 联系方式
     */
    private String phoneNumber;

    /**
     * 当前正在处理的业务类型
     * fee: 查询费用
     * repair: 报修
     * complaint: 投诉
     * consult: 咨询
     */
    private String currentBizType;

    /**
     * 报修描述
     */
    private String repairDesc;

    /**
     * 投诉内容
     */
    private String complaintContent;

    /**
     * 上一次对话内容
     */
    private String lastMessage;

    /**
     * 对话轮次
     */
    private int turnCount = 0;

    /**
     * 判断信息是否完整
     */
    public boolean isInfoComplete() {
        if ("repair".equals(currentBizType)) {
            return roomNumber != null && repairDesc != null;
        } else if ("complaint".equals(currentBizType)) {
            return roomNumber != null && complaintContent != null;
        } else if ("fee".equals(currentBizType)) {
            return roomNumber != null;
        }
        return true;
    }

    /**
     * 获取缺失的信息列表
     */
    public List<String> getMissingInfo() {
        List<String> missing = new ArrayList<>();
        if ("repair".equals(currentBizType)) {
            if (roomNumber == null) missing.add("房号");
            if (repairDesc == null) missing.add("故障描述");
        } else if ("complaint".equals(currentBizType)) {
            if (roomNumber == null) missing.add("房号");
            if (complaintContent == null) missing.add("投诉内容");
        } else if ("fee".equals(currentBizType)) {
            if (roomNumber == null) missing.add("房号");
        }
        return missing;
    }
}