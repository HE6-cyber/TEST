package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.filter;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.FilterCardRuleService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service("filterCardMultilevelAbRule")
public class FilterCardMultilevelAbRuleImpl implements FilterCardRuleService {
    @Override
    public List<DoctorServiceCard> filterCardRule(Map<String, Object> filterCardRuleParamMap, List<DoctorServiceCard> cardInfoList) {
        log.info("filterCardMultilevelAbRule -> filterCardRule -> filterCardRuleParamMap={}, cardInfoList={}", JsonUtil.toJSONString(filterCardRuleParamMap), JsonUtil.toJSONString(cardInfoList));
        if (MapUtils.isEmpty(filterCardRuleParamMap) || Objects.isNull(filterCardRuleParamMap.get("skuFilterRule"))) {
            return cardInfoList;
        }
        List<UnCoexistSkuConfig> unCoexistSkuConfigList = JsonUtil.parseArray(filterCardRuleParamMap.get("skuFilterRule").toString(),UnCoexistSkuConfig.class);

        if (CollectionUtil.isEmpty(unCoexistSkuConfigList)) {
            return cardInfoList;
        }
        //过滤配置
        for (UnCoexistSkuConfig unCoexistSkuConfig : unCoexistSkuConfigList) {
            List<Integer> coexistAList = unCoexistSkuConfig.getCoexistAList();
            if (CollectionUtil.isEmpty(coexistAList)) {
                //A配置为空时
                continue;
            }
            if (!matchA(coexistAList, cardInfoList)) {
                //没有命中
                continue;
            }
            // 被命中 移除b的配置
            removeSkuByB(cardInfoList, coexistAList, unCoexistSkuConfig.getCoexistBList());
            if (unCoexistSkuConfig.isRunEnd()) {
                break;
            }
        }
        return cardInfoList;

//        List<Integer> coexistA = (List<Integer>) filterCardRuleParamMap.get("coexistA");
//        log.info("FilterCardAbRuleImpl -> filterCardRule -> coexistA={}", JsonUtil.toJSONString(coexistA));
//        if (CollectionUtils.isEmpty(coexistA)) {
//            return cardInfoList;
//        }
//
//        // 没有命中A则返回
//        if (!matchA(coexistA, cardInfoList)) {
//            return cardInfoList;
//        }
//
//        Iterator<DoctorServiceCard> iterator = cardInfoList.iterator();
//        while (iterator.hasNext()) {
//            DoctorServiceCard next = iterator.next();
//            Integer scene = next.getScene();
//            if (Objects.isNull(filterCardRuleParamMap.get("coexistB"))) {
//                if (!coexistA.contains(scene)) {
//                    iterator.remove();
//                }
//            } else {
//                List<Integer> coexistB = (List<Integer>) filterCardRuleParamMap.get("coexistB");
//                log.info("FilterCardAbRuleImpl -> filterCardRule -> coexistB={}", JsonUtil.toJSONString(coexistB));
//                if (CollectionUtils.isNotEmpty(coexistB) && coexistB.contains(scene)) {
//                    iterator.remove();
//                }
//            }
//        }

//        return cardInfoList;
    }


    /**
     * 移除b的配置.
     * 如果b配置为空，非a的全部移除
     */
    private void removeSkuByB(List<DoctorServiceCard> skuInfoList, List<Integer> coexistAList, List<Integer> coexistBList) {
        Iterator<DoctorServiceCard> iterator = skuInfoList.iterator();
        while (iterator.hasNext()) {
            DoctorServiceCard next = iterator.next();
            Integer scene = next.getScene();
            if (CollectionUtil.isEmpty(coexistBList)) {
                if (!coexistAList.contains(scene)) {
                    iterator.remove();
                }
            } else if (coexistBList.contains(scene)) {
                iterator.remove();
            }
        }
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

@Data
class UnCoexistSkuConfig{
    /**
     * scene 共存列表A
     * com.jd.newnethp.diag.patient.center.service.core.config.SubmitPageSkuConfig#scene
     */
    private List<Integer> coexistAList;
    /**
     * scene 共存列表B
     * com.jd.newnethp.diag.patient.center.service.core.config.SubmitPageSkuConfig#scene
     */
    private List<Integer> coexistBList;
    /**
     * 被命中是否结束执行 。  true 结束、 false  继续执行
     */
    private boolean runEnd;
}
