package com.jd.newnethp.diag.front.center.service.patient.checkrule.reminddrugskurxcheckruleserviceimpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.dto.param.RemindDrugSkuRxParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugSkuStatusDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.RemindDrugSkuConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.RemindDrugSkuRxCheckRuleService;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.ShowSkuInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.ShowSkuResultDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 是否指定的提单场景值
 * author zhangshaodi
 *
 * @date 2022/8/28 11:14
 */
@Service("isAppointBusinessScene")
public class IsAppointBusinessSceneImpl implements RemindDrugSkuRxCheckRuleService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private OrderServiceRpc orderServiceRpc;
    @Override
    public DrugSkuStatusDTO checkRule(RemindDrugSkuRxParam remindDrugSkuRxParam,RemindDrugSkuConfigDTO remindDrugSkuConfigDTO) {

        DrugSkuStatusDTO drugSkuStatusDTO = new DrugSkuStatusDTO();
        drugSkuStatusDTO.setWhetherRemind(false);

        if(remindDrugSkuConfigDTO.getCheckAppointBusinessScene() != null && !remindDrugSkuConfigDTO.getCheckAppointBusinessScene()){
            logger.info("IsAppointBusinessSceneImpl-->checkRule CheckAppointBusinessScene is false,not check appointBusinessScene");
            drugSkuStatusDTO.setContinueOrNot(true);
            return drugSkuStatusDTO;
        }

        String body = remindDrugSkuRxParam.getBody();
        JSONObject jsonObject = new JSONObject();
        if(StringUtil.isNotBlank(body)){
            jsonObject = JsonUtil.parseObject(body);
        }
        jsonObject.put("isNewPage",1);
        ShowSkuResultDTO quickShowSkuInfo = orderServiceRpc.getQuickShowSkuInfo(remindDrugSkuRxParam.getCardBusinessScene(), remindDrugSkuRxParam.getUserPin(), jsonObject.toJSONString());

        if(quickShowSkuInfo == null){
            logger.info("IsAppointBusinessSceneImpl-->checkRule quickShowSkuInfo is null,see it as not appointBusinessScene");
            drugSkuStatusDTO.setContinueOrNot(false);
            return drugSkuStatusDTO;
        }
        List<ShowSkuInfoDTO> showSkuInfoList = quickShowSkuInfo.getShowSkuInfoList();
        if(CollectionUtil.isEmpty(showSkuInfoList)){
            logger.info("IsAppointBusinessSceneImpl-->checkRule showSkuInfoList is null,see it as not appointBusinessScene");
            drugSkuStatusDTO.setContinueOrNot(false);
            return drugSkuStatusDTO;
        }

        for (ShowSkuInfoDTO showSkuInfoDTO:showSkuInfoList){
            if(remindDrugSkuConfigDTO.getAppointBusinessScene().contains(showSkuInfoDTO.getScene())){
                drugSkuStatusDTO.setContinueOrNot(true);
                return drugSkuStatusDTO;
            }
        }
        logger.info("IsAppointBusinessSceneImpl-->checkRule is not appointBusinessScene");
        drugSkuStatusDTO.setContinueOrNot(false);
        return drugSkuStatusDTO;
    }
}
