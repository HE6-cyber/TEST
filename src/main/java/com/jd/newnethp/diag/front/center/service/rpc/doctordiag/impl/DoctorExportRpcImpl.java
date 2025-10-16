package com.jd.newnethp.diag.front.center.service.rpc.doctordiag.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.doctordiag.DoctorExportRpc;
import com.jd.newnethp.trade.center.identify.export.dto.CriticalDiagInfo;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorDiagParam;
import com.jd.newnethp.trade.center.identify.export.service.DoctorExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Author zhangqi1011
 * @Date 2022/10/26 10:48
 * @PackageName:com.jd.newnethp.diag.front.center.service.rpc.doctordiag.impl
 * @ClassName: DoctorExportRpcImpl
 * @Description: TODO
 * @Version 1.0
 */
@Service
public class DoctorExportRpcImpl implements DoctorExportRpc {


    /**
     * doctorExport 问诊侧，医生问诊相关数据
     */
    @Resource
    private DoctorExport doctorExport;

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(DoctorExportRpcImpl.class);

    /**
     * 获取医生问诊单信息
     *
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.doctordiag.impl.DoctorExportRpcImpl.queryDiagInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<Long, List<CriticalDiagInfo>> queryDiagInfoList(List<Long> doctorIdList, Integer limitCount, Integer latestHourAmount) {
        try {
            logger.info("DoctorExportRpcImpl -> queryDiagInfoList, doctorIdList={}", JSON.toJSONString(doctorIdList));
            QueryDoctorDiagParam queryDoctorDiagParam = new QueryDoctorDiagParam();
            // 查询类型，1：获取最近12小时问诊单信息,2:批量查询
            queryDoctorDiagParam.setType(2);
            Map<String, Object> extraParams = new HashMap<>();
            extraParams.put("limitCount", limitCount);
            extraParams.put("doctorIdList", doctorIdList);
            extraParams.put("latestHourAmount", latestHourAmount == null ? 12 : latestHourAmount);
            queryDoctorDiagParam.setExtraParams(extraParams);
            JsfResult<List<Map<String, Object>>> result = doctorExport.queryDiagInfoList(queryDoctorDiagParam, buildNhpClientInfo());
            logger.info("DoctorExportRpcImpl -> queryDiagInfoList, result={}", JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess() && CollectionUtil.isNotEmpty(result.getData())) {
                Map<Long, List<CriticalDiagInfo>> criticalMap = new HashMap<>();
                Map<String, Object> stringObjectMap = result.getData().get(0);
                if(MapUtils.isNotEmpty(stringObjectMap)){
                    stringObjectMap.forEach((key, value)->{
                        criticalMap.put(Long.valueOf(key), JsonUtil.parseArray(JsonUtil.toJSONString(value), CriticalDiagInfo.class));
                    });
                }
                return criticalMap;
            }
        } catch (Throwable t) {
            logger.error("DoctorExportRpcImpl -> queryDiagInfoList, doctorIdList={}", JSON.toJSONString(doctorIdList), t);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.doctordiag.impl.DoctorExport.queryDiagInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<Long, List<CriticalDiagInfo>> queryDiagInfoList(QueryDoctorDiagParam queryDoctorDiagParam) {
        try {
            logger.info("DoctorExportRpcImpl -> queryDiagInfoList, queryDoctorDiagParam={}", JSON.toJSONString(queryDoctorDiagParam));
            JsfResult<List<Map<String, Object>>> result = doctorExport.queryDiagInfoList(queryDoctorDiagParam, buildNhpClientInfo());
            logger.info("DoctorExportRpcImpl -> queryDiagInfoList -> result={}", JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess() && CollectionUtil.isNotEmpty(result.getData())) {
                Map<Long, List<CriticalDiagInfo>> criticalMap = new HashMap<>();
                List<Map<String, Object>> data = result.getData();
                data.forEach(item -> {
                    if(MapUtils.isNotEmpty(item)){
                        item.forEach((key, value)->{
                            criticalMap.put(Long.valueOf(key), JsonUtil.parseArray(JsonUtil.toJSONString(value), CriticalDiagInfo.class));
                        });
                    }
                });
                return criticalMap;
            }
        } catch (Exception e) {
            logger.error("DoctorExportRpcImpl -> queryDiagInfoList error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMP_CUSTOM_DOCTOR_EXPORT_QUERY_DIAG_INFO_LIST, String.format("获取医生问诊单信息异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }

    public static NhpClientInfo buildNhpClientInfo() {
        NhpClientInfo nhpClientInfo = new NhpClientInfo();
        nhpClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
        nhpClientInfo.setAppCode(FrontConstant.APP_NAME);
        nhpClientInfo.setAppToken(FrontConstant.APP_ID);
        return nhpClientInfo;
    }
}
