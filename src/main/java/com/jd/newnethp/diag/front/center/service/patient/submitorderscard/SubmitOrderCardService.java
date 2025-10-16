package com.jd.newnethp.diag.front.center.service.patient.submitorderscard;

import com.jd.newnethp.diag.front.center.common.domain.CardResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;

/**
 * 提单卡片服务
 *
 * @author pengdeman
 */
public interface SubmitOrderCardService {

    /**
     * 获取提单卡片信息
     *
     * @param submitOrdersCardParam 入参对象
     * @param cardScene 卡片场景值
     * @return 卡片信息
     */
    CardResultDTO getSubmitOrdersCardInfo(SubmitOrderCardParam submitOrdersCardParam, String cardScene);
}
