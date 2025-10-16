package com.jd.newnethp.diag.front.center.service.patient.pennant.domain;

import lombok.Data;


/**
 * 锦旗扩展数据
 *
 * @author wufan13
 * @date 2022-12-27 16:44
 */
@Data
public class PennantExtInfo {

    /**
     * 锦旗名称
     */
    private String pennantName;

    /**
     * 锦旗图片
     */
    private String pennantLogo;

    /**
     * 支付完成锦旗图片
     */
    private String pennantImg;

    /**
     * 锦旗描述
     */
    private String pennantDesc;

}
