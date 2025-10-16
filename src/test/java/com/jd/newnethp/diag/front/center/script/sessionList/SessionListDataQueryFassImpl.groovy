package com.jd.newnethp.diag.front.center.script.sessionList

import com.alibaba.fastjson.JSONObject
import com.alibaba.fastjson.TypeReference
import com.jd.fastjson.JSON
import com.jd.medicine.b2c.base.export.domain.Pagination
import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.DateUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.enums.*
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImDiagQueryExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.member.MemberInfoExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc
import com.jd.newnethp.diag.front.center.service.sessionlist.constants.SessionListConstants
import com.jd.newnethp.diag.front.center.service.sessionlist.constants.SessionListDuccConstants
import com.jd.newnethp.diag.front.center.service.sessionlist.constants.SessionListUmpKeyConstants
import com.jd.newnethp.diag.front.center.service.sessionlist.dto.SessionInfoDTO
import com.jd.newnethp.diag.front.center.service.sessionlist.dto.SessionListRequestParam
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoQueryDTO
import com.jd.newnethp.in.diag.export.im.dto.CurrentContentDTO
import com.jd.newnethp.in.diag.export.im.dto.CurrentParamLimitDTO
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO
import com.jd.ump.profiler.CallerInfo
import com.jd.ump.profiler.proxy.Profiler
import org.apache.commons.collections.MapUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired

/**
 * 会话列表数据查询
 * @author chenweixu3
 * @date 2023/5/11 5:50 PM
 **/
class SessionListDataQueryFassImpl extends SingletonScript {

    private final Logger log = LoggerFactory.getLogger(getClass());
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
    @Autowired
    private ImMessageExportRpc imMessageExportRpc;

    @Override
    Object run(Binding binding) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("ListDataQuerier.sessionList.SessionListDataQueryFassImpl");
        try {
            BeanConfig beanConfig = (BeanConfig) binding.getVariable("beanConfig");
            ListBaseContext context = (ListBaseContext) binding.getVariable("context");
            log.debug("SessionListDataQueryFassImpl#ListDataQuery -> beanConfig={}, context={}", JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
            SessionListRequestParam requestParam = (SessionListRequestParam) context.getContextParam().get("requestParam");
            // 查询私人医生会话列表
            List<SessionInfoDTO> vipSessionList = queryPrivateDoctorSessionList(requestParam);
            log.debug("SessionListDataQueryFassImpl#ListDataQuery -> vipSessionList={}", JsonUtil.toJSONString(vipSessionList));
            // 查询会话列表
            List<SessionInfoDTO> sessionList = querySessionList(requestParam, vipSessionList);
            log.debug("SessionListDataQueryFassImpl#ListDataQuery -> sessionList={}", JsonUtil.toJSONString(sessionList));
            // 合并结果将查询结果转换后放入上下文
            List<SessionInfoDTO> resultData = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(vipSessionList)) {
                resultData.addAll(vipSessionList);
            }
            if (CollectionUtil.isNotEmpty(sessionList)) {
                resultData.addAll(sessionList);
            }
            putProcessResultData(context, beanConfig.getBeanName(), resultData);
            log.debug("SessionListDataQueryFassImpl#ListDataQuery -> resultData={}", JsonUtil.toJSONString(resultData));
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            throw t;
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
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
        List<MemberInfoDTO> resultMemberInfoDTOList =  new ArrayList<>();
//        Map<String, List<MemberInfoDTO>> beneficialMemberInfoDTOMap = new HashMap<>();
        for (MemberInfoDTO memberInfoVO : memberInfoDTOList) {
            // 私人医生
            if (Objects.equals(memberInfoVO.getMemberType(), 2) || Objects.equals(memberInfoVO.getMemberType(), 4)) {
                resultMemberInfoDTOList.add(memberInfoVO);
            }
            // 权益私人医生
//            if (Objects.equals(memberInfoVO.getMemberType(), 4)) {
//                String mapKey = memberInfoVO.getPatientId() + "_" + memberInfoVO.getDoctorPin();
//                if (beneficialMemberInfoDTOMap.containsKey(mapKey)) {
//                    List<MemberInfoDTO> beneficialMemberInfoList = beneficialMemberInfoDTOMap.get(mapKey);
//                    beneficialMemberInfoList.add(memberInfoVO);
//                    beneficialMemberInfoDTOMap.put(mapKey, beneficialMemberInfoList);
//                } else {
//                    List<MemberInfoDTO> beneficialMemberInfoList = new ArrayList<>();
//                    beneficialMemberInfoList.add(memberInfoVO);
//                    beneficialMemberInfoDTOMap.put(mapKey, beneficialMemberInfoList);
//                }
//            }
        }
//        // 权益私人医生数据合并（以pid&dpin为基准合并数据）
//        if (MapUtil.isNotEmpty(beneficialMemberInfoDTOMap)) {
//            for (List<MemberInfoDTO> memberInfoList : beneficialMemberInfoDTOMap.values()) {
//                // 有效性为：系统当前时间在生效数据中最小开始时间和最大结束时间之间
//                Date now = new Date();
//                Date minStart = memberInfoList.stream().map(MemberInfoDTO::getMemberStartTime).min(Comparator.naturalOrder()).get();
//                Date maxEnd = memberInfoList.stream().map(MemberInfoDTO::getMemberEndTime).max(Comparator.naturalOrder()).get();
//                if (now.before(minStart) || now.after(maxEnd)) {
//                    continue;
//                }
//                // 返回的diagId为：当前生效中的权益私人医生问诊单
//                for (MemberInfoDTO memberInfoDTO : memberInfoList) {
//                    if (now.after(memberInfoDTO.getMemberStartTime()) && now.before(memberInfoDTO.getMemberEndTime())) {
//                        // 重新赋值开始结束时间：以生效数据中最小开始时间到最大结束时间展示
//                        memberInfoDTO.setMemberStartTime(minStart);
//                        memberInfoDTO.setMemberEndTime(maxEnd);
//                        resultMemberInfoDTOList.add(memberInfoDTO);
//                        break;
//                    }
//                }
//            }
//
//        }
        // 补全相关信息构建SessionInfoDTO
        List<SessionInfoDTO> vipSessionInfoList = buildVipSessionInfo(requestParam, resultMemberInfoDTOList);
        fillDataFromDiagInfo(vipSessionInfoList);
        // 私人医生会话列表数据过滤（按请求页数和商户id-逻辑迁移自患者中心）
        filterVipSessionByPageNum(requestParam, vipSessionInfoList);
        // 将会员信息按创建时间倒序排序
        vipSessionInfoList.sort(new Comparator<SessionInfoDTO>() {
            @Override
            public int compare(SessionInfoDTO s1, SessionInfoDTO s2) {
                return s2.getPayTime() <=> s1.getPayTime();
            }
        });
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
            JSONObject tenantTypeModel = getTenantTypeMappingByTenantId(requestParam.getTenantType());
            if (Objects.nonNull(tenantTypeModel) && Objects.nonNull(tenantTypeModel.getLong("venderId")) && !Objects.equals(tenantTypeModel.getLong("venderId"), next.getVenderId())) {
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
    private JSONObject getTenantTypeMappingByTenantId(String tenantId) {
        JSONObject tenantTypeModel = null;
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
                    tenantTypeModel = JsonUtil.parseObject(tenantObj.toString());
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
        CurrentParamLimitDTO paramLimitDTO = new CurrentParamLimitDTO();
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
        List<SessionInfoDTO> currentSessionList = buildSessionInfo(currentContentDTOList);
        fillDataFromDiagInfo(currentSessionList);
        return currentSessionList;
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
        try {
            for(CurrentContentDTO cur : currentContentDTOList){
                if(StringUtil.isBlank(cur.getDpin()) && cur.getCurrentTime() != null && cur.getCurrentTime() > 1708571714419L){
                    Profiler.businessAlarm("sessionList_dpin_isNull", "消息中dpin为空,mid：" + cur.getSid() + ",消息体：" + cur.getMid());
                }
            }
        } catch (Throwable e) {
            log.error("SessionListDataQueryFassImpl->filterCurrentContentDTOList,error", e);
        }
        currentContentDTOList.removeIf(next -> Objects.isNull(next) || Objects.isNull(next.getRelationId()) || StringUtil.isEmpty(next.getDpin()));
        // 排除私人医生
        if (CollectionUtil.isEmpty(vipSessionList)) {
            return;
        }
        Map<String, Integer> vipSessionMap = new HashMap<>();
        int dataIndex = 0;
        for (SessionInfoDTO item : vipSessionList) {
            if (StringUtil.isNotBlank(item.getSid())) {
                vipSessionMap.put(item.getSid(), dataIndex);
            }
            dataIndex++;
        }
        Iterator<CurrentContentDTO> iterator = currentContentDTOList.iterator();
        while (iterator.hasNext()) {
            CurrentContentDTO next = iterator.next();
            Integer index = vipSessionMap.get(next.getSid());
            if (Objects.nonNull(index)) {
                SessionInfoDTO vipSession = vipSessionList.get(index);
                if (Objects.nonNull(vipSession)) {
                    // 补未读数量
                    vipSession.setUnReadNum(Objects.nonNull(next.getUnReadNum()) ? next.getUnReadNum() : 0L);
                    vipSession.setLastChatTime(next.getCurrentTime());
                    iterator.remove();
                }
            }

        }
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
            if (Objects.nonNull(item.getDiagId())) {
                diagIdSet.add(item.getDiagId());
            }
        });
        if (CollectionUtil.isEmpty(diagIdSet)) {
            return;
        }
        Map<Long, QueryDiagListDTO> diagListDTOMap = null;
        try {
            diagListDTOMap = batchQueryDiagInfo(diagIdSet);
        } catch (Exception e) {
            log.error("SessionListDataQueryFassImpl#fillDataFromDiagInfo -> batchQueryDiagInfo has error", e);
            Profiler.businessAlarm(SessionListUmpKeyConstants.SESSION_LIST_QUERY_DIAG_INFO_ERROR, "SessionListDataQueryFassImpl查询问诊单信息失败,logId=" + MDC.get(SystemConstant.RX_LOGID));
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
            sessionInfoDTO.setPatientId(Objects.nonNull(diagInfo.getPatientId()) ? diagInfo.getPatientId().toString() : "");
            sessionInfoDTO.setPatientName(diagInfo.getPatientName());
            sessionInfoDTO.setCancelStatus(diagInfo.getCancelStatus());
            try {
                String payTime = diagInfo.getPayTime();
                if (StringUtil.isNotBlank(payTime)) {
                    Date payTimeDate = DateUtil.parseDateWithPatterns(payTime, "yyyy-MM-dd HH:mm:ss");
                    sessionInfoDTO.setPayTime(Objects.nonNull(payTimeDate) ? payTimeDate.getTime() : null);
                }
            } catch (Exception e) {
                log.error("SessionListDataQueryFassImpl#fillDataFromDiagInfo -> parse payTime has error", e);
            }
            sessionInfoDTO.setVenderId(diagInfo.getVenderId());
            sessionInfoDTO.setTenantType(diagInfo.getTenantType());
            // 未兼容置顶私人医生卡片展示未读数
            Long relationId = StringUtil.isNotBlank(sessionInfoDTO.getRelationId()) ? Long.valueOf(sessionInfoDTO.getRelationId()) : null;
            try {
                String sid = null;
                InnerBusinessData innerBusinessData = diagInfo.getInnerBusinessDataInfo();
                if (Objects.nonNull(innerBusinessData)) {
                    sid = StringUtil.isNotBlank(sessionInfoDTO.getSid()) ? sessionInfoDTO.getSid() : StringUtil.isNotBlank(innerBusinessData.getSid()) ? innerBusinessData.getSid() : innerBusinessData.getGid();
                }
                if (StringUtil.isNotBlank(sid) && relationId == null) {
                    sessionInfoDTO.setSid(sid);
                    PatientRelationBaseDTO patientRelationBaseDTO = imMessageExportRpc.getPatientRelationBysid(sid);
                    if (Objects.nonNull(patientRelationBaseDTO)) {
                        relationId = patientRelationBaseDTO.getRelationId();
                    }
                }
            } catch (Exception e) {
                log.error("SessionListDataQueryFassImpl#fillDataFromDiagInfo -> query relationId has error", e);
            }
            if (Objects.nonNull(relationId)) {
                sessionInfoDTO.setRelationId(relationId + "");
            }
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
            log.info("SessionListDataQueryFassImpl#putProcessResultData -> dataList is empty");
            return;
        }
        List<Object> result = new ArrayList<>(sessionInfoDTOList);
        context.putProcessResultData(queryBean, result);
    }

}