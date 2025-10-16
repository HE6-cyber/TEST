package com.jd.newnethp.diag.front.center.service.patient.submitorderscard;

import com.jd.newnethp.diag.front.center.common.domain.CardResultDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard;
import com.jd.newnethp.diag.patient.center.export.core.dto.ShowSkuInfoDTO;

import java.util.List;
import java.util.Map;

/**
 * 过滤卡片规则逻辑
 *
 * @author pengdeman
 */
public interface FilterCardRuleService {

    /**
     * 过滤卡片
     *
     * @param filterCardRuleParamMap 过滤卡片配置参数信息
     * @param cardInfoList 卡片集合
     * @return 过滤后的结果集
     */
    List<DoctorServiceCard> filterCardRule(Map<String, Object> filterCardRuleParamMap, List<DoctorServiceCard> cardInfoList);
}
