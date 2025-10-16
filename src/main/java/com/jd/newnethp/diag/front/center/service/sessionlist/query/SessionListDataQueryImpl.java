package com.jd.newnethp.diag.front.center.service.sessionlist.query;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.TypeReference;
import com.jd.fastjson.JSON;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.modulequery.ListDataQuerier;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImDiagQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.member.MemberInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.sessionlist.constants.SessionListConstants;
import com.jd.newnethp.diag.front.center.service.sessionlist.constants.SessionListDuccConstants;
import com.jd.newnethp.diag.front.center.service.sessionlist.constants.SessionListUmpKeyConstants;
import com.jd.newnethp.diag.front.center.service.sessionlist.dto.SessionInfoDTO;
import com.jd.newnethp.diag.front.center.service.sessionlist.dto.SessionListRequestParam;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoQueryDTO;
import com.jd.newnethp.in.diag.export.im.dto.CurrentContentDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 已迁移至fass ID：SessionListDataQueryFassImpl
 * 会话列表
 * @author chenweixu3
 * @date 2023/4/24 10:13 AM
 **/
@Deprecated
@Slf4j
@Service("sessionListDataQuery")
public class SessionListDataQueryImpl implements ListDataQuerier {

    /**
     * 查询会员信息会员类型集合
     */
    private static final List<Integer> ALLOWED_MEMBER_TYPES = new ArrayList<>();
    /**
     * 查询会员信息额外参数
     */
    private static final Map<String, Object> QUERY_EXTEND_PARAM = new HashMap<>();

    static {
        ALLOWED_MEMBER_TYPES.add(2);
        ALLOWED_MEMBER_TYPES.add(4);
        QUERY_EXTEND_PARAM.put("createdTime", "desc");
    }

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private MemberInfoExportRpc memberInfoExportRpc;
    @Autowired
    private ImDiagQueryExportRpc imDiagQueryExportRpc;
    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    @Override
    @JProfiler(jKey = "ListDataQuerier.sessionList.SessionListDataQueryImpl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void ListDataQuery(BeanConfig beanConfig, ListBaseContext context) {
        log.debug("SessionListDataQueryImpl#ListDataQuery -> beanConfig={}, context={}", JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
        SessionListRequestParam requestParam = (SessionListRequestParam) context.getContextParam().get("requestParam");
        // 查询私人医生会话列表
        List<SessionInfoDTO> vipSessionList = queryPrivateDoctorSessionList(requestParam);
        // 查询会话列表
        List<SessionInfoDTO> sessionList = querySessionList(requestParam, vipSessionList);
        // 合并结果
        List<SessionInfoDTO> resultData = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(vipSessionList)) {
            resultData.addAll(vipSessionList);
        }
        if (CollectionUtil.isNotEmpty(sessionList)) {
            resultData.addAll(sessionList);
        }
        // 根据问诊单信息补全相关数据
        fillDataFromDiagInfo(resultData);
        // 将查询结果转换后放入上下文
        putProcessResultData(context, beanConfig.getBeanName(), resultData);
    }

    /**
     * 查询全部私人医生数据
     */
    private List<SessionInfoDTO> queryPrivateDoctorSessionList(SessionListRequestParam requestParam) {
        MemberInfoQueryDTO memberInfoQueryDTO = new MemberInfoQueryDTO();
        memberInfoQueryDTO.setQueryType(2);
        memberInfoQueryDTO.setPatientPin(requestParam.getUserPin());
        memberInfoQueryDTO.setMemberTypeList(ALLOWED_MEMBER_TYPES);
        memberInfoQueryDTO.setQueryExtendParam(QUERY_EXTEND_PARAM);
        List<MemberInfoDTO> memberInfoDTOList = memberInfoExportRpc.queryMultiDimensionByCondition(memberInfoQueryDTO);
        if (CollectionUtil.isEmpty(memberInfoDTOList)) {
            return null;
        }
        // 查询userPin名下患者列表
        // 过滤掉权益私人医生pid被删除的会员信息
        List<PatientBaseInfoDTO> patientBaseInfoDTOS = patientInfoQueryExportServiceRpc.queryPatientInfoList(requestParam.getUserPin());
        List<Long> userPinPidList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(patientBaseInfoDTOS)) {
            patientBaseInfoDTOS.forEach(item -> {
                userPinPidList.add(item.getPatientId());
            });
        }
        Iterator<MemberInfoDTO> iterator = memberInfoDTOList.iterator();
        while (iterator.hasNext()) {
            MemberInfoDTO memberInfoDTO = iterator.next();
            if (Objects.equals(memberInfoDTO.getMemberType(), 4) && !userPinPidList.contains(memberInfoDTO.getPatientId())) {
                iterator.remove();
            }
        }
        // 将会员信息按创建时间倒序排序
        memberInfoDTOList.sort(new Comparator<MemberInfoDTO>() {
            @Override
            public int compare(MemberInfoDTO m1, MemberInfoDTO m2) {
                return m2.getCreatedTime().compareTo(m1.getCreatedTime());
            }
        });
        List<MemberInfoDTO> resultMemberInfoDTOList =  new ArrayList<>();
        Map<String, List<MemberInfoDTO>> beneficialMemberInfoDTOMap = new HashMap<>();
        for (MemberInfoDTO memberInfoVO : memberInfoDTOList) {
            // 私人医生
            if (Objects.equals(memberInfoVO.getMemberType(), 2)) {
                resultMemberInfoDTOList.add(memberInfoVO);
            }
            // 权益私人医生
            if (Objects.equals(memberInfoVO.getMemberType(), 4)) {
                String mapKey = memberInfoVO.getPatientId() + "_" + memberInfoVO.getDoctorPin();
                if (beneficialMemberInfoDTOMap.containsKey(mapKey)) {
                    List<MemberInfoDTO> beneficialMemberInfoList = beneficialMemberInfoDTOMap.get(mapKey);
                    beneficialMemberInfoList.add(memberInfoVO);
                    beneficialMemberInfoDTOMap.put(mapKey, beneficialMemberInfoList);
                } else {
                    List<MemberInfoDTO> beneficialMemberInfoList = new ArrayList<>();
                    beneficialMemberInfoList.add(memberInfoVO);
                    beneficialMemberInfoDTOMap.put(mapKey, beneficialMemberInfoList);
                }
            }
        }
        // 权益私人医生数据合并（以pid&dpin为基准合并数据）
        if (MapUtil.isNotEmpty(beneficialMemberInfoDTOMap)) {
            for (List<MemberInfoDTO> memberInfoList : beneficialMemberInfoDTOMap.values()) {
                // 有效性为：系统当前时间在生效数据中最小开始时间和最大结束时间之间
                Date now = new Date();
                Date minStart = memberInfoList.stream().map(MemberInfoDTO::getMemberStartTime).min(Comparator.naturalOrder()).get();
                Date maxEnd = memberInfoList.stream().map(MemberInfoDTO::getMemberEndTime).max(Comparator.naturalOrder()).get();
                if (now.before(minStart) || now.after(maxEnd)) {
                    continue;
                }
                // 返回的diagId为：当前生效中的权益私人医生问诊单
                for (MemberInfoDTO memberInfoDTO : memberInfoList) {
                    if (now.after(memberInfoDTO.getMemberStartTime()) && now.before(memberInfoDTO.getMemberEndTime())) {
                        // 重新赋值开始结束时间：以生效数据中最小开始时间到最大结束时间展示
                        memberInfoDTO.setMemberStartTime(minStart);
                        memberInfoDTO.setMemberEndTime(maxEnd);
                        resultMemberInfoDTOList.add(memberInfoDTO);
                        break;
                    }
                }
            }

        }
        // 补全相关信息构建SessionInfoDTO
        List<SessionInfoDTO> vipSessionInfoList = buildVipSessionInfo(requestParam, resultMemberInfoDTOList);
        // 私人医生会话列表数据过滤（按请求页数和商户id-逻辑迁移自患者中心）
        filterVipSessionByPageNum(requestParam, vipSessionInfoList);
        return vipSessionInfoList;
    }

    /**
     * 构建私人医生会话信息
     */
    private List<SessionInfoDTO> buildVipSessionInfo(SessionListRequestParam requestParam, List<MemberInfoDTO> memberInfoDTOList) {
        List<SessionInfoDTO> vipSessionInfoList = new ArrayList<>();
        if (CollectionUtil.isEmpty(memberInfoDTOList)) {
            return vipSessionInfoList;
        }
        for (MemberInfoDTO memberInfoDTO : memberInfoDTOList) {
            SessionInfoDTO sessionInfoDTO = new SessionInfoDTO();
            sessionInfoDTO.setDataType(1);
            sessionInfoDTO.setDiagId(memberInfoDTO.getDiagId());
            sessionInfoDTO.setPatientId(Objects.nonNull(memberInfoDTO.getPatientId()) ? memberInfoDTO.getPatientId().toString() : null);
            sessionInfoDTO.setDoctorPin(memberInfoDTO.getDoctorPin());
            sessionInfoDTO.setExpireTime(memberInfoDTO.getMemberEndTime().getTime());
            sessionInfoDTO.setDiagLimitTimes(memberInfoDTO.getMemberEndTime().getTime() - System.currentTimeMillis());
            sessionInfoDTO.setStatus(memberInfoDTO.getStatus());
            vipSessionInfoList.add(sessionInfoDTO);
        }
        return vipSessionInfoList;
    }

    /**
     * 按请求页数和商户id过滤私人医生数据
     */
    private void filterVipSessionByPageNum(SessionListRequestParam requestParam, List<SessionInfoDTO> vipSessionInfoList) {
        if (CollectionUtil.isEmpty(vipSessionInfoList)) {
            return;
        }

        Iterator<SessionInfoDTO> venderIdIterator = vipSessionInfoList.iterator();
        while (venderIdIterator.hasNext()) {
            SessionInfoDTO next = venderIdIterator.next();
            TenantTypeModel tenantTypeModel = getTenantTypeMappingByTenantId(requestParam.getTenantType());
            if (Objects.nonNull(tenantTypeModel) && Objects.nonNull(tenantTypeModel.getVenderId()) && !Objects.equals(tenantTypeModel.getVenderId(), next.getVenderId())) {
                venderIdIterator.remove();
            }
        }

        Integer pageNum = requestParam.getPageNum();
        Integer pageSize = Objects.isNull(requestParam.getPageSize()) ? SessionListConstants.DEFAULT_SESSION_LIST_PAGE_SIZE : requestParam.getPageSize();
        // 计算开始结束位置(第一页从0开始)
        int startNum = pageNum * pageSize;
        int endNum = ((pageNum + 1) * pageSize) - 1;
        Iterator<SessionInfoDTO> indexIterator = vipSessionInfoList.iterator();
        int index = 0;
        while (indexIterator.hasNext()) {
            indexIterator.next();
            if (index < startNum) {
                indexIterator.remove();
            }
            if (index > endNum) {
                indexIterator.remove();
            }
            index++;
        }
    }

    /**
     * 迁移自患者中心
     */
    private TenantTypeModel getTenantTypeMappingByTenantId(String tenantId) {
        TenantTypeModel tenantTypeModel=null;
        try {
            String tenantTypeMapping = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, SessionListDuccConstants.TENANT_TYPE_MAPPING_KEY, "");
            if (!StringUtil.isBlank(tenantTypeMapping)) {
                Map tenantTypeMap = JsonUtil.parseObject(tenantTypeMapping, new TypeReference<Map>(){});
                log.info("tenantTypeMap val={}",JsonUtil.toJSONString(tenantTypeMap));
                if (MapUtils.isEmpty(tenantTypeMap)) {
                    return null;
                }
                Object tenantObj = tenantTypeMap.get(tenantId);
                log.info("find tenantInfo val={}", JSON.toJSONString(tenantObj));
                if (tenantObj!=null) {
                    tenantTypeModel=JsonUtil.parseObject(tenantObj.toString(), TenantTypeModel.class);
                    log.info("find object value={}",JsonUtil.toJSONString(tenantTypeModel));
                }
            }
        } catch (Exception e) {
            log.info("获取标签异常.....",e);
        }
        return tenantTypeModel;
    }

    /**
     * 按分页数据查询会话列表
     */
    private List<SessionInfoDTO> querySessionList(SessionListRequestParam requestParam, List<SessionInfoDTO> vipSessionList) {
        int vipNum = CollectionUtil.isNotEmpty(vipSessionList) ? vipSessionList.size() : 0;
        Integer pageSize = Objects.isNull(requestParam.getPageSize()) ? SessionListConstants.DEFAULT_SESSION_LIST_PAGE_SIZE : requestParam.getPageSize();
        if (vipNum >= pageSize) {
            return null;
        }
        Integer pageNum = requestParam.getPageNum();
        String userPin = requestParam.getUserPin();
        String tenantType = requestParam.getTenantType();
        List<String> tenantTypeList = getTenantTypeList(tenantType);
        // 计算开始结束位置(第一页从0开始)
        int startNum = pageNum * pageSize;
        int endNum = ((pageNum + 1) * pageSize) - 1;
        com.jd.newnethp.in.diag.export.im.dto.CurrentParamLimitDTO paramLimitDTO = new com.jd.newnethp.in.diag.export.im.dto.CurrentParamLimitDTO();
        paramLimitDTO.setApp(SessionListConstants.QUERY_SESSION_CONTENT_TO_PATIENT);
        paramLimitDTO.setStartNum(startNum);
        paramLimitDTO.setEndNum(endNum);
        paramLimitDTO.setPin(userPin);
        paramLimitDTO.setTenantTypes(new ArrayList<>(tenantTypeList));
        List<CurrentContentDTO> currentContentDTOList = imDiagQueryExportRpc.queryCurrentSessionList(paramLimitDTO);
        if (CollectionUtil.isEmpty(currentContentDTOList)) {
            return null;
        }
        // 会话列表数据过滤（移除置顶的私人医生会话）
        filterCurrentContentDTOList(currentContentDTOList, vipSessionList);
        // 补全相关信息构建SessionInfoDTO
        return buildSessionInfo(currentContentDTOList);
    }

    /**
     * 迁移自患者中心
     */
    private List<String> getTenantTypeList(String tenantType) {
        List<String> tenantTypeList = new ArrayList<>();
        String tenantTypeMapping = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, SessionListDuccConstants.TENANT_TYPE_MAPPING, "");
        log.info("tenantIdStr val={}",tenantTypeMapping);
        Map tenantMap = JsonUtil.parseObject(tenantTypeMapping, Map.class);
        log.info("tenantMap val={},tenantType val={}", com.alibaba.fastjson.JSON.toJSONString(tenantMap),tenantType);
        if (!tenantMap.containsKey(tenantType)) {
            return Collections.singletonList(tenantType);
        }
        Object tenantIdsStr = tenantMap.get(tenantType);
        if (tenantIdsStr != null) {
            String[] splitTenant = tenantIdsStr.toString().split(",");
            tenantTypeList.addAll(Arrays.asList(splitTenant));
        }
        return tenantTypeList;
    }

    /**
     * 过滤会话列表数据
     */
    private void filterCurrentContentDTOList(List<CurrentContentDTO> currentContentDTOList, List<SessionInfoDTO> vipSessionList) {
        // 基本数据缺失过滤
        if (CollectionUtil.isEmpty(currentContentDTOList)) {
            return;
        }
        currentContentDTOList.removeIf(next -> Objects.isNull(next) || Objects.isNull(next.getRelationId()) || StringUtil.isEmpty(next.getDpin()));
        // 排除私人医生
        if (CollectionUtil.isEmpty(vipSessionList)) {
            return;
        }
        Map<String, Integer> vipSessionMap = new HashMap<>();
        int dataIndex = 0;
        for (SessionInfoDTO item : vipSessionList) {
            vipSessionMap.put(
                    getVipMapKey(
                            Objects.isNull(item.getVenderId()) ? VenderIdEnum.JINGDONG.getId() : item.getVenderId(),
                            item.getPatientId(),
                            item.getDoctorPin(),
                            item.getDiagId()
                    ),
                    dataIndex
            );
            dataIndex++;
        }
        Iterator<CurrentContentDTO> iterator = currentContentDTOList.iterator();
        while (iterator.hasNext()) {
            CurrentContentDTO next = iterator.next();
            SessionInfoDTO vipSession = vipSessionList.get(
                    vipSessionMap.get(
                            getVipMapKey(
                                    Objects.isNull(next.getVenderId()) ? VenderIdEnum.JINGDONG.getId() : next.getVenderId(),
                                    next.getPid(),
                                    next.getDpin(),
                                    next.getDiagId()
                            )
                    )
            );
            if (Objects.nonNull(vipSession)) {
                // 补未读数量
                vipSession.setUnReadNum(Objects.nonNull(next.getUnReadNum()) ? next.getUnReadNum() : 0L);
                vipSession.setLastChatTime(next.getCurrentTime());
                iterator.remove();
            }
        }
    }

    /**
     * 拼接mapKey
     */
    private String getVipMapKey(Long venderId, String pid, String dpin, Long diagId) {
        return venderId + pid + dpin + diagId;
    }

    /**
     * 构建会话信息
     */
    private List<SessionInfoDTO> buildSessionInfo(List<CurrentContentDTO> currentContentDTOList) {
        List<SessionInfoDTO> sessionDTOList = new ArrayList<>();
        if (CollectionUtil.isEmpty(currentContentDTOList)) {
            return sessionDTOList;
        }
        for (CurrentContentDTO currentContentDTO : currentContentDTOList) {
            SessionInfoDTO sessionInfoDTO = new SessionInfoDTO();
            sessionInfoDTO.setDataType(2);
            sessionInfoDTO.setPatientId(currentContentDTO.getPid());
            sessionInfoDTO.setPatientName(currentContentDTO.getPatientName());
            sessionInfoDTO.setLastChatTime(currentContentDTO.getCurrentTime());
            sessionInfoDTO.setRolePrefix(currentContentDTO.getPrefix());
            sessionInfoDTO.setLastContent(currentContentDTO.getCurrentContent());
            sessionInfoDTO.setSid(currentContentDTO.getSid());
            sessionInfoDTO.setRelationId(currentContentDTO.getRelationId().toString());
            sessionInfoDTO.setVenderId(Objects.nonNull(currentContentDTO.getVenderId()) ? currentContentDTO.getVenderId() : VenderIdEnum.JINGDONG.getId());
            sessionInfoDTO.setTenantType(Objects.nonNull(currentContentDTO.getTenantType()) ? currentContentDTO.getTenantType() : TenantTypeEnum.JD_JD.getCode());
            sessionInfoDTO.setUnReadNum(currentContentDTO.getUnReadNum());
            sessionInfoDTO.setDiagId(currentContentDTO.getDiagId());
            sessionInfoDTO.setDoctorName(currentContentDTO.getDoctorName());
            sessionInfoDTO.setHospital(currentContentDTO.getHospital());
            sessionInfoDTO.setDepartment(currentContentDTO.getDepartment());
            sessionInfoDTO.setDoctorPin(currentContentDTO.getDpin());
            sessionInfoDTO.setSidStyle(currentContentDTO.getSidStyle());
            sessionInfoDTO.setDiagType(currentContentDTO.getDiagType());
            sessionInfoDTO.setTeamId(currentContentDTO.getTeamId());
            sessionInfoDTO.setDiagDeadLine(currentContentDTO.getDiagDeadLine());
            sessionInfoDTO.setBeneficialId(currentContentDTO.getBeneficialId());
            sessionInfoDTO.setBeneficialName(currentContentDTO.getBeneficialName());
            sessionInfoDTO.setPackageName(currentContentDTO.getPackageName());
            sessionInfoDTO.setDoctorPortrait(currentContentDTO.getDoctorPortrait());
            sessionDTOList.add(sessionInfoDTO);
        }
        return sessionDTOList;
    }

    /**
     * 根据查询问诊单数据补全相关数据
     */
    private void fillDataFromDiagInfo(List<SessionInfoDTO> sessionInfoDTOList) {
        if (CollectionUtil.isEmpty(sessionInfoDTOList)) {
            return;
        }
        Set<Long> diagIdSet = new HashSet<>();
        sessionInfoDTOList.forEach(item -> {
            diagIdSet.add(item.getDiagId());
        });
        if (CollectionUtil.isEmpty(diagIdSet)) {
            return;
        }
        Map<Long, QueryDiagListDTO> diagListDTOMap = null;
        try {
            diagListDTOMap = batchQueryDiagInfo(diagIdSet);
        } catch (Exception e) {
            log.error("SessionListDataQueryImpl#fillDataFromDiagInfo -> batchQueryDiagInfo has error", e);
            Profiler.businessAlarm(SessionListUmpKeyConstants.SESSION_LIST_QUERY_DIAG_INFO_ERROR, "SessionListDataQueryImpl查询问诊单信息失败,logId=" + MDC.get(SystemConstant.RX_LOGID));
        }
        if (MapUtils.isEmpty(diagListDTOMap)) {
            return;
        }
        for (SessionInfoDTO sessionInfoDTO : sessionInfoDTOList) {
            if (!diagListDTOMap.containsKey(sessionInfoDTO.getDiagId())) {
                continue;
            }
            QueryDiagListDTO diagInfo = diagListDTOMap.get(sessionInfoDTO.getDiagId());
            sessionInfoDTO.setDoctorId(Objects.nonNull(diagInfo.getReceptionDoctorId()) ? diagInfo.getReceptionDoctorId() : diagInfo.getDoctorId());
            sessionInfoDTO.setPatientName(diagInfo.getPatientName());
            sessionInfoDTO.setCancelStatus(diagInfo.getCancelStatus());
            try {
                String payTime = diagInfo.getPayTime();
                if (StringUtil.isNotBlank(payTime)) {
                    Date payTimeDate = DateUtil.parseDateWithPatterns(payTime, "yyyy-MM-dd HH:mm:ss");
                    sessionInfoDTO.setPayTime(Objects.nonNull(payTimeDate) ? payTimeDate.getTime() : null);
                }
            } catch (Exception e) {
                log.error("SessionListDataQueryImpl#fillDataFromDiagInfo -> parse payTime has error", e);
            }
            sessionInfoDTO.setVenderId(diagInfo.getVenderId());
            sessionInfoDTO.setTenantType(diagInfo.getTenantType());
        }

    }

    /**
     * 批量查询问诊单信息
     */
    private Map<Long, QueryDiagListDTO> batchQueryDiagInfo(Set<Long> diagIdSet) {
        List<Long> diagIdList = new ArrayList<>(diagIdSet);
        QueryEsListParam param = new QueryEsListParam();
        List<QueryDiagListDTO> diagDataList = new ArrayList<>() ;
        if (diagIdList.size() > 100) {
            int pageNum = (int)Math.ceil(diagIdList.size() * 1.0 / 100);
            for (int i = 0; i < pageNum; i++) {
                int count = i + 1;
                int toIndex = count * 2;
                if (count == pageNum) {
                    toIndex = diagIdList.size();
                }
                int fromIndex = i * 2;
                List<Long> diagIds = diagIdList.subList(fromIndex, toIndex);
                param.setPageIndex(1);
                param.setPageSize(100);
                param.setDiagIds(diagIds);
                diagDataList.addAll(queryNethpDiagInfoList(param));
            }
        } else {
            param.setPageIndex(1);
            param.setPageSize(100);
            param.setDiagIds(diagIdList);
            diagDataList.addAll(queryNethpDiagInfoList(param));
        }
        return convertDiagListDTO2Map(diagDataList);
    }

    private Collection<? extends QueryDiagListDTO> queryNethpDiagInfoList(QueryEsListParam param) {
        Pagination<QueryDiagListDTO> queryDiagListDTOPagination = diagInfoQueryExportRpc.queryNethpDiagInfoList(param);
        if (Objects.isNull(queryDiagListDTOPagination) || CollectionUtil.isEmpty(queryDiagListDTOPagination.getData())) {
            return new ArrayList<>();
        }
        return queryDiagListDTOPagination.getData();
    }

    private Map<Long, QueryDiagListDTO> convertDiagListDTO2Map(List<QueryDiagListDTO> diagDataList) {
        Map<Long, QueryDiagListDTO> diagListDTOMap = new HashMap<>();
        for (QueryDiagListDTO diagData : diagDataList) {
            if (diagData.getPlatformDiagId() != null) {
                diagListDTOMap.put(diagData.getPlatformDiagId(), diagData);
            }
        }
        return diagListDTOMap;
    }

    private void putProcessResultData(ListBaseContext context, String queryBean, List<SessionInfoDTO> sessionInfoDTOList) {
        if (CollectionUtil.isEmpty(sessionInfoDTOList)) {
            log.info("SessionListDataQueryImpl#putProcessResultData -> dataList is empty");
            return;
        }
        log.info("SessionListDataQueryImpl#putProcessResultData -> resultData={}", JsonUtil.toJSONString(sessionInfoDTOList));
        List<Object> result = new ArrayList<>(sessionInfoDTOList);
        context.putProcessResultData(queryBean, result);
    }

    /**
     * 详看TenantTypeEnum枚举
     */
    @Data
    class TenantTypeModel {
        /**
         * 租户名称
         */
        private String name;
        /**
         * 租户id
         */
        private Long venderId;
    }

}