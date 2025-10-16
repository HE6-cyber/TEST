package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.ParseException;
import java.util.Date;


/**
 * 处方卡片 - 处方卡片硬配置
 *
 * @author shizhanwei3
 * @data 2021年11月02日
 */
@Slf4j
@Service("pageSupportRxCardConfigInit")
public class PageSupportRxCardConfigInitServiceImpl implements PageSupportInitData {

    @Resource
    private DuccUtil duccUtil;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        // 默认为0；倒计时为0，前端不展示计时文案
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_COUNTDOWN_TIME, 0);
        // 查询配置
        String rxCardConfigStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.RXCARDCONFIG, "");
        Integer defaultCountdownTime = 60;
        if (StringUtil.isNotEmpty(rxCardConfigStr)) {
            JSONObject rxCardConfig = JsonUtil.parseObject(rxCardConfigStr);
            String totalCountdownTimeStr = rxCardConfig.getString("countdownTime");
            if(StringUtil.isNotEmpty(totalCountdownTimeStr)){
                defaultCountdownTime = Integer.valueOf(totalCountdownTimeStr);
            }
            String countdownWarnMsg = rxCardConfig.getString("countdownWarnMsg");
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_COUNTDOWN_WARN_MSG, countdownWarnMsg);
        }
        // 查询处方创建时间
        RxInfoDTO rxInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_PRESCRIPTION_INFO, RxInfoDTO.class);
        String rxCreateTimeStr = rxInfoDTO.getRxCreateTime();
        Date rxCreateTime = new Date();
        if (StringUtil.isNotEmpty(rxCreateTimeStr)) {
            try {
                rxCreateTime = DateUtil.parseDate(rxCreateTimeStr,"yyyy-MM-dd HH:mm:ss");
            } catch (ParseException e) {
                rxCreateTime = new Date();
            }
        }
        // 当前时间
        Date curDate = new Date();
        // 当前时间距离开方时间差，秒
        Double periodDouble = (curDate.getTime() - rxCreateTime.getTime()) / 1000.0;
        Integer existedSeconds = periodDouble.intValue();
        int countdownTime = defaultCountdownTime - existedSeconds;
        countdownTime = countdownTime < 0 ? 0 : countdownTime;
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_COUNTDOWN_TIME, countdownTime);
    }
}
