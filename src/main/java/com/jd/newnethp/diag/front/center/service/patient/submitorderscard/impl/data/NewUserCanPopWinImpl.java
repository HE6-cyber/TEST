package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.GetCardInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.OrderRightsExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.NewUserTagDTO;
import com.jd.newnethp.diag.review.center.export.service.OrderRightsExport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 新用户校验（通过弹窗）
 *
 * @author pengdeman
 */
@Slf4j
@Service("newUserCanPopWin")
public class NewUserCanPopWinImpl implements GetCardInfoService {

    @Resource
    private OrderRightsExportRpc orderRightsExportRpc;

    @Override
    public void buildCardInfo(SubmitOrderCardContext submitOrderCardContext, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo) {

        NewUserTagDTO newUserRight = null;
        try{
            newUserRight = orderRightsExportRpc.whetherNewUser(submitOrdersCardParam.getUserPin(), 2);
        }catch (Exception e){
            log.error("CheckNewUserCanPopWinImpl -> buildCardInfo getNewUserRight error",e);
        }

        if (Objects.nonNull(newUserRight) && Objects.nonNull(newUserRight.getCanPopWin())) {
            submitOrderCardContext.setCanPopWin(newUserRight.getCanPopWin());
        }
    }
}
