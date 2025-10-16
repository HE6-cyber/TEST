package com.jd.newnethp.diag.front.center.script;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.newnethp.diag.front.center.export.dto.HomePageDepartmentDetailDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.index.IndexService;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 获取首页找医生科室列表
 * 文档：https://joyspace.jd.com/pages/RlJWJr0t5vFkonmeUYQV
 *
 * @author zhangyafeng1
 * @date 2024-04-25 11:30
 */
public class FrontFassGetIndexDepartScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetIndexDepartScript.class);

    private static String sceneCode = "internetHomeDeptList";
    @Autowired
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;
    @Autowired

    private GrayscaleService grayscaleService;
    @Autowired
    private IndexService indexService;

    @Override
    public Object run(Binding binding) {
        Map result = new HashMap<>();
//        String userPin = (String) binding.getVariable("pin");
        String pin = binding.hasVariable("pin") ? (String) binding.getVariable("pin") : null;

        // 先做实验
        // 如果用户未登录，用ip当做pin使用
        String expPin = Objects.nonNull(pin) ? pin : (String) binding.getVariable("ip");
//        String expPin = (String) (binding.hasVariable("pin") ? binding.getVariable("pin") : binding.getVariable("ip"));
        expPin = Objects.nonNull(expPin) ? expPin : UUID.randomUUID().toString();
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(expPin, "pageJdhIndex", null, true);
        logger.info("FrontFassGetIndexDepartScript->run->expPin:{}, grayResult:{}", expPin, JsonUtil.toJSONString(pageTouchstoneResult));
        Integer grayscaleResultInt = pageTouchstoneResult.getGrayscaleResultInt();
        switch (grayscaleResultInt) {
            case 3:
                // 【新样式】+【新科室列表】+老推荐医生列表
            case 4:
                // 【新样式】+【新科室列表】+【新推荐医生列表】,由于这个脚本中只处理科室列表，不涉及样式和推荐列表，所以2、3和4处理的方式相同，1和default处理的方式相同
                List<Map> departList = getDepartList(pin);
                result.put("deptInfoList", departList);
                logger.info("FrontFassGetIndexDepartScript->run->result-new:{}", JsonUtil.toJSONString(result));
                break;
            case 1:
                // 【新样式】+老科室列表+老推荐医生列表
            case 2:
                // 【新样式】+老科室列表+老推荐医生列表
            default:
                // 老样式+老科室列表+老推荐医生列表
                List<HomePageDepartmentDetailDTO> departListOld = getDepartListOld(pin);
                result.put("deptInfoList", departListOld);
                logger.info("FrontFassGetIndexDepartScript->run->result-old:{}", JsonUtil.toJSONString(result));
        }
        result.put("grayLable", pageTouchstoneResult.getLabel());
        return result;
    }

    private List<Map> getDepartList(String userPin) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("pin", userPin);
        paramMap.put("pageNo", 1);
        paramMap.put("pageSize", 30);
//        logger.info("FrontFassGetIndexDepartScript->run->paramMap:{}", JsonUtil.toJSONString(paramMap));
        Map<String, Object> map = unifiedSearchPortalExportRpc.search(sceneCode, paramMap);
        List<Map> deptInfoList = (List<Map>) map.get("deptInfoList");
        if (CollectionUtil.isNotEmpty(deptInfoList)) {
            for (Map itemMap : deptInfoList) {
                Long departId = Long.valueOf((String) itemMap.get("departId"));
                Integer departLevel = Integer.valueOf((String) itemMap.get("departLevel"));
                itemMap.put("diagType", 1);
                itemMap.put("departId", departId);
                itemMap.put("departLevel", departLevel);
                String moreDoctorButtonJumpUrl = null;
                if (Objects.equals(NumberUtil.INTEGER_TWO, departLevel)) {
                    // 二级科室
                    moreDoctorButtonJumpUrl = new StringBuilder("https://m.healthjd.com/s/doctorList/2?departmentId=").append(itemMap.get("firstDepartId")).append("&secondDepartId=").append(departId).toString();;
                } else {
                    // 一级科室
                    moreDoctorButtonJumpUrl = new StringBuilder("https://m.healthjd.com/s/doctorList/2?departmentId=").append(departId).toString();
                }
                itemMap.put("moreDoctorButtonJumpUrl", moreDoctorButtonJumpUrl);
            }
        }
        return deptInfoList;
    }

    private List<HomePageDepartmentDetailDTO> getDepartListOld(String userPin) {
        List<HomePageDepartmentDetailDTO> homePageDepartmentDetailDTOList = indexService.homePageInfoDepartmentDetail(userPin);
        return homePageDepartmentDetailDTOList;
    }
}
