package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.jd.fastjson.JSON;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.PageRequest;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagRecordDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.rpc.SensitiveHttp;
import com.jd.newnethp.diag.man.center.export.SensitiveDiagInfoExport;
import com.jd.newnethp.diag.man.center.export.dto.Sensitive.SensitiveDiagDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 问诊记录
 *
 * 新版医生主页已废弃该组件
 * 旧版医生主页只有白名单的人使用该组件
 * 全部切到新版医生主页则废弃该组件
 */
@Deprecated
@Component("diagRecord")
public class DiagRecordServiceImpl implements DoctorDetailServiceUnit {

    Logger logger= LoggerFactory.getLogger(DiagRecordServiceImpl.class);

    /**
     * 配置中心
     */
    @Resource
    private DuccUtil duccUtil;

    @Resource
    private SensitiveDiagInfoExport sensitiveDiagInfoExport;

    @Override
    @JProfiler(jKey = "doctor_detail_frame_diagRecord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        logger.info("doctor_detail_frame_diagRecord->doctorId={}, pin={}", queryDoctorDetailParam.getDoctorId(), queryDoctorDetailParam.getPin());
        try {
            spiltFlowPage(queryDoctorDetailParam.getDoctorId(), queryDoctorDetailParam.getPin(), doctorDetailResponse);
            logger.info("doctor_detail_frame_diagRecord->diagRecordDTOList={}",JSON.toJSONString(doctorDetailResponse.getDiagRecordDTOList()));
        }catch (Exception ex){
            logger.error("脱敏数据解析失败",ex);
        }
    }

    /**
     * 脱敏入口的开关 用户百分比切量 白名单 配置
     *
     * @param doctorId
     * @param userPin
     * @param response
     */
    private void spiltFlowPage(Long doctorId,String userPin, DoctorDetailConfigDTO response){
        if(duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SENSITIVE_PAGE_SWITCH, false)){
            Integer config = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.SENSITIVE_SPLIT_FLOW_KEY, 10000);
            int lastLength = getLastLength(userPin);
            if(lastLength < config){
                setDiagRecordList(doctorId, response);
            }else{
                String white = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SENSITIVE_WHITE_KEY);
                if (StringUtil.isNotEmpty(white)){
                    String[] whiteArr = white.split(",");
                    boolean contains = ArrayUtils.contains(whiteArr, userPin);
                    if (contains){
                        setDiagRecordList(doctorId, response);
                    }
                }
            }
        }
    }

    /**
     * 抽取查询接口
     * @param doctorId
     * @return
     */
    private Pagination<SensitiveDiagDTO> getDiagRecordList(Long doctorId,PageRequest pageRequest) {
        JsfResult<Pagination<SensitiveDiagDTO>> response = sensitiveDiagInfoExport.getSensitiveDiagListByDoctorId(doctorId, pageRequest);
        logger.info("doctor_detail_frame_diagRecord->response={}", JSON.toJSONString(response));
        if(response == null || response.getData()==null || CollectionUtils.isEmpty(response.getData().getData())){
            return new Pagination<>();
        }
        Pagination<SensitiveDiagDTO> data = response.getData();
        return data;
    }

    /**
     * 设置问诊记录列表
     * @param doctorId
     * @param doctorDetailDTO
     */
    private void setDiagRecordList(Long doctorId,DoctorDetailConfigDTO doctorDetailDTO){
        PageRequest pageRequest=new PageRequest();
        Integer size = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.DYNAMIC_SENSITIVE_SIZE_KEY);
        pageRequest.setPageSize(size);
        pageRequest.setIndex(1);
        Pagination<SensitiveDiagDTO> response = getDiagRecordList(doctorId,pageRequest);
        if (response == null) return;
        List<DiagRecordDTO> diagRecordDTOList=new ArrayList<>();
        List<SensitiveDiagDTO> tempList=new ArrayList<>();
        List<SensitiveDiagDTO> diagList = response.getData();
        if(CollectionUtils.isEmpty(diagList)){
            return;
        }
        if(diagList.size() >= size){
            tempList = diagList.subList(0,size);
        }else {
            tempList = diagList;
        }
        for (SensitiveDiagDTO sensitiveDiagDTO : tempList) {
            DiagRecordDTO diagRecordDTO=new DiagRecordDTO();
            BeanUtil.copyProperties(sensitiveDiagDTO,diagRecordDTO);
            diagRecordDTOList.add(diagRecordDTO);
        }
        if(!CollectionUtils.isEmpty(diagRecordDTOList)){
            doctorDetailDTO.setDiagRecordListCount(response.getTotalCount());
            doctorDetailDTO.setDiagRecordDTOList(diagRecordDTOList);
        }
        logger.info("doctor_detail_frame_diagRecord->doctorDetailDTO={}",JSON.toJSONString(doctorDetailDTO));
    }

    /**
     * 用户的hashcode
     */
    private int getLastLength(String userPin) {
        Integer hashCode = userPin.hashCode();
        String string = hashCode.toString();

        int length = string.length();
        if (length > 4) {
            //截取后4位
            String value = string.substring(length - 4);
            return Integer.parseInt(value);
        } else {
            return hashCode;
        }
    }
}
