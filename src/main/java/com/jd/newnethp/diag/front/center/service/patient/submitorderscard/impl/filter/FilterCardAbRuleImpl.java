package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.filter;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.CardResultDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.FilterCardRuleService;
import com.jd.newnethp.diag.patient.center.export.core.dto.ShowSkuInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * ab规则
 * A未配置直接返回
 * A配置了则判断B是否配置
 *      如果B未配置则A配置中不包含的卡片元素被移除
 *      如果B配置了则B配置中包含的卡片元素被移除
 *
 * @author pengdeman
 */
@Slf4j
@Service("filterCardAbRule")
public class FilterCardAbRuleImpl implements FilterCardRuleService {

    @Override
    public List<DoctorServiceCard> filterCardRule(Map<String, Object> filterCardRuleParamMap, List<DoctorServiceCard> cardInfoList) {

        log.info("FilterCardAbRuleImpl -> filterCardRule -> filterCardRuleParamMap={}, cardInfoList={}", JsonUtil.toJSONString(filterCardRuleParamMap), JsonUtil.toJSONString(cardInfoList));
        if (MapUtils.isEmpty(filterCardRuleParamMap) || Objects.isNull(filterCardRuleParamMap.get("coexistA"))) {
            return cardInfoList;
        }

        List<Integer> coexistA = (List<Integer>) filterCardRuleParamMap.get("coexistA");
        log.info("FilterCardAbRuleImpl -> filterCardRule -> coexistA={}", JsonUtil.toJSONString(coexistA));
        if (CollectionUtils.isEmpty(coexistA)) {
            return cardInfoList;
        }

        // 没有命中A则返回
        if (!matchA(coexistA, cardInfoList)) {
            return cardInfoList;
        }

        Iterator<DoctorServiceCard> iterator = cardInfoList.iterator();
        while (iterator.hasNext()) {
            DoctorServiceCard next = iterator.next();
            Integer scene = next.getScene();
            if (Objects.isNull(filterCardRuleParamMap.get("coexistB"))) {
                if (!coexistA.contains(scene)) {
                    iterator.remove();
                }
            } else {
                List<Integer> coexistB = (List<Integer>) filterCardRuleParamMap.get("coexistB");
                log.info("FilterCardAbRuleImpl -> filterCardRule -> coexistB={}", JsonUtil.toJSONString(coexistB));
                if (CollectionUtils.isNotEmpty(coexistB) && coexistB.contains(scene)) {
                    iterator.remove();
                }
            }
        }

        return cardInfoList;
    }

    /**
     * 判断是否命中A集合
     *
     * @param coexistA A集合
     * @param cardInfoList 卡片信息集合
     * @return 判断结果
     */
    private boolean matchA(List<Integer> coexistA, List<DoctorServiceCard> cardInfoList) {
        for (DoctorServiceCard cardInfo : cardInfoList) {
            if (coexistA.contains(cardInfo.getScene())) {
                return true;
            }
        }
        return false;
    }

}
