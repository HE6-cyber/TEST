package com.jd.newnethp.diag.front.center.script.homepage;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.homepage.CmpArticleJsfServiceRPC;
import com.jd.newnethp.diag.front.center.service.rpc.homepage.CmpLabelServiceRPC;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.dto.CmpLabelDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lijingyi30
 * @date 2023-09-14 10:18
 */
public class FrontFassHomePageDiseaseTagScript extends SingletonScript {
    public static final String DISEASE_CLASSIFY_TAG_IDS_NEW = "51";
    @Autowired
    private CmpLabelServiceRPC cmpLabelServiceRPC;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassHomePageDiseaseTagScript,run->binding={}", JsonUtil.toJSONString(binding));
        List<CmpLabelDTO> labelDTOList = cmpLabelServiceRPC.getDiseaseClassifyTagByParentId(DISEASE_CLASSIFY_TAG_IDS_NEW);
        logger.info("FrontFassHomePageDiseaseTagScript-->getDiseaseClassifyTag,labelDTOList={}", JsonUtil.toJSONString(labelDTOList));
        Map<String,Object> resMap = new HashMap<>();
        resMap.put("labelDTOList",labelDTOList);
        return resMap;
    }


}
