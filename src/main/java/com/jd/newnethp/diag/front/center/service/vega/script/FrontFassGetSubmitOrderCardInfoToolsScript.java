package com.jd.newnethp.diag.front.center.service.vega.script;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 获取提单卡情况
 *
 * @author zhangyafeng1
 * @date 2024-06-07 22:37
 */
public class FrontFassGetSubmitOrderCardInfoToolsScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetSubmitOrderCardInfoToolsScript.class);

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        try {
            logger.info("FrontFassGetSubmitOrderCardInfoToolsScript->dealInquiryGuideScene->start");
            dealInquiryGuideScene();
            logger.info("FrontFassGetSubmitOrderCardInfoToolsScript->dealInquiryGuideScene->dealInquiryGuideScene end");
            dealSubmitOrderCard();
            logger.info("FrontFassGetSubmitOrderCardInfoToolsScript->dealInquiryGuideScene->dealSubmitOrderCard end");
        } catch (Exception e) {
            logger.error("FrontFassGetSubmitOrderCardInfoToolsScript->run->业务异常", e);
        }
        Map map = new HashMap();
        return map;
    }

    private void dealInquiryGuideScene() {

//        Map map = new HashMap();
        String str = "[\"pre_diag_guide_scene_config_defaultProDiagGuide\",\"pre_diag_guide_scene_config_defaultProDiagGuide_1\",\"pre_diag_guide_scene_config_finalDefault\",\"pre_diag_guide_scene_config_inquiryGuideScene12\",\"pre_diag_guide_scene_config_inquiryGuideScene12_1\",\"pre_diag_guide_scene_config_inquiryGuideScene2\",\"pre_diag_guide_scene_config_inquiryGuideScene27\",\"pre_diag_guide_scene_config_inquiryGuideScene31\",\"pre_diag_guide_scene_config_inquiryGuideScene42\",\"pre_diag_guide_scene_config_inquiryGuideScene43\",\"pre_diag_guide_scene_config_inquiryGuideScene44\",\"pre_diag_guide_scene_config_inquiryGuideScene45\",\"pre_diag_guide_scene_config_inquiryGuideScene46\",\"pre_diag_guide_scene_config_inquiryGuideScene47\",\"pre_diag_guide_scene_config_inquiryGuideScene48\",\"pre_diag_guide_scene_config_inquiryGuideScene49\",\"pre_diag_guide_scene_config_inquiryGuideScene5\",\"pre_diag_guide_scene_config_inquiryGuideScene50\",\"pre_diag_guide_scene_config_inquiryGuideScene51\",\"pre_diag_guide_scene_config_inquiryGuideScene52\",\"pre_diag_guide_scene_config_inquiryGuideScene53\",\"pre_diag_guide_scene_config_inquiryGuideScene54\",\"pre_diag_guide_scene_config_inquiryGuideScene55\",\"pre_diag_guide_scene_config_inquiryGuideScene55_1\",\"pre_diag_guide_scene_config_inquiryGuideScene55_2\",\"pre_diag_guide_scene_config_inquiryGuideScene56\",\"pre_diag_guide_scene_config_inquiryGuideScene57\",\"pre_diag_guide_scene_config_inquiryGuideScene58\",\"pre_diag_guide_scene_config_inquiryGuideScene60\",\"pre_diag_guide_scene_config_inquiryGuideScene61\",\"pre_diag_guide_scene_config_inquiryGuideScene63\",\"pre_diag_guide_scene_config_inquiryGuideScene64\",\"pre_diag_guide_scene_config_inquiryGuideScene65\",\"pre_diag_guide_scene_config_inquiryGuideScene66\",\"pre_diag_guide_scene_config_inquiryGuideScene67\",\"pre_diag_guide_scene_config_inquiryGuideScene68\",\"pre_diag_guide_scene_config_inquiryGuideScene68_1\",\"pre_diag_guide_scene_config_inquiryGuideScene70\",\"pre_diag_guide_scene_config_inquiryGuideScene70_1\",\"pre_diag_guide_scene_config_inquiryGuideScene72\",\"pre_diag_guide_scene_config_inquiryGuideScene73\",\"pre_diag_guide_scene_config_inquiryGuideScene74\",\"pre_diag_guide_scene_config_inquiryGuideScene76\",\"pre_diag_guide_scene_config_inquiryGuideScene77\",\"pre_diag_guide_scene_config_inquiryGuideScene78\",\"pre_diag_guide_scene_config_inquiryGuideScene80\",\"pre_diag_guide_scene_config_inquiryGuideScene81\",\"pre_diag_guide_scene_config_inquiryGuideScene82\",\"pre_diag_guide_scene_config_inquiryGuideScene83\",\"pre_diag_guide_scene_config_inquiryGuideScene84\",\"pre_diag_guide_scene_config_inquiryGuideScene85\"]";
        List<String> keyList = JsonUtil.parseArray(str, String.class);
        if (CollectionUtil.isEmpty(keyList)) {
            logger.info("FrontFassGetSubmitOrderCardInfoToolsScript->dealInquiryGuideScene->json转化失败");
        }

        List<String> valueList = new ArrayList<>();
        for (String key : keyList) {
            String duccValue = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, key);
            duccValue = duccValue.replaceAll("\n", "").replaceAll("\r", "");
            String resStr = key + "=" + duccValue;
            valueList.add(resStr);
        }

        writeToFile(valueList, "/export/Logs/newnethp-diag-front-center/inquiryGuideScene.txt");
    }
    private void dealSubmitOrderCard() {
//        Map map = new HashMap();
        String str = "[\"submit_order_card_info_0\",\"submit_order_card_info_1\",\"submit_order_card_info_101\",\"submit_order_card_info_103\",\"submit_order_card_info_104\",\"submit_order_card_info_105\",\"submit_order_card_info_106\",\"submit_order_card_info_107\",\"submit_order_card_info_108\",\"submit_order_card_info_109\",\"submit_order_card_info_110\",\"submit_order_card_info_111\",\"submit_order_card_info_112\",\"submit_order_card_info_113\",\"submit_order_card_info_113_night\",\"submit_order_card_info_114\",\"submit_order_card_info_115\",\"submit_order_card_info_116\",\"submit_order_card_info_117\",\"submit_order_card_info_117_1\",\"submit_order_card_info_118\",\"submit_order_card_info_118_psychology\",\"submit_order_card_info_118_psychology_haveSeenDoctor\",\"submit_order_card_info_118_psychology_haveSeenDoctor_night\",\"submit_order_card_info_118_psychology_intentId_1001\",\"submit_order_card_info_118_psychology_intentId_1007\",\"submit_order_card_info_118_psychology_intentId_1008\",\"submit_order_card_info_118_psychology_intentId_other\",\"submit_order_card_info_118_psychology_notSeenDoctor\",\"submit_order_card_info_118_psychology_notSeenDoctor_night\",\"submit_order_card_info_118_skin\",\"submit_order_card_info_118_skin_1\",\"submit_order_card_info_118_skin_2\",\"submit_order_card_info_118_skin_3\",\"submit_order_card_info_118_skin_night\",\"submit_order_card_info_118_streamline_b\",\"submit_order_card_info_118_streamline_c\",\"submit_order_card_info_119\",\"submit_order_card_info_120\",\"submit_order_card_info_121\",\"submit_order_card_info_121_skin\",\"submit_order_card_info_122\",\"submit_order_card_info_123\",\"submit_order_card_info_124\",\"submit_order_card_info_125\",\"submit_order_card_info_126\",\"submit_order_card_info_127\",\"submit_order_card_info_128\",\"submit_order_card_info_129\",\"submit_order_card_info_130\",\"submit_order_card_info_131\",\"submit_order_card_info_132\",\"submit_order_card_info_132_1\",\"submit_order_card_info_132_2\",\"submit_order_card_info_132_3\",\"submit_order_card_info_132_night\",\"submit_order_card_info_133\",\"submit_order_card_info_134\",\"submit_order_card_info_135\",\"submit_order_card_info_136\",\"submit_order_card_info_137\",\"submit_order_card_info_138\",\"submit_order_card_info_139\",\"submit_order_card_info_140\",\"submit_order_card_info_141\",\"submit_order_card_info_141_night\",\"submit_order_card_info_142\",\"submit_order_card_info_143\",\"submit_order_card_info_144\",\"submit_order_card_info_145\",\"submit_order_card_info_146\",\"submit_order_card_info_147\",\"submit_order_card_info_148\",\"submit_order_card_info_149\",\"submit_order_card_info_15\",\"submit_order_card_info_150\",\"submit_order_card_info_151\",\"submit_order_card_info_152\",\"submit_order_card_info_153\",\"submit_order_card_info_155\",\"submit_order_card_info_156\",\"submit_order_card_info_157\",\"submit_order_card_info_157_night\",\"submit_order_card_info_158\",\"submit_order_card_info_159\",\"submit_order_card_info_160\",\"submit_order_card_info_161\",\"submit_order_card_info_162\",\"submit_order_card_info_163\",\"submit_order_card_info_164\",\"submit_order_card_info_165\",\"submit_order_card_info_166\",\"submit_order_card_info_167\",\"submit_order_card_info_170\",\"submit_order_card_info_171\",\"submit_order_card_info_172\",\"submit_order_card_info_173\",\"submit_order_card_info_174\",\"submit_order_card_info_175\",\"submit_order_card_info_176\",\"submit_order_card_info_177\",\"submit_order_card_info_178\",\"submit_order_card_info_179\",\"submit_order_card_info_18\",\"submit_order_card_info_19\",\"submit_order_card_info_21\",\"submit_order_card_info_22\",\"submit_order_card_info_23\",\"submit_order_card_info_24\",\"submit_order_card_info_25\",\"submit_order_card_info_26\",\"submit_order_card_info_37\",\"submit_order_card_info_39\",\"submit_order_card_info_41\",\"submit_order_card_info_42\",\"submit_order_card_info_53\",\"submit_order_card_info_55\",\"submit_order_card_info_60\",\"submit_order_card_info_62\",\"submit_order_card_param_processor_118\",\"submit_order_card_param_processor_121\",\"temp_submit_order_card_info_15\",\"tmp_submit_order_card_info_21\"]";
        List<String> keyList = JsonUtil.parseArray(str, String.class);
        if (CollectionUtil.isEmpty(keyList)) {
            logger.info("FrontFassGetSubmitOrderCardInfoToolsScript->dealSubmitOrderCard->json转化失败");
        }

        List<String> valueList = new ArrayList<>();
        for (String key : keyList) {
            String duccValue = duccUtil.getStringConfig(DuccResource.SUBMIT_ORDER_CARD_GROUP, key);
            try {
                duccValue = duccValue.replaceAll("\n", "").replaceAll("\r", "");
                String resStr = key + "=" + duccValue;
                valueList.add(resStr);
            } catch (Exception e) {
                logger.info("FrontFassGetSubmitOrderCardInfoToolsScript->dealSubmitOrderCard->key:{}, duccValue:{}", key, duccValue);
            }
        }

        writeToFile(valueList, "/export/Logs/newnethp-diag-front-center/submitOrderCard.txt");
    }

    private void writeToFile(List<String> list, String filePath) {
        try {
            // 将 List<String> 写入文件
            Files.write(Paths.get(filePath), list, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            logger.error("FrontFassGetSubmitOrderCardInfoToolsScript->writeToFile->业务异常, 生成文件失败", e);
        }
    }
}
