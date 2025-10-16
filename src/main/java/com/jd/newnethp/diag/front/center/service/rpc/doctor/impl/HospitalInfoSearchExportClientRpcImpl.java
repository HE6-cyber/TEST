package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;

import com.google.common.collect.Maps;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.SetUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.tag.HospitalTagDTO;
import com.jdh.nethp.doctor.base.client.param.hospital.HospitalInfoBaseQueryClientParam;
import com.jdh.nethp.doctor.base.client.param.hospital.HospitalInfoListQueryClientParam;
import com.jdh.nethp.doctor.base.client.param.hospital.tag.HospitalTagQueryParam;
import com.jdh.nethp.doctor.base.client.service.hospital.HospitalInfoSearchExportClient;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 查询医院信息
 * author zhangshaodi
 *
 * @date 2022/9/22 20:44
 */
@Service
public class HospitalInfoSearchExportClientRpcImpl implements HospitalInfoSearchExportClientRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    /**
     * 医院信息查询服务
     */
    @Resource
    private HospitalInfoSearchExportClient hospitalInfoSearchExportClient;

    @Override
    @JProfiler(jKey = "rpc.doctor.hospitalInfoSearchExportClient.queryHospitalInfoListFromEs", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<HospitalDetailInfoClientDTO> queryHospitalInfoListFromEs(HospitalInfoListQueryClientParam param) {

        try {
            logger.info("HospitalInfoSearchExportClientRpcImpl queryHospitalInfoListFromEs param={}", JsonUtil.toJSONString(param));
            JsfResult<Pagination<HospitalDetailInfoClientDTO>> hospitalInfoJfsResult = hospitalInfoSearchExportClient.queryHospitalInfoListFromEs(param, RxClientUtil.getNhpClientInfo());
            logger.info("HospitalInfoSearchExportClientRpcImpl queryHospitalInfoListFromEs hospitalInfoJfsResult={}", JsonUtil.toJSONString(hospitalInfoJfsResult));
            if (hospitalInfoJfsResult != null && BusinessErrorCode.SUCCESS.getCode().equals(hospitalInfoJfsResult.getCode()) && hospitalInfoJfsResult.getData() != null) {
                List<HospitalDetailInfoClientDTO> hospitalDetailInfoClientDTOList = hospitalInfoJfsResult.getData().getData();
                logger.info("HospitalInfoSearchExportClientRpcImpl queryHospitalInfoListFromEs hospitalDetailInfoClientDTOList={}", JsonUtil.toJSONString(hospitalDetailInfoClientDTOList));
                if (CollectionUtil.isNotEmpty(hospitalDetailInfoClientDTOList) && hospitalDetailInfoClientDTOList.size() > 0) {
                    return hospitalDetailInfoClientDTOList;
                }
            }
        }catch (Exception e){
            logger.error("HospitalInfoSearchExportClientRpcImpl queryHospitalInfoListFromEs e");
            Profiler.businessAlarm(UmpCustomKeyConstant.UMP_CUSTOM_QUERY_HOSPITAL_INFO_LIST_FROM_ES,
                    String.format("医院信息查询服务信息出错。logid=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.HOSPITAL_INFO_SEARCH_QUERY_HOSPITAL_DETAIL_BY_HOSPITAL_ID_UMP, mState = {JProEnum.TP, JProEnum.FunctionError})
    public HospitalDetailInfoClientDTO queryHospitalDetailByHospitalId (HospitalInfoBaseQueryClientParam param) {
        logger.info("HospitalInfoSearchExportClientRpcImpl->queryHospitalDetailByHospitalId param={}", JsonUtil.toJSONString(param));
        try {
            JsfResult<HospitalDetailInfoClientDTO> result = hospitalInfoSearchExportClient.queryHospitalDetailByHospitalId(param, RxClientUtil.getNhpClientInfo());
            logger.info("HospitalInfoSearchExportClientRpcImpl->queryHospitalDetailByHospitalId result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("HospitalInfoSearchExportClientRpcImpl->queryHospitalDetailByHospitalId error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_HOSPITAL_INFO_SEARCH_QUERY_HOSPITAL_DETAIL_BY_HOSPITAL_ID,
                    String.format("根据医院Id查询医院的详情RPC异常 logid=%s", MDC.get(SystemConstant.RX_LOGID)));
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.doctor.hospitalInfoSearchExportClient.queryHospitalTagList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<HospitalTagDTO> queryHospitalTagList(HospitalTagQueryParam param) {
        logger.info("HospitalInfoSearchExportClientRpcImpl->queryHospitalTagList param={}", JsonUtil.toJSONString(param));
        try {
            if (param == null || param.getHospitalId() == null || param.getTagType() == null || StringUtil.isBlank(param.getRelationId())){
                return null;
            }
            JsfResult<List<HospitalTagDTO>> result = hospitalInfoSearchExportClient.queryHospitalTagList(param, RxClientUtil.getNhpClientInfo());
            logger.info("HospitalInfoSearchExportClientRpcImpl->queryHospitalTagList result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("HospitalInfoSearchExportClientRpcImpl queryHospitalTagList error=",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR,
                    String.format("医院标签查询服务信息出错。logid=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.doctor.hospitalInfoSearchExportClient.queryHospitalDetailList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<HospitalDetailInfoClientDTO> queryHospitalDetailList(HospitalInfoBaseQueryClientParam param) {
        logger.info("HospitalInfoSearchExportClientRpcImpl->queryHospitalDetailList param={}", JsonUtil.toJSONString(param));
        try {
            if (param == null || (CollectionUtil.isEmpty(param.getHospitalIdList()) && Objects.isNull(param.getHospitalId()))){
                return null;
            }
            if (Objects.isNull(param.getHospitalIdList())) {
                param.setHospitalIdList(new HashSet<>());
            }
            if (Objects.nonNull(param.getHospitalId())) {
                param.getHospitalIdList().add(param.getHospitalId());
            }
            List<HospitalDetailInfoClientDTO> list = null;
            if (param.getHospitalIdList().size() > 50) {
                // 暂存一下
                List<Set<Long>> partition = SetUtil.partition(param.getHospitalIdList(), 50);
                for (Set<Long> hospitalIdSet : partition) {
                    param.setHospitalIdList(hospitalIdSet);
                    JsfResult<List<HospitalDetailInfoClientDTO>> result = hospitalInfoSearchExportClient.queryHospitalDetailList(param, RxClientUtil.getNhpClientInfo());
                    logger.info("HospitalInfoSearchExportClientRpcImpl->queryHospitalDetailList,result-for={}", JsonUtil.toJSONString(result));
                    if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                        if (Objects.isNull(list)) {
                            list = new ArrayList<>();
                        }
                        list.addAll(result.getData());
                    }
                }
            } else {
                JsfResult<List<HospitalDetailInfoClientDTO>> result = hospitalInfoSearchExportClient.queryHospitalDetailList(param, RxClientUtil.getNhpClientInfo());
                logger.info("HospitalInfoSearchExportClientRpcImpl->queryHospitalDetailList,result={}", JsonUtil.toJSONString(result));
                if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                    list = result.getData();
                }
            }
            return list;
        } catch (Exception e) {
            logger.error("HospitalInfoSearchExportClientRpcImpl queryHospitalDetailList error=",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR,
                    String.format("批量查询医院信息出错。logid=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.doctor.hospitalInfoSearchExportClient.queryHospitalDescOne", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<Long, String> queryHospitalDescOne(Set<Long> hospitalIdSet) {
        HospitalInfoBaseQueryClientParam param = new HospitalInfoBaseQueryClientParam();
        param.setHospitalIdList(hospitalIdSet);
        List<HospitalDetailInfoClientDTO> list = queryHospitalDetailList(param);
        Map<Long, String> map = new HashMap<>();
        if (CollectionUtil.isNotEmpty(list)) {
            for (HospitalDetailInfoClientDTO dto : list) {
                String hospitalDesc = dto.getHospitalDesc();
                if (StringUtil.isBlank(hospitalDesc)) {
                    map.put(dto.getHospitalId(), null);
                    continue;
                }
                String[] split = hospitalDesc.split(",");
                map.put(dto.getHospitalId(), split[0]);
            }
        }
        logger.info("HospitalInfoSearchExportClientRpcImpl->queryHospitalDescOne->map:{}", JsonUtil.toJSONString(map));
        return map;
    }
}
