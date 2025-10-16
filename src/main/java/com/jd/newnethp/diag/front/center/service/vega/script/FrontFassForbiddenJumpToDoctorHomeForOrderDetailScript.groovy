package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import org.slf4j.Logger;

/**
 * 订单详情页，点击医生头像禁止跳转到医生主页
 * @author zhangyafeng1
 * @date 2023-11-07 16:14
 */
class FrontFassForbiddenJumpToDoctorHomeForOrderDetailScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassForbiddenJumpToDoctorHomeForOrderDetailScript.class);

    @Override
    Object run(Binding binding) {
        // 1、获取上下文
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            logger.error("FrontFassDisableJumpToDoctorHomeForOrderDetailScript paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        HashMap<String,Object> mapOrderDetailContextDTO = (HashMap<String,Object>)paramObj;
        OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO)mapOrderDetailContextDTO.get("orderDetailContextDTO")
        logger.info("FrontFassDisableJumpToDoctorHomeForOrderDetailScript run(); orderDetailContextDTO={}", JsonUtil.toJSONString(orderDetailContextDTO));
        NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
        MainOrderDetailDTO result = orderDetailContextDTO.getResult();

        Map<String, Object> extendMap = result.getExtendMap()

        // 如果是复诊续方接三方的问诊单，禁止跳转到医生主页
        Boolean isFuZhenXuFangSanFangDiag = isFuZhenXuFangSanFangDiag(nethpDiagInfo.getBusinessData());
        if (isFuZhenXuFangSanFangDiag) {
            extendMap.put("forbiddenJumpToDoctorHome", true);
        } else {
            extendMap.put("forbiddenJumpToDoctorHome", false);
        }

    }

    private boolean isFuZhenXuFangSanFangDiag(String businessData) {
        if (StringUtil.isBlank(businessData)) {
            return false;
        }
        JSONObject businessDataJson = JsonUtil.parseObject(businessData);
        JSONObject orderTagsJson = businessDataJson.getJSONObject("orderTags");
        if (Objects.isNull(orderTagsJson)) {
            return false;
        }
        String shieldDoctorHomePage = orderTagsJson.getString("shieldDoctorHomePage");
        // shieldDoctorHomePage == "1" 代表是复诊续方三方问诊单
        return Objects.equals("1", shieldDoctorHomePage);
    }
}
