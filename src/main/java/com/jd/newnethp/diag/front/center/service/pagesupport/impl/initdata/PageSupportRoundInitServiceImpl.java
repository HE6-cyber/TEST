package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.BusinessData;
import com.jd.newnethp.diag.review.center.export.dto.TimeLimitDTO;
import com.jd.newnethp.diag.review.center.export.dto.TimeLimitRestInfoDTO;
import com.jd.newnethp.diag.review.center.export.service.TimeLimitExport;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 轮次处理
 * 无轮次不能说话
 *
 * @author fanxinxin
 * @date 2022-10-20 18:15
 */
@Slf4j
@Service("pageSupportRoundInit")
public class PageSupportRoundInitServiceImpl implements PageSupportInitData {

    /**
     * timeLimitExport
     */
    @Resource
    private TimeLimitExport timeLimitExport;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        DiagInfoDTO diagInfo = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);

        //诊后单不处理
        //String sid = StringUtil.hasBlank(diagInfo.getSid())?diagInfo.getGid():diagInfo.getSid();
        if (diagInfo.getBusinessData() != null) {
            String gdiagSid = JsonUtil.parseObject(diagInfo.getBusinessData()).getString("gdiagSid");
            if (StringUtil.isNotEmpty(gdiagSid)) {
                return;
            }
        }
        TimeLimitDTO timeLimitDTO = new TimeLimitDTO();
        timeLimitDTO.setDiagId(diagInfo.getPlatformDiagId());
        timeLimitDTO.setUserPin(diagInfo.getUserPin());
        log.info("PageSupportRoundInitServiceImpl.initData timeLimitDTO:{}", JsonUtil.toJSONString(timeLimitDTO));
        Result<TimeLimitRestInfoDTO> diagInResult = timeLimitExport.getRestTime(RxClientUtil.getRxClientDTO(null), timeLimitDTO);
        log.info("PageSupportRoundInitServiceImpl.initData diagInResult:{}", JsonUtil.toJSONString(diagInResult));
        if (diagInResult != null && BusinessErrorCode.SUCCESS.getCode().equals(diagInResult.getCode())
                && diagInResult.getData() != null && diagInResult.getData().getRestTime() > 0) {
            //有问诊轮次
            pageSupportContext.put(PageSupportConstant.CON_TIME_LIMIT_INFO, diagInResult.getData());
        } else {
            //无轮次
            pageSupportContext.put(PageSupportConstant.CON_TIME_LIMIT_INFO, null);
        }
    }
}
