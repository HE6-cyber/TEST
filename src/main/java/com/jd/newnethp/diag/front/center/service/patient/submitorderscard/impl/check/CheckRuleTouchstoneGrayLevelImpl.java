package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.check;

import com.jd.abtest.sdk.entity.UserInfo;
import com.jd.abtest.v2.api.domain.ExpLabel;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.CheckCardShowRuleService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 单卡片灰度-试金石
 * @author zhangkai317
 * @data 2022年11月17日
 */
@Service("checkRuleTouchstoneGrayLevel")
public class CheckRuleTouchstoneGrayLevelImpl implements CheckCardShowRuleService {

    private static final Logger logger = LoggerFactory.getLogger(CheckRuleTouchstoneGrayLevelImpl.class);

    @Autowired
    private ABTestService abTestService;

    @Override
    public boolean runCheck(SubmitOrderCardInfo cardConfigInfo, DoctorSKUDTO doctorSku, DoctorDiagDTO doctorDiag, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardContext submitOrderCardContext) {
        Map<String, String> param = cardConfigInfo.getParam();
        try{
            if(MapUtils.isEmpty(param)){
                return false;
            }
            if(StringUtil.isNotBlank(param.get("finalVersion"))){
                return Boolean.parseBoolean(param.get("finalVersion"));
            }
            String expId = param.get("expId");
            UserInfo userInfo = new UserInfo();
            userInfo.setUserPin(submitOrderCardContext.getUserPin());
            ExpLabel label = abTestService.getExpLabelInfo(userInfo, expId, param.get("defaultLabel"));
            cardConfigInfo.setExpId(expId);
            cardConfigInfo.setBuriedStr(label.getBuriedStr());
            return abTestService.getBooleanValue(expId, label.getLabel(), param.get("paramName"), Boolean.parseBoolean(param.get("defaultResult")));
        }catch (Exception e) {
            logger.info("CheckRuleTouchstoneGrayLevelImpl-->runCheck error",e);
        }
        return false;
    }
}
