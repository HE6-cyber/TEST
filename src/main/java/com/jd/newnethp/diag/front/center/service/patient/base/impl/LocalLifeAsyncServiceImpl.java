package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBasicService;
import com.jd.newnethp.diag.front.center.service.patient.base.LocalLifeAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.concurrent.Future;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/7/12 15:19
 */
@Service
public class LocalLifeAsyncServiceImpl implements LocalLifeAsyncService {

    Logger logger= LoggerFactory.getLogger(getClass());
    @Autowired
    private DoctorBasicService doctorBasicService;
    @Override
    @Async("localLifePoolTaskExecutor")
    public Future<Boolean> queryDoctorDataForLocalLife(List<DoctorDetailConfigDTO> doctorDetailResponses, QueryDoctorDetailParam queryDoctorDetailParam) {
        try {
            DoctorDetailConfigDTO doctorDetailConfigDTO = doctorBasicService.getDoctorDetailDataForLocalLife(queryDoctorDetailParam);
            logger.info("DoctorDetailAsyncServiceImpl#queryDoctorDataForLocalLife ->doctorDetailConfigDTO={}", JsonUtil.toJSONString(doctorDetailConfigDTO));
            doctorDetailResponses.add(doctorDetailConfigDTO);
            return new AsyncResult<>(true);
        }catch (Exception e){
            logger.error("DoctorDetailAsyncServiceImpl#queryDoctorDataForLocalLife -> 执行异常", e);
            return new AsyncResult<>(false);
        }
    }
}
