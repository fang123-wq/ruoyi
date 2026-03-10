package com.ruoyi.system.domain;

import java.io.Serializable;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * Progress node embedded in a maintenance work order.
 */
public class MtWorkOrderProgress implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String nodeLabel;

    private String nodeStatus;

    private String actionType;

    private String operatorName;

    private String tone;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date actionTime;

    private String content;

    public String getNodeLabel()
    {
        return nodeLabel;
    }

    public void setNodeLabel(String nodeLabel)
    {
        this.nodeLabel = nodeLabel;
    }

    public String getNodeStatus()
    {
        return nodeStatus;
    }

    public void setNodeStatus(String nodeStatus)
    {
        this.nodeStatus = nodeStatus;
    }

    public String getActionType()
    {
        return actionType;
    }

    public void setActionType(String actionType)
    {
        this.actionType = actionType;
    }

    public String getOperatorName()
    {
        return operatorName;
    }

    public void setOperatorName(String operatorName)
    {
        this.operatorName = operatorName;
    }

    public String getTone()
    {
        return tone;
    }

    public void setTone(String tone)
    {
        this.tone = tone;
    }

    public Date getActionTime()
    {
        return actionTime;
    }

    public void setActionTime(Date actionTime)
    {
        this.actionTime = actionTime;
    }

    public String getContent()
    {
        return content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }
}
