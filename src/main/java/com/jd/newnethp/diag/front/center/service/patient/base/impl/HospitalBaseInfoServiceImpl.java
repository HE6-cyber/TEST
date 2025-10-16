package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.google.common.collect.Lists;
import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.basedata.search.gw.export.nethp.HospitalSearchGWExportService;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.HospitalForPageDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.queryparam.HospitalSearchParamDTO;
import com.jd.nethp.guahao.center.export.dto.ChannelInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FormattedPhone;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FrontHospitalCampusDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FrontHospitalDetailDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jd.newnethp.diag.front.center.service.utils.PhoneV2Util;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.HospitalDetailDTO;
import com.jd.pop.nethp.base.export.dto.HospitalFlagDTO;
import com.jd.pop.nethp.base.export.service.HospitalInfoExportService;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalFlagClientDTO;
import com.jdh.nethp.doctor.base.client.param.hospital.HospitalInfoBaseQueryClientParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 患者端医院信息
 *
 * @author madekai
 * @date 2019-12-03 11:28
 */
@Service("patientHospitalBaseInfoService")
public class HospitalBaseInfoServiceImpl implements HospitalBaseInfoService {

    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private HospitalSearchGWExportService hospitalSearchGWExportService;

    @Resource
    private HospitalInfoExportService hospitalInfoExportService;
    // by:chenweixu3 2023.3.6 主数据团队下线了该系统，不再提供服务
//    @Resource
//    private HospitalAppExportService hospitalAppExportService;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private ContentReplacementUtil contentReplacementUtil;
    @Autowired
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;


    @Override
    public HospitalForPageDTO searchHospitalList(HospitalSearchParamDTO hospitalSearchParamDTO, int pageIndex, int pageSize) {
        logger.info("HospitalBaseInfoServiceImpl-->searchHospitalList,hospitalSearchParamDTO:{}", JsonUtil.toJSONString(hospitalSearchParamDTO));
        JsfResult<HospitalForPageDTO> jsfResult = hospitalSearchGWExportService.getHospitalList(hospitalSearchParamDTO, pageIndex, pageSize);
        logger.info("HospitalBaseInfoServiceImpl-->searchHospitalList,result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && jsfResult.isSuccess() && jsfResult.getData() != null) {
            return jsfResult.getData();
        }
        return null;
    }

    @Override
    public FrontHospitalDetailDTO getHospitalDetailByHospitalId(Long hospitalId) {
        logger.info("HospitalBaseInfoServiceImpl-->getHospitalDetailByHospitalId,hospitalId:{}", hospitalId);
        HospitalInfoBaseQueryClientParam param = new HospitalInfoBaseQueryClientParam();
        param.setHospitalId(hospitalId);
        // 要求返回院区信息
        param.setNeedCampus(1);
        HospitalDetailInfoClientDTO dto = hospitalInfoSearchExportClientRpc.queryHospitalDetailByHospitalId(param);
        logger.info("HospitalBaseInfoServiceImpl-->getHospitalDetailByHospitalId,dto={}", JsonUtil.toJSONString(dto));
        if (Objects.nonNull(dto)) {
            return transfer(dto);
        }
        return null;
    }

    @Override
    @AngelEyeInvoker(description = "获取挂号链接",paraDesc = "医院id")
    public List<ChannelInfoDTO> getChannelInfoByHospitalId(Long hospitalId) {
        // by:chenweixu3 2023.3.6 主数据团队下线了该系统，不再提供服务
//        logger.info("HospitalBaseInfoServiceImpl-->getChannelInfoByHospitalId,hospitalId:{}", hospitalId);
//        JsfResult<List<ChannelInfoDTO>> result = hospitalAppExportService.getChannelInfoByHospitalId(hospitalId);
//        logger.info("HospitalBaseInfoServiceImpl-->getChannelInfoByHospitalId,hosptialDetailDTO={}", JsonUtil.toJSONString(result));
//        if (result != null && result.isSuccess() && result.getData() != null) {
//            return result.getData();
//        }
        return null;
    }

    @Override
    public void replaceHospital(List<Object> target, List<String> filedNameList, String hospitalId, Class cla) {
        //医院名称隐藏
        try {
            if (CollectionUtil.isEmpty(target) || CollectionUtil.isEmpty(filedNameList) || StringUtil.isEmpty(hospitalId)) {
                return;
            }

            Boolean hospitalNameSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_DOCTOR_INFO_HOSPITAL_REPLACE_SWITCH, false);
            if (hospitalNameSwitch) {
                String contentConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, DuccConstant.HOSPITAL_NAME_REPLACE_CONFIG, "");
                target.stream().forEach(temp -> {
                    filedNameList.stream().forEach(filedName -> {
                         contentReplacementUtil.replaceContentByConfig(new HashMap<>(),hospitalId,contentConfig,temp,filedName,cla);
                    });
                });
            }
        } catch (Exception e) {
            logger.info("replaceHospital error",e);
        }
    }

    private JSFClientInfo buildClientInfo(String method, Object traceArgs) {
        JSFClientInfo clientInfo = new JSFClientInfo();
        clientInfo.setClientIp(IpUtil.getInet4AddressNoException());
        clientInfo.setAppId(FrontConstant.APP_ID);
        clientInfo.setAppName(FrontConstant.APP_NAME);
        clientInfo.setSourceMethod(method);
        if (traceArgs != null) {
            clientInfo.setTraceArgs(traceArgs.toString());
        }
        return clientInfo;
    }

    private FrontHospitalDetailDTO transferPhone(HospitalDetailDTO hospitalDetailDTO){
        FrontHospitalDetailDTO frontHospitalDetailDTO = new FrontHospitalDetailDTO();
        BeanUtil.copyProperties(hospitalDetailDTO, frontHospitalDetailDTO);
        if (StringUtil.isEmpty(hospitalDetailDTO.getPhone())) {
            return frontHospitalDetailDTO;
        }
        String phone = hospitalDetailDTO.getPhone();
        List<FormattedPhone> formattedPhones = PhoneV2Util.formattedHospitalPhone(phone);
        frontHospitalDetailDTO.setFormattedPhoneList(formattedPhones);
        List<HospitalFlagDTO> hospitalFlagDTOList = hospitalDetailDTO.getHospitalFlagDTOList();
        if (CollectionUtil.isNotEmpty(hospitalFlagDTOList)){
            List<com.jd.newnethp.diag.front.center.export.patient.gw.dto.HospitalFlagDTO> newHospitalFlagDTOList = new ArrayList<>(hospitalFlagDTOList.size());
            for (HospitalFlagDTO hospitalFlagDTO : hospitalFlagDTOList) {
                com.jd.newnethp.diag.front.center.export.patient.gw.dto.HospitalFlagDTO hospitalFlagDTO1 = new com.jd.newnethp.diag.front.center.export.patient.gw.dto.HospitalFlagDTO();
                BeanUtil.copyProperties(hospitalFlagDTO, hospitalFlagDTO1);
                newHospitalFlagDTOList.add(hospitalFlagDTO1);
            }
            frontHospitalDetailDTO.setHospitalFlagDTOList(newHospitalFlagDTOList);
        }
        return frontHospitalDetailDTO;
    }

    private FrontHospitalDetailDTO transfer(HospitalDetailInfoClientDTO sourceDto) {
        FrontHospitalDetailDTO resDto = new FrontHospitalDetailDTO();
        BeanUtil.copyProperties(sourceDto, resDto);
        if (Objects.nonNull(sourceDto.getHospitalType())) {
            resDto.setHospitalType(sourceDto.getHospitalType().byteValue());
        }
        // 医院别名，最多出3个
        if (StringUtil.isNotBlank(sourceDto.getCommonName())) {
            String commonNameShow = null;
            String[] split = sourceDto.getCommonName().split(FrontConstant.SYMBAL_COMMA);
            if (split.length > 0) {
                StringBuilder strb = new StringBuilder();
                // 只显示3个
                for (int i = 0; i < split.length && i < 3; i++) {
                    if (StringUtil.isNotBlank(split[i])) {
                        strb.append(split[i]).append(FrontConstant.DUN_HAO);
                    }
                }
                if (strb.length() > 0 && strb.lastIndexOf(FrontConstant.DUN_HAO) == strb.length() - 1) {
                    strb.deleteCharAt(strb.length() - 1);
                }
                commonNameShow = strb.toString();
            }
            resDto.setCommonNameShow(commonNameShow);
        }
        // 医院简称，最多出1个
        resDto.setHospitalDescOne(getHospitalDescOne(sourceDto.getHospitalDesc()));

        // 有多个院区时，优先使用院区的电话
        if (CollectionUtil.isNotEmpty(sourceDto.getCampusInfo())) {
            List<FrontHospitalCampusDTO> collect = sourceDto.getCampusInfo().stream().map(e -> {
                FrontHospitalCampusDTO dto = new FrontHospitalCampusDTO();
                BeanUtil.copyProperties(e, dto);
                if (StringUtil.isNotBlank(e.getPhone())) {
                    String[] split = e.getPhone().split(FrontConstant.SYMBAL_COMMA);
                    List<FormattedPhone> phoneList = Arrays.stream(split).map(phone -> {
                        FormattedPhone formattedPhone = new FormattedPhone();
                        formattedPhone.setStr(phone);
                        formattedPhone.setTel(phone);
                        return formattedPhone;
                    }).collect(Collectors.toList());
                    dto.setFormattedPhoneList(phoneList);
                }
                return dto;
            }).collect(Collectors.toList());
            resDto.setCampusInfo(collect);
            logger.info("HospitalBaseInfoServiceImpl->transfer->sourceDto1:{}", JsonUtil.toJSONString(sourceDto));
        } else {
            if (StringUtil.isEmpty(sourceDto.getPhone())) {
                return resDto;
            }
            FormattedPhone formattedPhone = new FormattedPhone();
            formattedPhone.setStr(sourceDto.getPhone());
            formattedPhone.setTel(sourceDto.getPhone());
            resDto.setFormattedPhoneList(Lists.newArrayList(formattedPhone));
            List<HospitalFlagClientDTO> hospitalFlagDTOList = sourceDto.getFlagClientDTOList();
            if (CollectionUtil.isNotEmpty(hospitalFlagDTOList)){
                List<com.jd.newnethp.diag.front.center.export.patient.gw.dto.HospitalFlagDTO> newHospitalFlagDTOList = new ArrayList<>(hospitalFlagDTOList.size());
                for (HospitalFlagClientDTO hospitalFlagDTO : hospitalFlagDTOList) {
                    com.jd.newnethp.diag.front.center.export.patient.gw.dto.HospitalFlagDTO hospitalFlagDTO1 = new com.jd.newnethp.diag.front.center.export.patient.gw.dto.HospitalFlagDTO();
                    BeanUtil.copyProperties(hospitalFlagDTO, hospitalFlagDTO1);
                    newHospitalFlagDTOList.add(hospitalFlagDTO1);
                }
                resDto.setHospitalFlagDTOList(newHospitalFlagDTOList);
            }
            logger.info("HospitalBaseInfoServiceImpl->transfer->sourceDto2:{}", JsonUtil.toJSONString(sourceDto));
        }

        return resDto;
    }

    private String getHospitalDescOne(String hospitalDesc) {
        if (StringUtil.isBlank(hospitalDesc)) {
            return null;
        }
        String[] split = hospitalDesc.split(FrontConstant.SYMBAL_COMMA);
        return split[0];
    }
}
