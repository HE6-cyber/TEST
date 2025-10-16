package com.jd.newnethp.diag.front.center.service.patient.doctorteam.impl;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.*;
import com.jd.newnethp.diag.front.center.service.patient.doctorteam.DoctorTeamService;
import com.jd.newnethp.diag.front.center.service.rpc.teamquery.NethpTeamQueryClientRpc;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.DoctorAssistantRelationDTO;
import com.jd.pop.nethp.base.export.enums.AssistantStatusEnum;
import com.jd.pop.nethp.base.export.param.DoctorAssistantRelationParam;
import com.jd.pop.nethp.base.export.param.DoctorTeamListParam;
import com.jd.pop.nethp.base.export.service.DoctorAssistantRelationExportService;
import com.jd.pop.nethp.base.export.service.DoctorTeamExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamDTO;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamMemberDTO;
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamListQueryParam;
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamQueryParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 专家团队相关操作接口
 *
 * @author wangyongpeng11
 * @date 2020-04-15 15:33
 */
@Service
public class DoctorTeamServiceImpl implements DoctorTeamService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 注入主数据bean
     */
    @Autowired
    private DoctorTeamExportService doctorTeamExportRpc;
        /**
     * doctorAssistantRelationExportService
     */
    @Autowired
    private DoctorAssistantRelationExportService doctorAssistantRelationExportService;
    /**
     * duccUtil
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * jimdb服务
     */
    @Resource
    private JimRedisService jimRedisService;

    @Autowired
    private NethpTeamQueryClientRpc nethpTeamQueryClientRpc;

    /**
     * 进入专家团队详情页接口
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-DoctorTeamServiceImpl.getDoctorTeamBaseInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorTeamPageDTO getDoctorTeamBaseInfo(DoctorTeamQueryParam doctorTeamQueryParam, JSFClientInfo clientInfo) {
        logger.info("DoctorTeamServiceImpl->getDoctorTeamBaseInfo,doctorTeamQueryParam={},clientInfo={}", doctorTeamQueryParam, clientInfo);
        try {
            com.jd.pop.nethp.base.export.param.DoctorTeamQueryParam rpcParam = new com.jd.pop.nethp.base.export.param.DoctorTeamQueryParam();
            BeanUtil.copyProperties(doctorTeamQueryParam, rpcParam);
            logger.info("DoctorTeamServiceImpl->getDoctorTeamBaseInfo,rpcParam= {}", JsonUtil.toJSONString(rpcParam));
            JsfResult<com.jd.pop.nethp.base.export.dto.DoctorTeamPageDTO> doctorTeamBaseInfo = doctorTeamExportRpc.getDoctorTeamBaseInfo(rpcParam, clientInfo);
            logger.info("DoctorTeamServiceImpl->getDoctorTeamBaseInfo,rpc result:{}", JsonUtil.toJSONString(doctorTeamBaseInfo));
            if (doctorTeamBaseInfo != null && BusinessErrorCode.SUCCESS.getCode().equals(doctorTeamBaseInfo.getCode())) {
                // 内容一样，但是不是同一个类，进行赋值转换
                com.jd.pop.nethp.base.export.dto.DoctorTeamPageDTO rpcData = doctorTeamBaseInfo.getData();
                DoctorTeamPageDTO returnData = new DoctorTeamPageDTO();
                DoctorTeamDTO doctorTeamDTO = new DoctorTeamDTO();
                List<DoctorTeamMemberDTO> memberDTOList = new ArrayList<>();

                // 1. 先转换团队基本信息
                if (rpcData.getDoctorTeamDTO() != null) {
                    logger.info("DoctorTeamServiceImpl->getDoctorTeamBaseInfo, rpcData.getDoctorTeamDTO():{}", JsonUtil.toJSONString(rpcData.getDoctorTeamDTO()));
                    // 此处不能用拷贝，值为空 坑！！！！
                    // BeanUtil.copyProperties(rpcData.getDoctorTeamDTO(), doctorTeamDTO);
                    doctorTeamDTO = convertDoctorTeamDTO(rpcData.getDoctorTeamDTO());
                    logger.info("DoctorTeamServiceImpl->getDoctorTeamBaseInfo, doctorTeamDTO:{}", JsonUtil.toJSONString(doctorTeamDTO));
                }
                // 2. 转换团队成员
                if (CollectionUtil.isNotEmpty(rpcData.getDoctorTeamMemberDTOList())) {
                    DoctorTeamMemberDTO tempDto = new DoctorTeamMemberDTO();
                    for (com.jd.pop.nethp.base.export.dto.DoctorTeamMemberDTO memberDTO : rpcData.getDoctorTeamMemberDTOList()){
                        tempDto = convertDoctorTeamMemberDTO(memberDTO);
                        memberDTOList.add(tempDto);
                    }
                }
                // 3. 转换结束 赋值返回
                returnData.setDoctorTeamDTO(doctorTeamDTO);
                returnData.setDoctorTeamMemberDTOList(memberDTOList);
                logger.info("DoctorTeamServiceImpl->getDoctorTeamBaseInfo,rpc returnData:{}", JsonUtil.toJSONString(returnData));
                return returnData;
            }
        } catch (Throwable e) {
            logger.error("DoctorTeamServiceImpl->getDoctorTeamBaseInfo,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);

    }

    @Override
    public DoctorTeamPageDTO getDoctorTeamBaseInfo(DoctorTeamQueryParam doctorTeamQueryParam) {
        try {
            logger.info("DoctorTeamServiceImpl->getDoctorTeamBaseInfoNew->doctorTeamQueryParam={}", JsonUtil.toJSONString(doctorTeamQueryParam));
            NethpTeamQueryParam rpcParam = new NethpTeamQueryParam();
            BeanUtil.copyProperties(doctorTeamQueryParam, rpcParam);
            NethpTeamDTO nethpTeam = nethpTeamQueryClientRpc.getDoctorTeamBaseInfo(rpcParam);
            if (Objects.nonNull(nethpTeam)) {
                DoctorTeamPageDTO returnData = this.buildDoctorTeamPage(nethpTeam);
                logger.info("DoctorTeamServiceImpl->getDoctorTeamBaseInfoNew->returnData={}", JsonUtil.toJSONString(returnData));
                return returnData;
            }
        } catch (Exception e) {
            logger.error("DoctorTeamServiceImpl->getDoctorTeamBaseInfoNew->error=", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    public Boolean getDoctorTeamBaseInfoLogicSwitch() {
        return duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_DOCTOR_TEAM_BASE_INFO_LOGIC_SWITCH, true);
    }

    /**
     * 进入专家团队详情页接口
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-DoctorTeamServiceImpl.getDoctorTeamPageList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorTeamPageDTO> getDoctorTeamPageList(DoctorTeamListParam doctorTeamListParam) {
        try {
            logger.info("DoctorTeamServiceImpl->getDoctorTeamBaseInfo,doctorTeamListParam= {}", JsonUtil.toJSONString(doctorTeamListParam));
            JsfResult<com.jd.pop.nethp.base.export.common.Pagination<com.jd.pop.nethp.base.export.dto.DoctorTeamPageDTO>> doctorTeamPageList = doctorTeamExportRpc.getDoctorTeamPageList(doctorTeamListParam, ClientUtil.buildJSFClientInfo(""));
            logger.info("DoctorTeamServiceImpl->getDoctorTeamBaseInfo,rpc result:{}", JsonUtil.toJSONString(doctorTeamPageList));
            if (doctorTeamPageList != null && BusinessErrorCode.SUCCESS.getCode().equals(doctorTeamPageList.getCode())) {
                if(doctorTeamPageList.getData() == null || CollectionUtil.isEmpty(doctorTeamPageList.getData().getData())){
                    return null;
                }
                List<DoctorTeamPageDTO> doctorTeamPageDTOList = new ArrayList<>();
                for (com.jd.pop.nethp.base.export.dto.DoctorTeamPageDTO datum : doctorTeamPageList.getData().getData()) {
                    DoctorTeamPageDTO returnData = new DoctorTeamPageDTO();
                    DoctorTeamDTO doctorTeamDTO = new DoctorTeamDTO();
                    List<DoctorTeamMemberDTO> memberDTOList = new ArrayList<>();

                    // 1. 先转换团队基本信息
                    if (datum.getDoctorTeamDTO() != null) {
                        logger.info("DoctorTeamServiceImpl->getDoctorTeamBaseInfo, rpcData.getDoctorTeamDTO():{}", JsonUtil.toJSONString(datum.getDoctorTeamDTO()));
                        // 此处不能用拷贝，值为空 坑！！！！
                        // BeanUtil.copyProperties(rpcData.getDoctorTeamDTO(), doctorTeamDTO);
                        doctorTeamDTO = convertDoctorTeamDTO(datum.getDoctorTeamDTO());
                        logger.info("DoctorTeamServiceImpl->getDoctorTeamBaseInfo, doctorTeamDTO:{}", JsonUtil.toJSONString(doctorTeamDTO));
                    }
                    // 2. 转换团队成员
                    if (CollectionUtil.isNotEmpty(datum.getDoctorTeamMemberDTOList())) {
                        DoctorTeamMemberDTO tempDto = new DoctorTeamMemberDTO();
                        for (com.jd.pop.nethp.base.export.dto.DoctorTeamMemberDTO memberDTO : datum.getDoctorTeamMemberDTOList()) {
                            tempDto = convertDoctorTeamMemberDTO(memberDTO);
                            memberDTOList.add(tempDto);
                        }
                    }
                    // 3. 转换结束 赋值返回
                    returnData.setDoctorTeamDTO(doctorTeamDTO);
                    returnData.setDoctorTeamMemberDTOList(memberDTOList);
                    logger.info("DoctorTeamServiceImpl->getDoctorTeamBaseInfo,rpc returnData:{}", JsonUtil.toJSONString(returnData));
                    doctorTeamPageDTOList.add(returnData);
                }
                return doctorTeamPageDTOList;
            }
        } catch (Throwable e) {
            logger.error("DoctorTeamServiceImpl->getDoctorTeamBaseInfo,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);

    }

    @Override
    public Pagination<DoctorTeamPageDTO> getDoctorPageList(NethpTeamListQueryParam queryParam) {
        try {
            logger.info("DoctorTeamServiceImpl->getDoctorPageList->queryParam={}", JsonUtil.toJSONString(queryParam));
            Pagination<DoctorTeamPageDTO> result = new Pagination<>();
            com.jd.medicine.b2c.base.export.domain.Pagination<NethpTeamDTO> doctorPageListPage = nethpTeamQueryClientRpc.getDoctorPageList(queryParam);
            if (Objects.isNull(doctorPageListPage) || Objects.isNull(doctorPageListPage.getData())) {
                return null;
            }
            List<DoctorTeamPageDTO> doctorTeamPageDTOList = new ArrayList<>();
            for (NethpTeamDTO nethpTeam : doctorPageListPage.getData()) {
                doctorTeamPageDTOList.add(this.buildDoctorTeamPage(nethpTeam));
            }
            result.setData(doctorTeamPageDTOList);
            result.setPageNo(doctorPageListPage.getPageNo());
            result.setPageSize(doctorPageListPage.getPageSize());
            result.setTotalCount(doctorPageListPage.getTotalCount());
            logger.info("DoctorTeamServiceImpl->getDoctorPageList->result={}", JsonUtil.toJSONString(result));
            return result;
        } catch (Exception e) {
            logger.error("DoctorTeamServiceImpl->getDoctorPageList->error=", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    public Boolean getDoctorPageListLogicSwitch() {
        return duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_DOCTOR_PAGE_LIST_LOGIC_SWITCH, true);
    }

    /**
     * 构建专家团队信息
     *
     * @param nethpTeam team info
     * @return result
     */
    private DoctorTeamPageDTO buildDoctorTeamPage(NethpTeamDTO nethpTeam) {
        DoctorTeamPageDTO doctorTeamPage = new DoctorTeamPageDTO();
        // 转换团队基本信息
        if (Objects.nonNull(nethpTeam.getNethpTeamInfoDTO())) {
            doctorTeamPage.setDoctorTeamDTO(this.convertDoctorTeam(nethpTeam.getNethpTeamInfoDTO()));
        }
        // 转换团队信息
        List<DoctorTeamMemberDTO> memberList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(nethpTeam.getTeamMemberDTOS())) {
            for (NethpTeamMemberDTO teamMember : nethpTeam.getTeamMemberDTOS()) {
                memberList.add(this.convertDoctorTeamMember(teamMember));
            }
            doctorTeamPage.setDoctorTeamMemberDTOList(memberList);
        }
        return doctorTeamPage;
    }

    /**
     * 转换专家团队基本信息对象
     *
     * @param nethpTeamInfo 原对象
     * @return 转换后对象
     */
    private DoctorTeamDTO convertDoctorTeam(NethpTeamInfoDTO nethpTeamInfo) {
        DoctorTeamDTO teamDTO = new DoctorTeamDTO();
        if (Objects.isNull(nethpTeamInfo)) {
            return teamDTO;
        }
        BeanUtil.copyProperties(nethpTeamInfo, teamDTO);
        teamDTO.setLinePrice(nethpTeamInfo.getSkuPrice());
        return teamDTO;
    }

    /**
     * 转换团队成员集合
     *
     * @param teamMember 原对象
     * @return 转换后对象
     */
    private DoctorTeamMemberDTO convertDoctorTeamMember(NethpTeamMemberDTO teamMember) {
        DoctorTeamMemberDTO teamMemberDTO = new DoctorTeamMemberDTO();
        if (Objects.isNull(teamMember)){
            return teamMemberDTO;
        }
        BeanUtil.copyProperties(teamMember, teamMemberDTO);
        return teamMemberDTO;
    }

    /**
     * 用医生pin查询医助信息(只查已经接受邀请的)
     * @param doctorPin
     * @param withDetailInfo
     * @return
     */
    @JProfiler(jKey = "DoctorTeamServiceImpl.queryOfDoctorByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public List<DoctorAssistantRelationDTO> queryAssistantDoctorByPin(String doctorPin, boolean withDetailInfo) {
        logger.info("DoctorTeamServiceImpl->queryOfDoctorByPin,param doctorPin={},withDetailInfo={}", doctorPin, withDetailInfo);
        if (StringUtil.isEmpty(doctorPin)) {
            logger.error("DoctorTeamServiceImpl->queryOfDoctorByPin,入参校验未通过 doctorPin={}", doctorPin);
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        String redisKey = "nhf_query_assistant_doctor_by_pin_" + doctorPin + withDetailInfo;
        //开关+缓存时间，当配置=0时表明不使用缓存，当大于0时表明使用缓存，并设置相应的缓存时间
        Integer cacheSwitch = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "nhf_query_assistant_doctor_by_pin", 0);
        Integer cacheTime = cacheSwitch + 1;
        if(!Objects.equals(cacheSwitch, 0)) {
            String assistantDoctorListByRedis = jimRedisService.get(redisKey);
            logger.info("DoctorTeamServiceImpl->queryAssistantDoctorByPin,assistantDoctorListByRedis={}", assistantDoctorListByRedis);
            if (StringUtil.isNotBlank(assistantDoctorListByRedis)) {
                if (Objects.equals(assistantDoctorListByRedis, "1")) {
                    return new ArrayList<>();
                } else {
                    return JsonUtil.parseArray(assistantDoctorListByRedis, DoctorAssistantRelationDTO.class);
                }
            }
        }
        Integer pageSize = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "assistant_relation_page_size", 10);
        DoctorAssistantRelationParam dparam = new DoctorAssistantRelationParam();
        dparam.setDoctorPin(doctorPin);
        dparam.setWithDetailInfo(withDetailInfo);
        //只查已邀请的
        List<AssistantStatusEnum> assistantStatusEnums =new ArrayList<>();
        assistantStatusEnums.add(AssistantStatusEnum.ACCEPTED);
        dparam.setAssistantStatusEnums(assistantStatusEnums);
        dparam.setPageSize(pageSize);

        JsfResult<com.jd.pop.nethp.base.export.common.Pagination<DoctorAssistantRelationDTO>> result = doctorAssistantRelationExportService.queryOfDoctor(dparam, RxClientUtil.getJSFClientInfo("DoctorTeamServiceImpl.queryOfDoctorByPin",""));
        logger.info("DoctorTeamServiceImpl->queryOfDoctorByPin,result={}", JsonUtil.toJSONStringWithDateFormat(result));

        if (result == null || !result.isSuccess() ||!BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
            if(result!=null && result.getCode()!=null && "22009".equals(result.getCode())){
                jimRedisService.setEx(redisKey, "1", cacheTime, TimeUnit.MINUTES);
                return new ArrayList<>();
            }
            logger.error("DoctorTeamServiceImpl->queryOfDoctorByPin,查询医助信息失败 orderId={},pin={}，result={}", doctorPin, withDetailInfo, JsonUtil.toJSONString(result));
            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
        com.jd.pop.nethp.base.export.common.Pagination<DoctorAssistantRelationDTO> pagination = result.getData();
        if(pagination ==null || pagination.getTotalCount()==null ){
            logger.error("DoctorTeamServiceImpl->queryOfDoctorByPin,查询医助信息异常 orderId={},pin={}，result={}", doctorPin, withDetailInfo, JsonUtil.toJSONString(result));
            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
        List<DoctorAssistantRelationDTO> list = pagination.getData();
        if(list==null){
            jimRedisService.setEx(redisKey, "1", cacheTime, TimeUnit.MINUTES);
            return new ArrayList<>();
        }
        jimRedisService.setEx(redisKey, JsonUtil.toJSONString(list), cacheTime, TimeUnit.MINUTES);
        return list;
    }

    /**
     * 根据医生pin获取其创建的团队
     * @param doctorPin
     * @return
     */
    @JProfiler(jKey = "DoctorTeamServiceImpl.getDoctorTeamInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public DoctorTeamDTO getDoctorTeamInfo(String doctorPin, String tenantId){
        logger.info("DoctorTeamServiceImpl->getDoctorTeamInfo, param doctorPin={}", doctorPin);
        if (this.getDoctorPageListLogicSwitch()) {
            logger.info("DoctorTeamServiceImpl->getDoctorTeamInfo->newLogic");
            NethpTeamListQueryParam param = new NethpTeamListQueryParam();
            param.setDoctorPin(doctorPin);
            param.setCreatOnly(true);
            param.setHaveMember(false);
            param.setTenantId(StringUtil.isBlank(tenantId) ? "JD8888" : tenantId);
            com.jd.medicine.b2c.base.export.domain.Pagination<NethpTeamDTO> doctorPageList = nethpTeamQueryClientRpc.getDoctorPageList(param);
            if (Objects.isNull(doctorPageList)) {
                logger.error("DoctorTeamServiceImpl->getDoctorTeamInfo, doctorPageList 查询团队信息失败 doctorPin={}，result={}", doctorPin,JsonUtil.toJSONString(doctorPageList));
                throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
            }
            if (CollectionUtil.isNotEmpty(doctorPageList.getData()) && Objects.nonNull(doctorPageList.getData().get(0))) {
                return this.convertDoctorTeam(doctorPageList.getData().get(0).getNethpTeamInfoDTO());
            }
        } else {
            DoctorTeamListParam doctorTeamListParam = new DoctorTeamListParam();
            doctorTeamListParam.setDoctorPin(doctorPin);
            doctorTeamListParam.setCreatOnly(true);
            doctorTeamListParam.setHaveMember(false);
            JSFClientInfo jsfClientInfo = ClientUtil.buildJSFClientInfo("DoctorTeamServiceImpl->getDoctorTeamInfo");
            JsfResult<com.jd.pop.nethp.base.export.common.Pagination<com.jd.pop.nethp.base.export.dto.DoctorTeamPageDTO>> result =  doctorTeamExportRpc.getDoctorTeamPageList(doctorTeamListParam,jsfClientInfo);
            logger.info("DoctorTeamServiceImpl->getDoctorTeamInfo,result={}", JsonUtil.toJSONStringWithDateFormat(result));
            if (result == null || !result.isSuccess() ||!BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
                logger.error("DoctorTeamServiceImpl->getDoctorTeamInfo,查询团队信息失败 pin={}，result={}", doctorPin,JsonUtil.toJSONString(result));
                throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
            }
            if(result.getData()!=null && result.getData().getData()!=null && result.getData().getData().size()>0){
                com.jd.pop.nethp.base.export.dto.DoctorTeamPageDTO doctorTeamPageDTO = result.getData().getData().get(0);
                return convertDoctorTeamDTO(doctorTeamPageDTO.getDoctorTeamDTO());
            }
        }
        throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
    }

    private DoctorTeamMemberDTO convertDoctorTeamMemberDTO(com.jd.pop.nethp.base.export.dto.DoctorTeamMemberDTO memberDTO) {
        DoctorTeamMemberDTO teamMemberDTO = new DoctorTeamMemberDTO();
        if (memberDTO == null){
            return teamMemberDTO;
        }
        BeanUtil.copyProperties(memberDTO, teamMemberDTO);
        return teamMemberDTO;
    }

    /** DoctorTeamDTO 对象的转换 */
    private DoctorTeamDTO convertDoctorTeamDTO(com.jd.pop.nethp.base.export.dto.DoctorTeamDTO doctorTeamDTO) {
        DoctorTeamDTO teamDTO = new DoctorTeamDTO();
        teamDTO.setId(doctorTeamDTO.getId());
        teamDTO.setTeamId(doctorTeamDTO.getTeamId());
        teamDTO.setTeamName(doctorTeamDTO.getTeamName());
        teamDTO.setTeamLogoPic(doctorTeamDTO.getTeamLogoPic());
        teamDTO.setTeamGoodat(doctorTeamDTO.getTeamGoodat());
        teamDTO.setTeamIntro(doctorTeamDTO.getTeamIntro());
        teamDTO.setCreateDoctorId(doctorTeamDTO.getCreateDoctorId());
        teamDTO.setCurrentDoctorIsLeading(doctorTeamDTO.getCurrentDoctorIsLeading());
        teamDTO.setCurrentIsCreate(doctorTeamDTO.getCurrentIsCreate());
        teamDTO.setCurrentDoctorState(doctorTeamDTO.getCurrentDoctorState());
        teamDTO.setTeamServiceUserNum(doctorTeamDTO.getTeamServiceUserNum());
        teamDTO.setTeamAverageResponseTime(doctorTeamDTO.getTeamAverageResponseTime());
        teamDTO.setSkuId(doctorTeamDTO.getSkuId());
        teamDTO.setSkuPrice(doctorTeamDTO.getSkuPrice());
        teamDTO.setLinePrice(doctorTeamDTO.getSkuPrice());
        teamDTO.setTeamType(doctorTeamDTO.getTeamType());
        return teamDTO;
    }




}
