package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.hall;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorScheduleDetailDto;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.constants.SingleConstants;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorScheduleHallRpc;
import lombok.Data;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 门诊大厅- 24小时 当前时刻点
 * @author liujiangshan1
 * @date 2022-07-29 16:31
 */
@Component(PageDisplayHallNowTimeInit.INIT_COMP_NAME)
public class PageDisplayHallNowTimeInit implements PageDisplayInitData {
    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    /**
     * 组件名称
     */
    public static final String INIT_COMP_NAME = "pageDisplayHallNowTimeInit";

    /**
     * 上下文 中 返回 是否展示倒计时按钮，是否展示 提醒标签
     * @param pageDisplayContext
     */
    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        logger.info("pageDisplayHallNowTimeInit执行组件");
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_HALL_TEXT_NOW,SingleConstants.DEFAULT_DAY_START_TIME.until(LocalTime.now(), ChronoUnit.SECONDS));
    }



}
