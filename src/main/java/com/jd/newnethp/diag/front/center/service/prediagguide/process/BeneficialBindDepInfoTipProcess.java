package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DepartmentInfoDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

/**
 * 头部提示
 * @Author liliting1
 * @Date 2024/3/12
 * @Description:
 * @Version 1.0
 */
@Component
public class BeneficialBindDepInfoTipProcess extends AbstractPreDiagGuideCodeProcessComponent{

    @Autowired
    private ContentReplacementUtil contentReplacementUtil;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_BENEFICIAL_BIND_DEPT_TIP;
    }

    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        List<String> deptName = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.BENEFICIAL_DEPARTMENTNAME_LIST, List.class);
        if (CollectionUtil.isEmpty(deptName)){
            return null;
        }
        String action = getAction(config);
        String tipText = config.getString(PreDiagGuideConstant.TEXT);
        Map<String, Object> textEnvMap = Maps.newHashMap();
        StringBuilder deptStr = new StringBuilder();
        for (String s : deptName) {
             deptStr.append(s).append(",");
        }
        String substring = deptStr.substring(0, deptStr.lastIndexOf(","));
        textEnvMap.put(PreDiagGuideConstant.BENEFICIAL_DEPARTMENTNAME_LIST,substring);
        String text = contentReplacementUtil.getContentByScript(textEnvMap,tipText);
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(text)
                .build();
        ConcurrentMap<String,Object> extendData = config.getObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA, new TypeReference<ConcurrentMap<String, Object>>(){});
        processComponentModel.putAllExtendData(extendData);
        return processComponentModel;
    }

    public static void main(String[] args) {
        String s = "djwijdjwidjio,dwijdio,";
        System.out.println(s.substring(0,s.lastIndexOf(",")));
    }
}
