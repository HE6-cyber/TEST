package com.jd.newnethp.diag.front.center.service.patient.doctor;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MyDoctorServiceListNewDTO;
import com.jd.newnethp.diag.front.center.service.patient.doctor.bo.MyServiceParam;

import java.util.List;

/**
 * @Classname MyServiceData
 * @Description 我的服务无数据初始化
 * @Date 2023/1/9 7:58 下午
 * @Created by xuheng
 */
public interface MyServiceInitData {

    void count(MyServiceParam param);

    void initData(MyServiceParam param, List<String> listConfig, MyDoctorServiceListNewDTO dto);
}
