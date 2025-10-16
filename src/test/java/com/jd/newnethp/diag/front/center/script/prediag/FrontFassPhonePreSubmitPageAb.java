package com.jd.newnethp.diag.front.center.script.prediag;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 通过试金石AB区分页面UI的模块顺序
 * 患者信息楼层：PatientInfo
 * 病情描述楼层：DiseaseDetail
 * 预约信息楼层：AppointmentInfo
 *
 */
public class FrontFassPhonePreSubmitPageAb extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    public Object run(Binding binding) {
        Object businessType = binding.getVariable("businessType");
        logger.info("FrontFassPhonePreSubmitPageAb script binging={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();

        if (Objects.isNull(binding.getVariable("pin"))) {
            logger.info("FrontFassPhonePreSubmitPageAb script pin is null");
            result.put("componentList",this.defaultPageComponentSort());
            return result;
        }
        // 新私人医生步骤
        if(Objects.equals(businessType,"1")){
            logger.info("FrontFassPhonePreSubmitPageAb script newPrivate");
            result.put("componentList",this.defaultPageComponentSort());
            return result;
        }

        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(binding.getVariable("pin").toString(), GrayscaleConstants.PHONE_PRE_SUBMIT_PAGE_AB, null, true);
        result.put("abResult", pageTouchstoneResult);
        if (pageTouchstoneResult.getGrayscaleResultBool()) {
            result.put("componentList", this.newPageComponentSort());
        } else {
            result.put("componentList", this.defaultPageComponentSort());
        }

        logger.info("FrontFassPhonePreSubmitPageAb script result={}", JsonUtil.toJSONString(result));
        return result;

    }

    /**
     * 获取默认页面组件顺序
     */
    private List<String> defaultPageComponentSort() {
        List<String> defaultSort = new LinkedList<>();
        defaultSort.add("AppointmentInfo");
        defaultSort.add("PatientInfo");
        defaultSort.add("DiseaseDetail");
        return defaultSort;
    }

    /**
     * 获取默认页面组件顺序
     */
    private List<String> newPageComponentSort() {
        List<String> newSort = new LinkedList<>();
        newSort.add("PatientInfo");
        newSort.add("DiseaseDetail");
        newSort.add("AppointmentInfo");
        return newSort;
    }
}
