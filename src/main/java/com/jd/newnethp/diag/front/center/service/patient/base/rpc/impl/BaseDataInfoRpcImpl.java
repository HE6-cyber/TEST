package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.cps.center.export.dto.skurecommend.CpsSkuUrlDTO;
import com.jd.newnethp.cps.center.export.dto.skurecommend.param.QueryCpsUrlParam;
import com.jd.newnethp.cps.center.export.service.skurecommend.RecommendProductExportService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.BaseDataInfoRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 主数据接口实现
 *
 * @author zhangshaodi
 * @date 2021-03-25 14:08
 */
@Service
public class BaseDataInfoRpcImpl implements BaseDataInfoRpc {
    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Resource
    RecommendProductExportService recommendProductExportService;
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-RecommendProductExportService.queryCpsUrlList", mState = {JProEnum.TP})
    public List<CpsSkuUrlDTO> queryCpsUrlList(QueryCpsUrlParam queryCpsUrlParam) {
        logger.info("BaseDataInfoRpcImpl queryCpsUrlList queryCpsUrlParam={}", JsonUtil.toJSONString(queryCpsUrlParam));
        JsfResult<List<CpsSkuUrlDTO>> listJsfResult = recommendProductExportService.queryCpsUrlList(queryCpsUrlParam);
        logger.info("BaseDataInfoRpcImpl queryCpsUrlList listJsfResult={}", JsonUtil.toJSONString(listJsfResult));

        if(listJsfResult !=null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode())){
            return listJsfResult.getData();
        }
        return null;
    }
}
