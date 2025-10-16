package com.jd.newnethp.diag.front.center.script.screen.sse._170;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.drug.BpDrugInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.query.DrugDetailInfoQueryDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugDetailInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;

/**
 * 170 离线生成药师欢迎语
 * 根据drugId查询药品信息
 * 根据通用名、功能主治、适用人群 调用大模型获取欢迎语
 * 缓存 drugId-欢迎语  数据
 */
public class FrontFassRobotPharmacistWelComText_170Vega extends SingletonScript {

    @Resource
    private JimRedisService jimRedisAiRobotService;

    @Autowired
    private ExecutorService commonThreadPoolTaskExecutor;

    @Autowired
    private ShanHeLlmRpcService shanHeLlmRpcService;

    /**
     * 批量查询药品信息
     */
    @Autowired
    private BpDrugInfoExportRpc bpDrugInfoExportRpc;

    private static final String PHARMACIST_WELCOME_TEXT_DRUG = "pharmacist_welcome_text_drug_key_";


    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotPharmacistWelComText_170Vega-->run start, binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        try {
            Integer num = 0;
            List<Long> errorDrugIdList = new ArrayList<>();
            List<Long> drugIdList =  (List<Long>) binding.getVariable("drugIdList");
            if (CollectionUtil.isEmpty(drugIdList)) {
                return null;
            }
            for (Long drugId : drugIdList) {
                try {
                    // 根据drugId查询药品信息
                    DrugDetailInfoQueryDTO dto = new DrugDetailInfoQueryDTO();
                    dto.setDrugId(drugId);
                    dto.setQueryTextField(true);
                    // 查询药品库信息
                    DrugDetailInfoDTO drugDetailInfoDTO = bpDrugInfoExportRpc.getBpDrugDetailInfoNew(dto);
                    if (drugDetailInfoDTO == null || MapUtils.isEmpty(drugDetailInfoDTO.getDrugInfoMap())) {
                        logger.info("FrontFassRobotPharmacistWelComText_170Vega-->run end, drugId={},药品库无数据", drugId);
                        continue;
                    }
                    Map<String, String> drugInfoMap = drugDetailInfoDTO.getDrugInfoMap();

                    // 如果通用名或功能主治两个中只要有一个没有数据，就走兜底
                    if (StringUtil.hasBlank(drugInfoMap.get("genericName"), drugInfoMap.get("indicationsBrief"))) {
                        logger.info("FrontFassRobotPharmacistWelComText_170Vega-->run end, drugId={},缺少通用名或功能主治", drugId);
                        continue;
                    }
                    // 根据通用名、功能主治、适用人群 调用大模型获取欢迎语
                    List<String> paramList = new ArrayList<>();
                    paramList.add(drugInfoMap.get("genericName"));
                    paramList.add(drugInfoMap.get("indicationsBrief"));
                    paramList.add(drugInfoMap.get("suitableCrowd"));
                    getWelComText(drugId, paramList);
                    num++;
                }catch (Exception e){
                    logger.error("FrontFassRobotPharmacistWelComText_170Vega-->run exception:", e);
                    errorDrugIdList.add(drugId);
                }
            }
            result.put("num", num);
            result.put("errorDrugIdList", errorDrugIdList);
            logger.info("FrontFassRobotPharmacistWelComText_170Vega-->run end, result={}", JsonUtil.toJSONString(result));
            return result;
        } catch (Throwable throwable) {
            logger.error("FrontFassRobotPharmacistChangeGuess_170Vega -> run error", throwable);
        }
        return result;
    }

    private void asyncBuildWelComText(Long drugId, List<String> paramList) {
        // 根据通用名、功能主治、适用人群 调用大模型获取欢迎语
        commonThreadPoolTaskExecutor.submit(new Runnable() {
            @Override
            public void run() {
                getWelComText(drugId, paramList);
            }
        });
    }

    private void getWelComText(Long drugId, List<String> paramList) {
        try {
            // 调用大模型，对ai猜你想问进行加工
            ShanHeLlmCompletionsRequest request = new ShanHeLlmCompletionsRequest();
            request.setAppId(590L);
            request.setAppToken("7DEB3CB6BD1A7A1D8FA30D6E87911705");
            request.setQuery(JsonUtil.toJSONString(paramList));
            try {
                ShanHeLlmCompletionsDto dto = shanHeLlmRpcService.llmCompletionsCall(request);
                logger.info("FrontFassRobotPharmacistWelComText_170Vega-->run end, dto={}", JsonUtil.toJSONString(dto));
                // 将大模型加工结果进行缓存
                if (Objects.nonNull(dto) && CollectionUtil.isNotEmpty(dto.getChoices())) {
                    String msgContent = dto.getChoices().get(0).getMessage().getContent();
                    if (StringUtil.isNotEmpty(msgContent)) {
                        Map<String, String> llmMap = JsonUtil.parseObject(msgContent,  Map.class);
                        logger.info("FrontFassRobotPharmacistWelComText_170Vega-->getWelComText end, llmMap={}", JsonUtil.toJSONString(llmMap));
//                     缓存 drugId-欢迎语  数据
                        jimRedisAiRobotService.set(PHARMACIST_WELCOME_TEXT_DRUG + drugId, JsonUtil.toJSONString(llmMap));
                    }
                }
            }catch (Exception e){
                logger.error("FrontFassRobotPharmacistWelComText_170Vega-->getWelComText exception:", e);
            }
        }catch (Exception e){
            logger.error("FrontFassRobotPharmacistWelComText_170Vega-->getWelComText exception:", e);
        }
    }
}
