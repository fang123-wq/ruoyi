package com.ruoyi.system.domain;

import java.io.Serializable;

/**
 * Material item embedded in a maintenance work order.
 */
public class MtWorkOrderMaterial implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String materialName;

    private String materialSpec;

    private Integer quantity;

    public String getMaterialName()
    {
        return materialName;
    }

    public void setMaterialName(String materialName)
    {
        this.materialName = materialName;
    }

    public String getMaterialSpec()
    {
        return materialSpec;
    }

    public void setMaterialSpec(String materialSpec)
    {
        this.materialSpec = materialSpec;
    }

    public Integer getQuantity()
    {
        return quantity;
    }

    public void setQuantity(Integer quantity)
    {
        this.quantity = quantity;
    }
}
