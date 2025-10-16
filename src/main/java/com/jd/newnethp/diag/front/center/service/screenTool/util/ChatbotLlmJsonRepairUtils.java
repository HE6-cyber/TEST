package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import io.github.haibiiin.json.repair.JSONRepair;
import io.github.haibiiin.json.repair.JSONRepairConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;

/**
 * @ClassName ChatbotLlmJsonRepairUtils
 * @Author gaoyanguo3
 * @Description
 * @Date 20:32 2025/8/15
 **/
@Slf4j
public class ChatbotLlmJsonRepairUtils {

    /**
     * json修复
     *
     * @param jsonContent
     * @return
     */
    public static String repairJson(String jsonContent) {
        try {
            if (StringUtil.isBlank(jsonContent)) {
                return null;
            }
            jsonContent = jsonContent.replace("```json", "").replace("```", "");
            JSONRepairConfig config = new JSONRepairConfig();
            config.enableExtractJSON();
            JSONRepair repair = new JSONRepair(config);
            String correctJSON = repair.handle(jsonContent);
            return correctJSON;
        } catch (Throwable ex) {
            log.error("ChatbotLlmJsonRepairUtils.repairJson json报错 ex", ex);
            return jsonContent;
        }
    }

    public static <T> T repairAndParse(String jsonContent, Class<T> cla) {
        try {
            if (StringUtil.isBlank(jsonContent)) {
                return null;
            }
            jsonContent = jsonContent.replace("```json", "").replace("```", "");
            JSONRepairConfig config = new JSONRepairConfig();
            config.enableExtractJSON();
            JSONRepair repair = new JSONRepair(config);
            String correctJSON = repair.handle(jsonContent);
            return JsonUtil.parseObject(correctJSON, cla);
        } catch (Throwable ex) {
            log.error("ChatbotLlmJsonRepairUtils.repairAndParse ex", ex);
            return null;
        }
    }
}
