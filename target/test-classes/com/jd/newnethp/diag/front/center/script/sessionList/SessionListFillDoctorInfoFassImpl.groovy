package com.jd.newnethp.diag.front.center.script.sessionList

import com.google.common.collect.Sets
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.EncodeUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.RsaUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamPageDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamQueryParam
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.diag.front.center.service.patient.doctorteam.DoctorTeamService
import com.jd.newnethp.diag.front.center.service.rpc.doctor.ActiveDoctorExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorWorkStatusExportServiceRpc
import com.jd.newnethp.diag.front.center.service.sessionlist.constants.SessionListConstants
import com.jd.newnethp.diag.front.center.service.sessionlist.dto.SessionInfoDTO
import com.jd.newnethp.diag.message.center.export.util.DongDongSIdUtil
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagTypeEnum
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.CallerInfo
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorListClientParam
import org.apache.commons.collections.MapUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired

import javax.annotation.Resource
import java.util.stream.Collectors

/**
 * 会话列表-医生信息
 * @author chenweixu3
 * @date 2023/5/11 5:50 PM
 **/
class SessionListFillDoctorInfoFassImpl extends SingletonScript {

    private final Logger log = LoggerFactory.getLogger(getClass());
    
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private DoctorTeamService doctorTeamService;
    @Autowired
    private ActiveDoctorExportRpc activeDoctorExportRpc;
    @Autowired
    private DoctorWorkStatusExportServiceRpc doctorWorkStatusExportServiceRpc;
    @Resource
    private HospitalBaseInfoService hospitalBaseInfoService;

    @Override
    Object run(Binding binding) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("ListDataProcess.sessionList.SessionListFillDoctorInfoFassImpl");
        try {
            String queryBean = (String) binding.getVariable("queryBean");
            BeanConfig beanConfig = (BeanConfig) binding.getVariable("beanConfig");
            ListBaseContext context = (ListBaseContext) binding.getVariable("context");
            log.debug("SessionListFillDoctorInfoFassImpl#process -> queryBean={}, beanConfig={}, context={}", queryBean, JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
            List<SessionInfoDTO> processDataList = (List<SessionInfoDTO>) context.getProcessResultData().get(queryBean);
            if (CollectionUtil.isEmpty(processDataList)) {
                return;
            }
            Map<String, List<Long>> docIdsMap = getDocIdMap(processDataList);
            if (MapUtils.isEmpty(docIdsMap)) {
                return;
            }
            Map<Long, DoctorInfoClientDTO> doctorInfoMap = queryBaseInfoByDocIdsMap(docIdsMap);
            if (MapUtils.isEmpty(doctorInfoMap)) {
                return;
            }
            fillDoctorInfo(processDataList, doctorInfoMap);
            fillDoctorOnLineStatus(processDataList, doctorInfoMap);
            log.debug("SessionListFillDoctorInfoFassImpl#process -> return context={}", JsonUtil.toJSONString(context.getProcessResultData()));
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            throw t;
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    /**
     * 生成按租户分组的医生id集合
     * Map<tenantType, List<doctorId>>
     */
    private Map<String, List<Long>> getDocIdMap(List<SessionInfoDTO> processDataList) {
        Map<String, List<Long>> doctorIdMap = new HashMap<>();
        for (SessionInfoDTO sessionInfoDTO : processDataList) {
            String key = sessionInfoDTO.getTenantType();
            if (doctorIdMap.containsKey(key)) {
                doctorIdMap.get(key).add(sessionInfoDTO.getDoctorId());
            } else {
                List<Long> doctorIdList = new ArrayList<>();
                doctorIdList.add(sessionInfoDTO.getDoctorId());
                doctorIdMap.put(key, doctorIdList);
            }
        }
        return doctorIdMap;
    }

    /**
     * 根据doctorId批量查询医生信息
     */
    public Map<Long, DoctorInfoClientDTO> queryBaseInfoByDocIdsMap(Map<String, List<Long>> docIdsMap) {
        if (MapUtils.isEmpty(docIdsMap)) {
            return null;
        }
        List<DoctorInfoClientDTO> doctorInfoList = new ArrayList<>();
        for (Map.Entry<String, List<Long>> item : docIdsMap.entrySet()) {
            String tenantType = item.getKey();
            List<Long> doctorIds = item.getValue();
            if (CollectionUtil.isEmpty(doctorIds)) {
                continue;
            }
            if (doctorIds.size() > 100) {
                int pageNum = (int) Math.ceil(doctorIds.size() * 1.0 / 100);
                for (int i = 0; i < pageNum; i++) {
                    int count = i + 1;
                    int toIndex = count * 2;
                    if (count == pageNum) {
                        toIndex = doctorIds.size();
                    }
                    int fromIndex = i * 2;
                    List<Long> subDocIds = doctorIds.subList(fromIndex, toIndex);
                    List<DoctorInfoClientDTO> subTenantDoctorInfoList = getDoctorInfoListByDocIds(tenantType, subDocIds);
                    if (CollectionUtil.isNotEmpty(subTenantDoctorInfoList)) {
                        doctorInfoList.addAll(subTenantDoctorInfoList);
                    }
                }
            } else {
                List<DoctorInfoClientDTO> tenantDoctorInfoList = getDoctorInfoListByDocIds(tenantType, doctorIds);
                if (CollectionUtil.isNotEmpty(tenantDoctorInfoList)) {
                    doctorInfoList.addAll(tenantDoctorInfoList);
                }
            }
        }
        if (CollectionUtil.isEmpty(doctorInfoList)) {
            return null;
        }
        Map<Long, DoctorInfoClientDTO> doctorInfoMap = new HashMap<>();
        for (DoctorInfoClientDTO item : doctorInfoList) {
            doctorInfoMap.put(item.getDocId(), item);
        }
        return doctorInfoMap;
    }

    /**
     * 医生信息批量查询
     */
    private List<DoctorInfoClientDTO> getDoctorInfoListByDocIds(String tenantType, List<Long> doctorIdList) {
        if (CollectionUtil.isEmpty(doctorIdList)) {
            return null;
        }
        DoctorListClientParam param = new DoctorListClientParam();
        param.setDoctorIdSet(Sets.newHashSet(doctorIdList));
        param.setTenantId(tenantType);
        param.setPageIndex(1);
        param.setPageSize(100);
        param.setStatus(-1);
        return doctorSearchRpc.queryDoctorInfoByEsParam(param);
    }

    /**
     * 补充医生信息
     */
    private void fillDoctorInfo(List<SessionInfoDTO> sessionInfoList, Map<Long, DoctorInfoClientDTO> doctorInfoMap) {
        if (CollectionUtil.isEmpty(sessionInfoList) || MapUtils.isEmpty(doctorInfoMap)) {
            return;
        }
        // Map<teamId, DoctorTeamPageDTO>
        Map<String, DoctorTeamPageDTO> docTeamInfoCache = new HashMap<>();
        for (SessionInfoDTO item : sessionInfoList) {
            if (Objects.equals(item.getDataType(), 1)) {
                fillVipSessionDoctorInfo(item, doctorInfoMap.get(item.getDoctorId()));
            }
            if (Objects.equals(item.getDataType(), 2)) {
                fillSessionDoctorInfo(item, doctorInfoMap.get(item.getDoctorId()), docTeamInfoCache);
            }
        }
    }

    /**
     * 补全私人医生会话医生信息
     */
    private void fillVipSessionDoctorInfo(SessionInfoDTO vipSession, DoctorInfoClientDTO doctorInfo) {
        if (Objects.isNull(vipSession) || Objects.isNull(doctorInfo)) {
            return;
        }
        vipSession.setHospitalId(doctorInfo.getHospitalId())
        vipSession.setHospital(doctorInfo.getHospitalName());
        vipSession.setDoctorTitle(doctorInfo.getDocTitleName());
        vipSession.setDoctorPortrait(doctorInfo.getDocHeadPic());
        vipSession.setDoctorName(doctorInfo.getDocName());
        vipSession.setDepartment(doctorInfo.getDepartName());
        vipSession.setStatus(doctorInfo.getStatus());
        if (CollectionUtil.isNotEmpty(doctorInfo.getProfessionInfoList()) && doctorInfo.getProfessionInfoList().get(0) != null) {
            vipSession.setProfessionType(doctorInfo.getProfessionInfoList().get(0).getProfessionType());
            vipSession.setProfessionTypeName(doctorInfo.getProfessionInfoList().get(0).getProfessionName());
        }
        try {
            hospitalBaseInfoService.replaceHospital(Arrays.asList(vipSession),Arrays.asList("hospital"),String.valueOf(vipSession.getHospitalId()), SessionInfoDTO.class);
        } catch (Throwable e) {
            logger.info("SessionListFillDoctorInfoFassImpl->fillVipSessionDoctorInfo,error", e);
        }
    }

    /**
     * 补全普通会话医生信息
     */
    private void fillSessionDoctorInfo(SessionInfoDTO session, DoctorInfoClientDTO doctorInfo, Map<String, DoctorTeamPageDTO> docTeamInfoCache) {
        if (Objects.isNull(session) || Objects.isNull(doctorInfo)) {
            return;
        }
        session.setHospitalId(doctorInfo.getHospitalId())
        session.setHospital(doctorInfo.getHospitalName());
        session.setDoctorTitle(doctorInfo.getDocTitleName());
        session.setDoctorPortrait(doctorInfo.getDocHeadPic());
        session.setDoctorName(doctorInfo.getDocName());
        session.setDepartment(doctorInfo.getDepartName());
        session.setStatus(doctorInfo.getStatus());
        if (CollectionUtil.isNotEmpty(doctorInfo.getProfessionInfoList()) && doctorInfo.getProfessionInfoList().get(0) != null) {
            session.setProfessionType(doctorInfo.getProfessionInfoList().get(0).getProfessionType());
            session.setProfessionTypeName(doctorInfo.getProfessionInfoList().get(0).getProfessionName());
        }
        try {
            hospitalBaseInfoService.replaceHospital(Arrays.asList(session),Arrays.asList("hospital"),String.valueOf(session.getHospitalId()), SessionInfoDTO.class);
        } catch (Throwable e) {
            logger.info("SessionListFillDoctorInfoFassImpl->fillVipSessionDoctorInfo,error", e);
        }
        // 判断是否有团队id 如果有就查询，替换医生头像和 名称
        if (StringUtil.isNotBlank(session.getTeamId())) {
            String teamId = session.getTeamId();
            DoctorTeamPageDTO doctorTeamPageDTO = docTeamInfoCache.get(teamId);
            if (doctorTeamPageDTO == null) {
                DoctorTeamQueryParam doctorTeamQueryParam = new DoctorTeamQueryParam();
                doctorTeamQueryParam.setTeamId(Long.parseLong(teamId));
                doctorTeamQueryParam.setHaveMember(false);
                doctorTeamQueryParam.setCreater(true);
                doctorTeamQueryParam.setLeadingExpert(true);
                try {
                    doctorTeamPageDTO = doctorTeamService.getDoctorTeamBaseInfo(doctorTeamQueryParam);
                } catch (Exception e) {
                    log.error("SessionListFillDoctorInfoFassImpl#fillSessionDoctorInfo -> getDoctorTeamBaseInfo has error", e);
                }
            }
            if (doctorTeamPageDTO != null && doctorTeamPageDTO.getDoctorTeamDTO() != null) {
                docTeamInfoCache.put(teamId, doctorTeamPageDTO);
                session.setDoctorPortrait(doctorTeamPageDTO.getDoctorTeamDTO().getTeamLogoPic());
            }
        }
        resetDoctorInfo(session);
    }

    /**
     * 重新设置医生信息
     */
    private void resetDoctorInfo(SessionInfoDTO sessionInfoDTO) {
        Integer diagType = sessionInfoDTO.getDiagType();
        Integer sidStyle = sessionInfoDTO.getSidStyle();
        if (DiagTypeEnum.IMAGE_TEXT_FDOCTOR_SINGLE_SERVICE.getId().equals(diagType)) {
            // 单聊订单
            sessionInfoDTO.setDoctorName("健康管家");
            // 默认头像
            sessionInfoDTO.setDoctorPortrait("jfs/t1/109201/3/13227/28761/5e9ea8c1E0fc575c6/dd2262f0ceb73f85.png");
        } else if (
                DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagType)
                        || DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagType)
                        || (sidStyle != null && DongDongSIdUtil.isGroupSidStyle(sidStyle))
        ) {
            // 群聊订单
            sessionInfoDTO.setDoctorName(sessionInfoDTO.getDoctorName() + "医生团队");
        }
    }

    /**
     * 补充医生在线情况、对医生Pin进行加密
     */
    private void fillDoctorOnLineStatus(List<SessionInfoDTO> sessionInfoList, Map<Long, DoctorInfoClientDTO> doctorInfoMap) {
        if (CollectionUtil.isEmpty(sessionInfoList) || MapUtils.isEmpty(doctorInfoMap)) {
            return;
        }
        // 兼职医生在线状态
        List<Long> partTimeDoctorIdList = doctorInfoMap.values().stream().filter(item -> {
            return Objects.equals(1, item.getJobType());
        }).map(DoctorInfoClientDTO::getDocId).collect(Collectors.toList());
        // 全职医生在线状态
        List<Long> fullTimeDoctorIdList = doctorInfoMap.values().stream().filter(item -> {
            return Objects.equals(2, item.getJobType());
        }).map(DoctorInfoClientDTO::getDocId).collect(Collectors.toList());
        Map<Long, Boolean> doctorOnlineMap = queryDoctorIsOnline(partTimeDoctorIdList, fullTimeDoctorIdList);
        if (MapUtils.isEmpty(doctorOnlineMap)) {
            return;
        }
        for (SessionInfoDTO item : sessionInfoList) {
            item.setHasOnline(Objects.equals(Boolean.TRUE, doctorOnlineMap.get(item.getDoctorId())));
            item.setDoctorPin(encryptUTF8(item.getDoctorPin()));
        }
    }

    /**
     * 查询医生在线状态
     */
    private Map<Long, Boolean> queryDoctorIsOnline(List<Long> partTimeDoctorIdList, List<Long> fullTimeDoctorIdList) {
        if (CollectionUtil.isEmpty(partTimeDoctorIdList) && CollectionUtil.isEmpty(fullTimeDoctorIdList)) {
            return null;
        }
        Map<Long, Boolean> dataMap = new HashMap<>();
        // 兼职
        if (CollectionUtil.isNotEmpty(partTimeDoctorIdList)) {
            Map<Long, Boolean> partOnLineMap = activeDoctorExportRpc.queryDcotorActive(partTimeDoctorIdList);
            if (MapUtils.isNotEmpty(partOnLineMap)) {
                dataMap.putAll(partOnLineMap);
            }
        }
        // 全职
        if (CollectionUtil.isNotEmpty(fullTimeDoctorIdList)) {
            Map<Long, Boolean> fullOnLineMap = doctorWorkStatusExportServiceRpc.queryDcotorActive(fullTimeDoctorIdList);
            if (MapUtils.isNotEmpty(fullOnLineMap)) {
                dataMap.putAll(fullOnLineMap);
            }
        }
        return dataMap;
    }

    /**
     * 医生pin加密
     */
    private String encryptUTF8(String str) {
        try {
            byte[] decData = RsaUtil.encryptByPublicKey(str.getBytes(), SessionListConstants.RSA_PUBLIC_PATIENTCENTER);
            return EncodeUtil.encodeBase64(decData);
        } catch (Exception e) {
            log.error("SessionListFillDoctorInfoFassImpl#encryptUTF8 -> encryptUTF8 error!", e);
        }
        return null;
    }

}