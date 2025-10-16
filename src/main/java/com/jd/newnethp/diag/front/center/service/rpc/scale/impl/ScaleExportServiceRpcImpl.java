package com.jd.newnethp.diag.front.center.service.rpc.scale.impl;

import com.alibaba.fastjson.JSON;
import com.jd.health.scale.export.dto.AnswerSheetDTO;
import com.jd.health.scale.export.dto.ScaleInfoDTO;
import com.jd.health.scale.export.param.AnswerSheetParam;
import com.jd.health.scale.export.param.ScaleInfoParam;
import com.jd.health.scale.export.param.ScaleSearchParam;
import com.jd.health.scale.export.param.TenantParam;
import com.jd.health.scale.export.response.JsfResult;
import com.jd.health.scale.export.response.Page;
import com.jd.health.scale.export.service.AnswerSheetExportService;
import com.jd.health.scale.export.service.ScaleExportService;
import com.jd.medicine.base.common.annotation.LogAndUmp;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.scale.ScaleExportServiceRpc;
import com.jd.ump.profiler.CallerInfo;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@Service
public class ScaleExportServiceRpcImpl implements ScaleExportServiceRpc {

    private static final Logger logger = LogUtil.getLogger(ScaleExportServiceRpcImpl.class);

    @Autowired
    private ScaleExportService scaleExportService;

    @Autowired
    private AnswerSheetExportService answerSheetExportService;

    @Override
    public ScaleInfoDTO queryScaleInfo(ScaleInfoParam scaleInfoParam, TenantParam tenantParam) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.scale.impl.ScaleExportServiceRpcImpl.queryScaleInfo");
        try {
            logger.info("ScaleExportServiceRpcImpl -> queryScaleInfo,param, scaleInfoParam={},tenantParam={}", JSON.toJSONString(scaleInfoParam), JSON.toJSONString(tenantParam));
            JsfResult<ScaleInfoDTO> jsfResult = scaleExportService.queryScaleInfo(scaleInfoParam, tenantParam);
            logger.info("ScaleExportServiceRpcImpl -> queryScaleInfo,result={}", JSON.toJSONString(jsfResult));
            if (jsfResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                throw new RuntimeException("接口请求异常");
            }
            return jsfResult.getData();
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("ScaleExportServiceRpcImpl -> queryScaleInfo, scaleInfoParam={},tenantParam={}", JSON.toJSONString(scaleInfoParam), JSON.toJSONString(tenantParam), t);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    @Override
    public List<ScaleInfoDTO> queryScaleInfoList(ScaleInfoParam scaleParam, TenantParam tenantParam) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.scale.impl.ScaleExportServiceRpcImpl.queryScaleInfoList");
        try {
            logger.info("ScaleExportServiceRpcImpl -> queryScaleInfoList,param, scaleInfoParam={},tenantParam={}", JSON.toJSONString(scaleParam), JSON.toJSONString(tenantParam));
            JsfResult<Page<ScaleInfoDTO>> jsfResult = scaleExportService.pageScaleInfo(scaleParam, tenantParam);
            logger.info("ScaleExportServiceRpcImpl -> queryScaleInfoList,result={}", JSON.toJSONString(jsfResult));
            if (jsfResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                throw new RuntimeException("接口请求异常");
            }
            Page<ScaleInfoDTO> data = jsfResult.getData();
            if (Objects.isNull(data)) {
                return new ArrayList<>();
            }
            return data.getData();
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("ScaleExportServiceRpcImpl -> queryScaleInfoList, scaleInfoParam={},tenantParam={}", JSON.toJSONString(scaleParam), JSON.toJSONString(tenantParam), t);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    @LogAndUmp(jKey = "ScaleExportServiceRpcImpl.queryAnswerSheet", logSwitch = false)
    @Override
    public AnswerSheetDTO queryAnswerSheet(AnswerSheetParam param, TenantParam tenantParam) {
        logger.info("ScaleExportServiceRpcImpl -> queryAnswerSheet,param={},tenantParam={}", JSON.toJSONString(param), JSON.toJSONString(tenantParam));
        final JsfResult<AnswerSheetDTO> jsfResult = answerSheetExportService.queryAnswerSheet(param, tenantParam);
        logger.info("ScaleExportServiceRpcImpl -> queryAnswerSheet,result={}", JSON.toJSONString(jsfResult));
        if (jsfResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
            throw new RuntimeException("接口请求异常");
        }
        return jsfResult.getData();
    }

    @Override
    public List<ScaleInfoDTO> searchScale(ScaleSearchParam scaleSearchParam) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.scale.impl.ScaleExportServiceRpcImpl.searchScale");
        try {
            logger.info("ScaleExportServiceRpcImpl -> searchScale,param, scaleSearchParam={}", JSON.toJSONString(scaleSearchParam));
            JsfResult<List<ScaleInfoDTO>> jsfResult = scaleExportService.searchScale(scaleSearchParam);
            logger.info("ScaleExportServiceRpcImpl -> searchScale,result={}", JSON.toJSONString(jsfResult));
            if (jsfResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                throw new RuntimeException("接口请求异常");
            }
            return jsfResult.getData();
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("ScaleExportServiceRpcImpl -> searchScale, scaleSearchParam={}", JSON.toJSONString(scaleSearchParam), t);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    @Override
    public List<ScaleInfoDTO> batchQueryScaleInfo(ScaleInfoParam scaleInfoParam) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.scale.impl.ScaleExportServiceRpcImpl.batchQueryScaleInfo");
        try {
            logger.info("ScaleExportServiceRpcImpl -> batchQueryScaleInfo,param, scaleSearchParam={}", JSON.toJSONString(scaleInfoParam));
            JsfResult<List<ScaleInfoDTO>> jsfResult = scaleExportService.batchQueryScaleInfo(scaleInfoParam);
            logger.info("ScaleExportServiceRpcImpl -> batchQueryScaleInfo,result={}", JSON.toJSONString(jsfResult));
            if (jsfResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                throw new RuntimeException("接口请求异常");
            }
            return jsfResult.getData();
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("ScaleExportServiceRpcImpl -> batchQueryScaleInfo, scaleSearchParam={}", JSON.toJSONString(scaleInfoParam), t);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }
}
