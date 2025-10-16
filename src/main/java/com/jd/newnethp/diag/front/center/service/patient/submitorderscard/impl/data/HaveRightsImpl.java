package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.GetCardInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.RightsServiceExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.OccupyDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 查询是否有权益
 *
 * @author pengdeman
 */
@Slf4j
@Service("haveRights")
public class HaveRightsImpl implements GetCardInfoService {

    @Resource
    private RightsServiceExportRpc rightsServiceExportRpc;

    @Override
    public void buildCardInfo(SubmitOrderCardContext submitOrderCardContext, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo) {

        if (Objects.isNull(cardConfigInfo.getParam()) || StringUtil.isBlank(cardConfigInfo.getParam().get("occupyCode"))) {
            submitOrderCardContext.setHaveRights(false);
            return;
        }

        OccupyDTO occupyDTO = new OccupyDTO();
        occupyDTO.setOccupyCode(Long.parseLong(cardConfigInfo.getParam().get("occupyCode")));
        occupyDTO.setUserPin(submitOrdersCardParam.getUserPin());
        boolean result = rightsServiceExportRpc.haveRights(occupyDTO);
        log.info("CheckRuleRightsNumImpl-->haveRights result:{}", JsonUtil.toJSONString(result));

        submitOrderCardContext.setHaveRights(result);
    }
}
