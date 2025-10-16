package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.FirstOrderRightsRpc;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.diag.review.center.export.dto.WhetherHaveOrderRightsDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 组装问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportAfterImageInit")
public class PageSupportAfterImageInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportAfterImageInitServiceImpl.class);

    @Autowired
    private FirstOrderRightsRpc firstOrderRightsRpc;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        DiagInfoDTO diagInfo = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        String doctorPin = diagInfo.getReceptionDoctorPin() != null ? diagInfo.getReceptionDoctorPin() : diagInfo.getDoctorPin();
        if(diagInfo == null || StringUtil.isBlank(doctorPin)){
            logger.info("PageSupportImMessageInitServiceImpl->initData,未获取到问诊单信息");
            return;
        }
        WhetherHaveOrderRightsDTO whetherHaveOrderRightsDTO = new WhetherHaveOrderRightsDTO();
        whetherHaveOrderRightsDTO.setUserPin(diagInfo.getUserPin());
        whetherHaveOrderRightsDTO.setDoctorPin(doctorPin);
        whetherHaveOrderRightsDTO.setDiagType(DiagTypeEnum.AFTER_IMAGE_TEXT.getId());
        Boolean result = firstOrderRightsRpc.whetherHaveOrderRightsWithoutResourceLock(whetherHaveOrderRightsDTO);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_AFTER_IMAGE, result);
    }
}
