package com.jd.newnethp.diag.front.center.service.patient.iconbubble.impl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.enums.IconBubbleStyleEnum;
import com.jd.newnethp.diag.front.center.service.patient.iconbubble.IconBubbleRuleService;
import com.jd.newnethp.diag.front.center.service.patient.iconbubble.domain.IconBubbleInfo;
import com.jd.newnethp.diag.front.center.service.patient.plus.PatientPlusService;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author zhuping32
 * @version 1.0.0
 * @Description plus会员替换默认汽泡
 * @createTime 2022年05月11日 15:57:00
 */
@Service("plusIconBubbleRuleService")
public class PlusIconBubbleRuleServiceImpl implements IconBubbleRuleService {

    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private PatientPlusService patientPlusService;

    /**
     * plus会员标签不会改
     */
    private static final String PLUS_ICON="https://jkimg10.360buyimg.com/imagetools/jfs/t1/151427/11/24661/2601/62a8c111Eacb73706/ccbd242fcca05979.png";

    @Override
    public void replaceBubbleInfo(IconBubbleInfo iconBubbleInfo, String userPin, String tenantType) {

        if(StringUtil.isBlank(userPin)) {
            return;
        }

        List<UserBeneficialDTO> userBeneficialDTOS = patientPlusService.queryUseableJdPlusBeneficials(userPin);
        UserBeneficialDTO userBeneficialDTO = UserBeneficialUtil.getSumCountBeneficial(userBeneficialDTOS);
        logger.info("replaceBubbleInfo-userBeneficialDTOS={}", JsonUtil.toJSONString(userBeneficialDTO));
        if (Objects.isNull(userBeneficialDTOS)) {
            return;
        }
        //plus剩余次数大于0，并且权益状态可用
        if(userBeneficialDTO.getResidueCount() > 0 && userBeneficialDTO.getCurrentStatus() == 2) {
            String bubble = "PLUS免费";
            iconBubbleInfo.setBubble(bubble);
            iconBubbleInfo.setIconUrl(PLUS_ICON);
            iconBubbleInfo.setStyleType(IconBubbleStyleEnum.PLUS.getType());
        }
    }
}
