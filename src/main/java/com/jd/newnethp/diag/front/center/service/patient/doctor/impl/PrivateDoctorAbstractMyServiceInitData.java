package com.jd.newnethp.diag.front.center.service.patient.doctor.impl;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MyDoctorServiceListNewDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PatientDoctorPersonalDetailNewDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.doctor.bo.MyServiceParam;
import com.jd.newnethp.diag.front.center.service.patient.doctor.po.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.service.patient.doctor.po.PersonalDoctorDiagInfo;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @Classname PrivateDoctorMyServiceInitData
 * @Description 私人医生数据初始化
 * @Date 2023/1/10 9:57 上午
 * @Created by xuheng
 */
@Service("PrivateDoctorAbstractMyServiceInitData")
public class PrivateDoctorAbstractMyServiceInitData extends AbstractMyServiceInitData {
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    protected int beenCount(MyServiceParam param) {
        Map<String, String> map = getPersonalDoctorByDiagIdAndPatPin(param.getUserPin());
        if (MapUtils.isEmpty(map)) {
            return 0;
        }
        return map.size();
    }

    public static void main(String[] args) {
        List list = new ArrayList();
        list.add(1);
        list.add(2);
        list.add(3);
        List list1 = list.subList(1, 2);
        System.out.println(list1);
    }

    @Override
    protected void beenInitData(MyServiceParam param, MyDoctorServiceListNewDTO dto) {
        Map<String, String> map = getPersonalDoctorByDiagIdAndPatPin(param.getUserPin());
        if (MapUtils.isEmpty(map)) {
            return;
        }
        List<PersonalDoctorDiagInfo> pdlist = new ArrayList<>(map.size());
        for (Map.Entry<String, String> stringStringEntry : map.entrySet()) {
            pdlist.add(JsonUtil.parseObject(stringStringEntry.getValue(), PersonalDoctorDiagInfo.class));
        }
        //排序-支付时间倒叙排序
        Collections.sort(pdlist);

        int personalDoctorSize = pdlist.size();
        //计算开始位置(第一页从1开始)
        int startNum = (param.getPageNum() - 1) * param.getPageSize() + param.getStartDeviation();
        //计算结束为止
        int endNum = ((param.getPageNum()) * param.getPageSize());

//        pdlist = pdlist.subList(startNum, endNum > personalDoctorSize ? personalDoctorSize : endNum);
        pdlist = dataLimit(param, pdlist);
        //定义结果集合
        List<PatientDoctorPersonalDetailNewDTO> patientDoctorPersonalDetailDTOS = new ArrayList<>(pdlist.size());
        List<String> doctorPinsForMain = new ArrayList<>(pdlist.size());
        for (PersonalDoctorDiagInfo personalDoctorDiagInfo : pdlist) {
            //有效的私人医生服务
            PatientDoctorPersonalDetailNewDTO patientDoctorPersonalDetailDTO = new PatientDoctorPersonalDetailNewDTO();
            patientDoctorPersonalDetailDTO.setDoctorPin(personalDoctorDiagInfo.getDoctorPin());
            patientDoctorPersonalDetailDTO.setDoctorId(personalDoctorDiagInfo.getDoctorId());
            if(personalDoctorDiagInfo.getPatientId() != null){
                patientDoctorPersonalDetailDTO.setPatientId(personalDoctorDiagInfo.getPatientId().toString());
            }
            if(personalDoctorDiagInfo.getPatientName() != null){
                patientDoctorPersonalDetailDTO.setPatientName(personalDoctorDiagInfo.getPatientName());
            }
            patientDoctorPersonalDetailDTO.setDiagId(personalDoctorDiagInfo.getDiagId());
            patientDoctorPersonalDetailDTO.setExpireTime(personalDoctorDiagInfo.getExpiredAt());
            patientDoctorPersonalDetailDTO.setStatus(personalDoctorDiagInfo.getStatus());
            patientDoctorPersonalDetailDTO.setCancelStatus(personalDoctorDiagInfo.getCancelStatus());
            patientDoctorPersonalDetailDTO.setPayTime(personalDoctorDiagInfo.getPayTime());
            patientDoctorPersonalDetailDTOS.add(patientDoctorPersonalDetailDTO);

            //保存doctorPin，批量查询医生信息
            doctorPinsForMain.add(personalDoctorDiagInfo.getDoctorPin());
            //封装医生信息
        }
        //添加接诊时间
        this.addDiagnoseStartTimeToPersonalDetailDTO(patientDoctorPersonalDetailDTOS);
        logger.info("PatientDoctorDetailInfoServiceImpl -> getPersonalDoctorDetailList, pageNum={}, pageSize={}, userPin={}, doctorPinsForMain={}", param.getPageNum(), param.getPageSize(), param.getUserPin(), JsonUtil.toJSONString(doctorPinsForMain));
        try {
            //私人医生数据
            this.buildDoctorInfo(doctorPinsForMain, patientDoctorPersonalDetailDTOS);
        } catch (Exception e) {
            logger.error("PatientDoctorDetailInfoServiceImpl -> buildDoctorInfo is error", e);
        }

        logger.info("PatientDoctorDetailInfoServiceImpl -> getPersonalDoctorDetailList, pageNum={}, pageSize={}, userPin={}, personalDoctorSize={}", param.getPageNum(), param.getPageSize(), param.getUserPin(), personalDoctorSize);
        dto.setPatientDoctorPersonalDetailDTOS(patientDoctorPersonalDetailDTOS);
        return;
    }

    /**
     * 获取私人医生服务
     *
     * @param userPin
     * @return
     */
    private Map<String, String> getPersonalDoctorByDiagIdAndPatPin(String userPin) {
        logger.info("PrivateDoctorAbstractMyServiceInitData -> beenCount start, userPin={}", userPin);
        Map<String, String> personalDoctorDiagInfoMap = null;
        try {
            personalDoctorDiagInfoMap = jimRedisService.hGetAll(RedisConstant.PATIENT_PERSONAL_SERVICE_KEY + userPin);
        } catch (Exception e) {
            logger.error("PrivateDoctorAbstractMyServiceInitData -> beenCount get cache error, userPin={}", userPin, e);
        }
        logger.info("PrivateDoctorAbstractMyServiceInitData -> beenCount get cache end, userPin={}, result={}", userPin, JsonUtil.toJSONString(personalDoctorDiagInfoMap));
        return personalDoctorDiagInfoMap;
    }

    /**
     * 向私人医生DTO中插入接诊时间
     * @param patientDoctorPersonalDetailDTOS
     */
    private void addDiagnoseStartTimeToPersonalDetailDTO(List<PatientDoctorPersonalDetailNewDTO> patientDoctorPersonalDetailDTOS){
        ArrayList<Long> diagIdList = new ArrayList<>();
        for (PatientDoctorPersonalDetailNewDTO patientDoctorPersonalDetailDTO : patientDoctorPersonalDetailDTOS){
            diagIdList.add(patientDoctorPersonalDetailDTO.getDiagId());
        }
        int batchSize = 20;//20为订单中心批量查询的大小
        int size = diagIdList.size();
        int batchNum = size % batchSize == 0 ? size/batchSize : size/batchSize+1;
        ArrayList<NethpDiagInfo> diagInfos = new ArrayList<>(size);
        //用于存放<diagId,接诊时间>
        HashMap<Long, Long> diagIdMap = new HashMap<>();
        for (int i = 0; i < batchNum; i++) {
            int fromIndex = i*batchSize;
            int toIndex = Math.min(fromIndex+batchSize, size);
            List<Long> batchList = diagIdList.subList(i * batchSize, toIndex);
            List<NethpDiagInfo> batchDiagInfos = queryDiagInfoList(batchList);
            diagInfos.addAll(batchDiagInfos);
        }
        for(NethpDiagInfo nethpDiagInfo : diagInfos){
            if(Objects.nonNull(nethpDiagInfo) && Objects.nonNull(nethpDiagInfo.getDiagnoseStartTime()))
                diagIdMap.put(nethpDiagInfo.getPlatformDiagId(),nethpDiagInfo.getDiagnoseStartTime().getTime());
        }
        for(PatientDoctorPersonalDetailNewDTO personalDetailDTO : patientDoctorPersonalDetailDTOS){
            personalDetailDTO.setDiagnoseStartTime(diagIdMap.get(personalDetailDTO.getDiagId()));
        }
    }
    /**
     *  问诊单列表
     * @param diagIds
     * @return
     */
    private  List<NethpDiagInfo> queryDiagInfoList(List<Long> diagIds){
        List<NethpDiagInfo> result = Lists.newArrayList();
        try {
            //入参判断
            if (CollectionUtil.isEmpty(diagIds)) {
                return result;
            }

            logger.info("PrivateDoctorAbstractMyServiceInitData-->queryDiagInfoListByDiagIds import diagIds={}", diagIds);
            List<Map<String, Object>> diagInfoMap = diagDetailInfoRpc.queryDiagInfoListByDiagIds(diagIds);
            logger.info("PrivateDoctorAbstractMyServiceInitData-->queryDiagInfoListByDiagIds after|jsfResult={} ", JsonUtil.toJSONStringWithDateFormat(diagInfoMap));
            //数据解析映射
            if (CollectionUtils.isEmpty(diagInfoMap)) {
                return result;
            }

            for (Map<String, Object> datum : diagInfoMap) {
                NethpDiagInfo nethpDiagInfo = JsonUtil.parseObject(JsonUtil.toJSONStringWithDateFormat(datum), NethpDiagInfo.class);
                result.add(nethpDiagInfo);
            }

            logger.info("PrivateDoctorAbstractMyServiceInitData-->queryDiagInfoListByDiagIds return|nethpDiagInfo={} ", JsonUtil.toJSONString(result));
            return result;
        } catch (Throwable e) {
            logger.error("PrivateDoctorAbstractMyServiceInitData-->queryDiagInfoListByDiagIds error ", e);
            throw new RuntimeException(e);
        }

    }

    /**
     * /私人医生数据
     * @param doctorPinsForMain
     * @param patientDoctorPersonalDetailDTOS
     */
    private void buildDoctorInfo(List<String> doctorPinsForMain, List<PatientDoctorPersonalDetailNewDTO> patientDoctorPersonalDetailDTOS) {
        if (CollectionUtil.isEmpty(doctorPinsForMain)) {
            return;
        }
        //批量查询医生数据,如果查询医生数据为空则直抛出异常
        List<DoctorBaseDTO> doctorBaseDTOList = doctorSearchRpc.queryBaseInfoByPins(doctorPinsForMain);
        logger.info("PrivateDoctorAbstractMyServiceInitData->loadDoctorInfoOnline,共查询到医生{}名", doctorBaseDTOList.size());
        //构造医生基本信息,key是医生PIN,value是主数据返回的医生基本数据
        Map<String, DoctorBaseDTO> doctorBaseInfoDTOMap = new HashMap<>();
        //开始遍历主数据返回的医生集合
        for (DoctorBaseDTO doctorBaseDTO : doctorBaseDTOList) {
            doctorBaseInfoDTOMap.put(doctorBaseDTO.getPin().toLowerCase(), doctorBaseDTO);
        }
        //开始遍历医患基本关系(以分页查询出来的医患基本关系为标准,进行匹配!)
        for (PatientDoctorPersonalDetailNewDTO patientDoctorPersonalDetailDTO : patientDoctorPersonalDetailDTOS) {
            DoctorBaseDTO doctorBaseDTO = doctorBaseInfoDTOMap.get(patientDoctorPersonalDetailDTO.getDoctorPin().toLowerCase());
            if (doctorBaseDTO == null) {
                logger.error("PrivateDoctorAbstractMyServiceInitData->loadDoctorInfo,未查询出医生信息:{}", patientDoctorPersonalDetailDTO.getDoctorPin());
                continue;
            }
            //医生信息
            patientDoctorPersonalDetailDTO.setHospital(doctorBaseDTO.getHospitalName());
            patientDoctorPersonalDetailDTO.setDoctorTitle(doctorBaseDTO.getDocTitleName());
            patientDoctorPersonalDetailDTO.setDoctorPortrait(doctorBaseDTO.getDocHeadPic());
            patientDoctorPersonalDetailDTO.setDoctorName(doctorBaseDTO.getDocName());
            patientDoctorPersonalDetailDTO.setDepartment(doctorBaseDTO.getDepartName());
        }
    }

}
