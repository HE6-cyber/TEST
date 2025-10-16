package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 判定医生有没有开通指定服务  #DoctorServiceIsOpen{10032,${diagInfo.receptionDoctorPin}}
 */
@Service("ParseFunction_DoctorServiceIsOpen")
public class DoctorServiceIsOpenImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(DoctorServiceIsOpenImpl.class);


    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    /**
     * @param param    入参
     * @param paramMap 扩展参数
     * @return true开通了服务   false 未开通服务
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.DoctorServiceIsOpenImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = Boolean.FALSE.toString();
        try {
            logger.info("DoctorServiceIsOpenImpl#execute -> param {}", param);

            int indexOf = param.indexOf(",");
            String param1 = param.substring(0, indexOf);
            String doctorPin = param.substring(indexOf + 1);
            // 获取医生id
            DoctorDetailClientParam queryParam = new DoctorDetailClientParam();
            queryParam.setDoctorPin(doctorPin);
            queryParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
            logger.info("DoctorServiceIsOpenImpl#doctorSearchRpc.queryDoctorBaseInfo -> queryParam {}", JsonUtil.toJSONStringWithDateFormat(queryParam));
            DoctorBaseInfoClientDTO doctorBaseInfo = doctorSearchRpc.queryDoctorBaseInfo(queryParam);
            if (doctorBaseInfo != null) {
                Long doctorId = doctorBaseInfo.getDoctorId();
                // 查询服务信息
                DoctorServiceQueryClientParam reqparam = new DoctorServiceQueryClientParam();
                reqparam.setDocId(doctorId);
                reqparam.setServiceGroupList(Lists.newArrayList(Integer.parseInt(param1)));
                reqparam.setTurnAllService(true);

                logger.info("DoctorServiceIsOpenImpl#doctorSearchRpc.queryDoctorServiceByDocId -> reqparam {}", JsonUtil.toJSONStringWithDateFormat(reqparam));
                List<DoctorOpenServiceClientDTO> doctorOpenServiceClientDTOS = doctorSearchRpc.queryDoctorServiceByDocId(reqparam);
                if (CollectionUtil.isNotEmpty(doctorOpenServiceClientDTOS)) {
                    DoctorOpenServiceClientDTO doctorOpenServiceClientDTO = doctorOpenServiceClientDTOS.get(0);
                    if (Objects.equals(DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL, doctorOpenServiceClientDTO.getOnSellStatus())) {
                        logger.info("DoctorServiceIsOpenImpl#execute -> result {}", true);
                        return Boolean.TRUE.toString();
                    }
                }
            }
        } catch (Exception e) {
            logger.error("DoctorServiceIsOpenImpl#execute -> has error", e);
        }
        logger.info("DoctorServiceIsOpenImpl#execute -> result {}", result);
        return result;
    }

}
