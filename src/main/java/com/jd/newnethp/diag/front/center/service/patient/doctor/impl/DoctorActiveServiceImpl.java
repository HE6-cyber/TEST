package com.jd.newnethp.diag.front.center.service.patient.doctor.impl;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.doctor.DoctorActiveService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.ActiveDoctorExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorWorkStatusExportServiceRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生在线接口
 *
 * @author liujiangshan1
 * @date 2022-07-04 18:31
 */
@Service
@Slf4j
public class DoctorActiveServiceImpl implements DoctorActiveService {
    @Autowired
    private ActiveDoctorExportRpc activeDoctorExportRpc;
    @Autowired
    private DoctorWorkStatusExportServiceRpc doctorWorkStatusExportServiceRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Map<Long, Boolean> queryDoctorIsOnline(List<Long> fullTimeDoctorId, List<Long> partTimeDoctorId) {
        Map<Long, Boolean> dataMap=new HashMap<>();
        if(!CollectionUtil.isEmpty(fullTimeDoctorId)){
            Map<Long,Boolean> fullTimeResult = doctorWorkStatusExportServiceRpc.queryDcotorActive(fullTimeDoctorId);
            if (MapUtils.isNotEmpty(fullTimeResult)) {
                dataMap.putAll(fullTimeResult);
            }
        }
        if(!CollectionUtil.isEmpty(partTimeDoctorId)){
            Map<Long,Boolean> partTimeResult = activeDoctorExportRpc.queryDcotorActive(partTimeDoctorId);
            if (MapUtils.isNotEmpty(partTimeResult)) {
                dataMap.putAll(partTimeResult);
            }
        }
        //设置一下 在线的判断,有测试id直接重新设置一下
        List<Long> testDocId=duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.ONLINE_DOCTOR_TEST_ID_LIST,Long.class);
        if(!CollectionUtil.isEmpty(testDocId)){
            testDocId.forEach(item-> dataMap.put(item,Boolean.TRUE));
        }
        return dataMap;
    }

    @Override
    public Map<Long, Boolean> queryOnlineStatus(List<DoctorInfoClientDTO> doctorInfos) {
        log.info("DoctorActiveServiceImpl->queryOnlineStatus->doctorInfos={}", JsonUtil.toJSONString(doctorInfos));
        Map<Long, Boolean> onlineStatus = Maps.newHashMapWithExpectedSize(doctorInfos.size());
        if (CollectionUtil.isNotEmpty(doctorInfos)) {
            Iterator<DoctorInfoClientDTO> iterator = doctorInfos.iterator();
            while (iterator.hasNext()) {
                DoctorInfoClientDTO doctorInfo = iterator.next();
                List<DoctorTagClientDTO> doctorTagList = Optional.ofNullable(doctorInfo.getDoctorTagDTOMap()).orElse(Collections.emptyMap())
                        .entrySet().stream().flatMap(entryItem-> entryItem.getValue().stream()).collect(Collectors.toList());
                if(containsTag(doctorTagList, DoctorCompConstants.ONLINE_BLACK_DICTORY_ID)){
                    //判断是否展示在线标签,如果在黑名单，不展示
                    log.error("DoctorListOnlineTagServiceUnitImpl buildDoctorListInfo failed,医生在线黑名单,docId:{}",doctorInfo.getDocId());
                    iterator.remove();
                }
            }
            List<Long> fullTimeDoctorIdList = doctorInfos.stream().filter(item-> Integer.valueOf(2).equals(item.getJobType())).map(DoctorInfoClientDTO::getDocId).collect(Collectors.toList());
            List<Long> partTimeDoctorIdList = doctorInfos.stream().filter(item-> Integer.valueOf(1).equals(item.getJobType())).map(DoctorInfoClientDTO::getDocId).collect(Collectors.toList());
            onlineStatus = this.queryDoctorIsOnline(fullTimeDoctorIdList, partTimeDoctorIdList);
        }
        log.info("DoctorActiveServiceImpl->queryOnlineStatus->onlineStatus={}", JsonUtil.toJSONString(onlineStatus));
        return onlineStatus;
    }

    public boolean containsTag(List<DoctorTagClientDTO> doctorTagList, String tagFileId){
        if(tagFileId == null || doctorTagList == null){
            return false;
        }
        for(DoctorTagClientDTO dto: doctorTagList){
            if(tagFileId.equals(String.valueOf(dto.getDictionaryId()))){
                return true;
            }
        }
        return false;
    }

}
