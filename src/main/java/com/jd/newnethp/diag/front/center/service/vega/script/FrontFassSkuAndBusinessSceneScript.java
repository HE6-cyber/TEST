package com.jd.newnethp.diag.front.center.service.vega.script;


import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.Objects;

/**
 * sku和BusinessScene关系脚本
 *
 * @author zhangyafeng1
 * @date 2025-04-02 10:55
 */
public class FrontFassSkuAndBusinessSceneScript extends SingletonScript {
    @Override
    public Object run(Binding binding) {
        Integer serviceType = (Integer) binding.getVariable("serviceType");
        Integer businessType = (Integer) binding.getVariable("businessType");
        String sceneCode = (String) binding.getVariable("sceneCode");
        String tenantId = (String) binding.getVariable("tenantId");
        String businessSource = (String) binding.getVariable("businessSource");
        Boolean isYiZhen = (Boolean) binding.getVariable("isYiZhen");
        if (Objects.isNull(isYiZhen)) {
            isYiZhen = false;
        }

        if (Objects.equals("JD8888", tenantId)) {
            // 公域下
            switch (serviceType) {
                case 1:
                    // 图文类型
                    switch (businessType) {
                        case 0:
                            // 定向场景下
                            switch (sceneCode) {
                                case "basic":
                                    // 普通定向图文场景是67，但如果有义诊，场景值是65
                                    if (isYiZhen) {
                                        return 65;
                                    }
                                    return 67;
                                case "sessionRound":
                                    // 会话轮次定向图文场景是127，但如果有义诊，场景值是66
                                    if (isYiZhen) {
                                        return 66;
                                    }
                                    return 127;
                                case "applyPrescribe":
                                    // 诊后开药门诊
                                    return 294;
                                case "examineMinutely":
                                    // 便捷复诊3轮次
                                    return 128;
                            }
                            break;
                        case 1:
                            // 诊后场景下
                            break;
                        case 2:
                            // 云DTP场景下
                            break;
                        case 3:
                            // 极速场景下
                            break;
                        case 4:
                            // 复诊续方场景下
                            break;
                        case 5:
                            // 购药店送场景下
                            break;
                        case 6:
                            // 员工体检场景下
                            break;
                        case 7:
                            // 药诊店场景下
                            break;
                        case 8:
                            // 家庭服务包场景下
                            switch (sceneCode) {
                                case "privateDoctor":
                                    // 老私人医生
                                    return 70;
                            }
                            break;
                        case 9:
                            // 心理咨询场景下
                            break;
                        case 10:
                            // 京医速诊场景下
                            break;
                        case 11:
                            // 健康咨询场景下
                            break;
                        case 12:
                            // 特需医疗场景下
                            break;
                        case 13:
                            // 专家团队场景下
                            return 14;
                        case 14:
                            // 家庭医生单聊场景下
                            break;
                        case 15:
                            // 家庭医生群聊场景下
                            break;
                        case 16:
                            // 家庭医生极速群聊场景下
                            break;
                        case 17:
                            // 权益服务场景下
                            break;
                        case 18:
                            // 专家会诊场景下
                            break;
                        case 19:
                            // 预约加号场景下
                            break;
                        case 20:
                            // 慢病服务场景下
                            break;
                        case 21:
                            // 合作问诊场景下
                            break;
                        case 22:
                            // 医测量表场景下
                            break;
                        case 23:
                            // 随访sku场景下
                            break;
                        case 24:
                            // 场景下
                            break;
                        case 25:
                            // 场景下
                            break;
                        case 26:
                            // 场景下
                            break;
                        case 27:
                            // 场景下
                            break;
                        case 28:
                            // 场景下
                            break;
                        case 29:
                            // 场景下
                            break;
                        case 30:
                            // 私人医生新父单场景下
                            return 496;
                        case 31:
                            // 测评量表场景下
                            break;
                        case 32:
                            // O2O上门场景下
                            break;
                        case 33:
                            // 场景下
                            break;
                        case 34:
                            // 场景下
                            break;
                        case 36:
                            // 线下开方场景下
                            break;
                    }
                    break;
                case 2:
                    // 视频类型，
                    switch (businessType) {
                        case 0:
                            // 普通定向视频，场景值都是69
                            return 69;
                        case 35:
                            switch (sceneCode) {
                                case "videoScheduleDiag":
                                    // 视频门诊
                                    return 680;
                            }
                            // 门诊服务场景下
                            break;
                    }
                    break;
                case 3:
                    // 电话类型
                    switch (businessType) {
                        case 0:
                            // 普通定向电话，场景值都是68
                            return 68;
                    }
                    break;
                case 4:
                    switch (businessType) {
                        case 19:
                            // 预约加号
                            return 71;
                        case 23:
                            // surveyPlan06  surveyPlan01
                            return 308;
                    }
            }

        }

        return null;
    }
}
