package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.ReviewDiagExportServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 2023年5月10日，zhangyafeng1做复诊日历二期需求，将此组件迁移到faas，本地组件废弃，新增逻辑为：出参增加diagType字段，当diagType==10007时判断用户处于移动端环境才能在im顶部露出复诊提醒浮层
 * 对应的faas组件是：PageSupportReviewSubLayerInitScript
 *
 * 是否展示复诊日历提醒浮层 初始化类
 * @author chenweixu3
 * @date 2022/12/1 3:56 PM
 **/
@Deprecated
@Slf4j
@Component("pageSupportReviewSubLayerInit")
public class PageSupportReviewSubLayerInit implements PageSupportInitData {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ReviewDiagExportServiceRpc reviewDiagExportServiceRpc;

    /**
     * reviewDiagExportServiceRpc.queryReviewDiaglayer返回结果样例
     * 需要推送：
     * {
     *     "pushFlag": true,
     *     "diagId": 21669086972000,
     *     "rxId": 1669086972000,
     *     "title": "复诊提醒-搜索”京东互联网医院“小程序，进入“我的问诊”，进行复诊。",
     *     "reviewDiagTime": "11月9日 周三 下午8:00"
     * }
     * 不需要推送：
     * {
     *     "pushFlag": false
     * }
     */
    @Override
    public void initData(PageSupportContext pageSupportContext) {
        DiagInfoDTO diagInfo = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if (Objects.isNull(diagInfo)) {
            log.info("PageSupportReviewSubLayerInit#initData -> 上下文中未获取到问诊单信息");
            return;
        }
        Long diagId = diagInfo.getPlatformDiagId();
        String sid = StringUtil.isNotBlank(diagInfo.getSid()) ? diagInfo.getSid() : diagInfo.getGid();
        String rxDataStr = reviewDiagExportServiceRpc.queryReviewDiaglayer(diagId, sid);
        if (StringUtil.isBlank(rxDataStr)) {
            log.info("PageSupportReviewSubLayerInit#initData -> rxDataStr is null");
            return;
        }
        JSONObject rxDataJson = JsonUtil.parseObject(rxDataStr);
        if (Objects.isNull(rxDataJson)) {
            log.info("PageSupportReviewSubLayerInit#initData -> rxDataJson is null");
            return;
        }
        Boolean pushFlag = rxDataJson.getBoolean("pushFlag");
        if (Objects.equals(Boolean.TRUE, pushFlag)) {
            pageSupportContext.put(PageSupportConstant.RX_REVIEW_LAYER_DATA, rxDataJson);
        }
    }

}