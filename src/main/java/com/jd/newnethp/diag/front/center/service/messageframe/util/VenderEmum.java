package com.jd.newnethp.diag.front.center.service.messageframe.util;

/**
 * Enum VenderEmum ...
 *
 * @author jinxin25
 * @date 2019/08/01
 */
public enum VenderEmum {

    /**
     * 京东银川互联网医院
     */
    JD_NETHP(8888L, "京东银川互联网医院"),
    /**
     * 京东南开互联网医院
     */
    NK_JD_NETHP(10213162L, "南开京东互联网医院"),

    /**
     * 安定京东互联网医院
     */
    ANDING_JD_NETHP(10316342L, "天津市安定医院"),

    /**
     * 河南中医院
     */
    HNZYY(10331302L, "豫中一"),

    /**
     * 惠爱医院
     */
    HUIAI(10340148L, "广医脑科"),

    /**
     * 沧州市中心医院
     */
    CZHYY(10418902L, "沧州市中心医院"),

    /**
     * 北大首钢医院
     */
    BDSGYY(10510184L, "北大首钢医院"),

    ;

    /**
     * 商家ID
     */
    private Long venderId;

    /**
     * 商家描述
     */
    private String venderName;

    /**
     * Method getVenderId returns the venderId of this VenderEmum object.
     * <p>
     * 商家ID
     *
     * @return the venderId (type Long) of this VenderEmum object.
     */
    public Long getVenderId() {
        return venderId;
    }

    /**
     * Method setVenderId sets the venderId of this VenderEmum object.
     * <p>
     * 商家ID
     *
     * @param venderId the venderId of this VenderEmum object.
     */
    public void setVenderId(Long venderId) {
        this.venderId = venderId;
    }

    /**
     * Method getVenderName returns the venderName of this VenderEmum object.
     * <p>
     * 商家描述
     *
     * @return the venderName (type String) of this VenderEmum object.
     */
    public String getVenderName() {
        return venderName;
    }

    /**
     * Method setVenderName sets the venderName of this VenderEmum object.
     * <p>
     * 商家描述
     *
     * @param venderName the venderName of this VenderEmum object.
     */
    public void setVenderName(String venderName) {
        this.venderName = venderName;
    }

    /**
     * Constructor VenderEmum creates a new VenderEmum instance.
     *
     * @param venderId   of type Long
     * @param venderName of type String
     */
    VenderEmum(Long venderId, String venderName) {
        this.venderId = venderId;
        this.venderName = venderName;
    }

    /**
     * Method toString
     *
     * @return String
     */
    @Override
    public String toString() {
        final StringBuffer sb = new StringBuffer("VenderEmum{");
        sb.append("venderId=").append(venderId);
        sb.append(", venderName='").append(venderName).append('\'');
        sb.append('}');
        return sb.toString();
    }

    /**
     * Method fromVenderId
     *
     * @param venderId of type Long
     * @return VenderEmum
     */
    public static VenderEmum fromVenderId(Long venderId) {
        if(venderId == null) {
            return JD_NETHP;
        }
        VenderEmum[] values = VenderEmum.values();
        for(VenderEmum venderEmum : values) {
            if(venderEmum.getVenderId().equals(venderId)) {
                return venderEmum;
            }
        }
        return null;
    }


}
