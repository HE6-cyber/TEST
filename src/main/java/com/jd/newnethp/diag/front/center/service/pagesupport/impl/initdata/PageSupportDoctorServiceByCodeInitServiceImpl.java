package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;


import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.pop.nethp.base.export.enums.ServiceGroupTypeEnum;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 查询医生是否开通服务对应服务
 * @author zhangkai317
 * 2022年07月26日18:24:23
 */
@Service("pageSupportDoctorServiceByCodeInit")
public class PageSupportDoctorServiceByCodeInitServiceImpl implements PageSupportInitData {

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    private static Logger logger = LogUtil.getLogger(PageSupportDoctorServiceByCodeInitServiceImpl.class);

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        Map<String, Object> paramMap = pageSupportContext.getParamMap();
        Long doctorId = paramMap.get("doctorId") != null ? Long.valueOf(paramMap.get("doctorId").toString()) : null;
        if(Objects.nonNull(doctorId)){
            DoctorServiceQueryClientParam param = new DoctorServiceQueryClientParam();
            param.setDocId(doctorId);
            param.setTurnAllService(true);
            this.doctorOpenServiceProcess(pageSupportContext,param);
            return;
        }
        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(Objects.isNull(diagInfoDTO)){
            logger.info("PageSupportDoctorInfoInitServiceImpl->initData,未获取到问诊单信息");
            return;
        }
        Long relDoctorId = diagInfoDTO.getReceptionDoctorId() != null ? diagInfoDTO.getReceptionDoctorId() : diagInfoDTO.getDoctorId() ;
        if(Objects.isNull(relDoctorId)){
            return;
        }
        DoctorServiceQueryClientParam param = new DoctorServiceQueryClientParam();
        param.setDocId(relDoctorId);
        param.setTurnAllService(true);
        this.doctorOpenServiceProcess(pageSupportContext,param);
    }

    /**
     * 医生服务查询
     * @param pageSupportContext
     * @param param
     */
    private void doctorOpenServiceProcess(PageSupportContext pageSupportContext,DoctorServiceQueryClientParam param){
        List<DoctorOpenServiceClientDTO> doctorOpenServiceClientDTOS = doctorSearchRpc.queryDoctorServiceByDocId(param);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DOCTOR_OPEN_SERVICE_INFO_LIST, doctorOpenServiceClientDTOS);
        if(CollectionUtil.isNotEmpty(doctorOpenServiceClientDTOS)){
            List<Integer> serviceGroupTypes = Lists.newArrayList();
            Set<String> serviceCode = Sets.newHashSet();
            for(DoctorOpenServiceClientDTO ds : doctorOpenServiceClientDTOS){
                if (!Objects.equals(DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL,ds.getOnSellStatus())) {
                    continue;
                }
                if(Objects.equals(FrontConstant.DOCTOR_SERVICE_CONVENIENT_FOLLOW_UP_CODE,ds.getServiceGroupType())){
                    pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DOCTOR_SERVICE_INFO,ds);
                }
                serviceGroupTypes.add(ds.getServiceGroupType());
                if(!Objects.equals(ds.getServiceGroupType(),4000)){
                    // 0元随访的单独搞
                    serviceCode.add(ds.getServiceType()+"_"+ds.getBusinessType());
                }
                serviceCode.add(ds.getServiceType()+"_"+ds.getBusinessType()+"_"+ds.getSceneCode());
            }
            if(CollectionUtil.isNotEmpty(serviceGroupTypes)){
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DOCTOR_SERVICE_GROUP_TYPES,serviceGroupTypes);
            }
            if(CollectionUtil.isNotEmpty(serviceCode)){
                pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DOCTOR_OPEN_SERVICE_CODE_LIST,serviceCode);
            }
        }
    }
}
