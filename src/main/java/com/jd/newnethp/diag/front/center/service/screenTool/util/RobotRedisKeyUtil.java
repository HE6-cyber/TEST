package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.jd.medicine.base.common.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;

/**
 * @author lijinzhao6
 * @description: RobotRedisKeyUtil
 * @date 2024/7/30 10:08
 */
public class RobotRedisKeyUtil {

    private static final String HAS_FILL_SATISFY_SURVEY_USER_REDIS_KEY = "has_fill_satisfy_survey_user_redis_key_%s_%s";
    private static final String HAS_SEND_SATISFY_SURVEY_USER_REDIS_KEY = "has_send_satisfy_survey_user_redis_key_%s_%s";


    public static final String getCurrentStreamChatAttachmentRedisKey(String streamChatId) {
        return String.format("robot4_attachment_redis_key_%s", streamChatId);
    }

    public static String getHasFillSatisfySurveyUserRedisKey(String itemId, String userPin) {
        return String.format(HAS_FILL_SATISFY_SURVEY_USER_REDIS_KEY, itemId, userPin);
    }


    public static String getHasSendSatisfySurveyUserRedisKey(ScreenItemInfo itemInfo) {
        return String.format(HAS_SEND_SATISFY_SURVEY_USER_REDIS_KEY, itemInfo.getScreenItemId(), itemInfo.getPin());
    }

    public static String getUserDialogRoundCountRedisKey(ScreenItemInfo itemInfo) {
        return String.format("user_dialog_round_count_redis_key_%s_%s_%s", itemInfo.getScreenItemId(), itemInfo.getPin(), itemInfo.getSid());
    }

    public static String getCurrentDialogHasCardMessage(String streamChatId) {
        return String.format("current_dialog_has_card_message_redis_key_%s", streamChatId);
    }

    public static String getCurrentMessageStreamChatIdMaterialCardInfo(String streamChatId) {
        return String.format("current_message_stream_chat_id_material_card_info_redis_key_%s", streamChatId);
    }

    public static String getCurrentMessageIsCallShowEnd(String streamChatId) {
        return String.format("current_message_stream_chat_id_is_call_show_end_redis_key_%s", streamChatId);
    }

    public static String getScreenBaseInfoConCurrentLockKey(Long screenItemId, String userPin) {
        return String.format("screen_base_info_concurrent_lock_key_redis_key_%s_%s", screenItemId, userPin);
    }

    public static String getLastConsultSkuRedisKey(String pin, String sid) {
        return "last_consult_sku_redis_key_" + pin + "_" + sid;
    }

    /**
     * 获取用户是否弹过个性化问答缓存key
     */
    public static String getJDHAPPUserIsPopPersonalQueryKey(Long screenItemId, String userPin) {
        return "robot_jdh_app_user_is_pop_personal_query_key_" + screenItemId + "_" + userPin + "_" + DateUtil.getShortDate();
    }

    /**
     * 获取用户是否点击个性化问答key
     */
    public static String getJDHAPPUserIsClickPopPersonalQueryKey(Long screenItemId, String userPin) {
        return "robot_jdh_app_user_is_click_pop_personal_query_key_" + screenItemId + "_" + userPin;
    }

    /**
     * 获取用户是否弹过热门问答缓存key
     */
    public static String getJDHAPPUserIsPopHotQueryKey(Long screenItemId, String userPin) {
        return "robot_jdh_app_user_is_pop_hot_query_key_" + screenItemId + "_" + userPin + "_" + DateUtil.getShortDate();
    }

    /**
     * 获取用户是否弹过热门问答缓存key
     */
    public static String getJDHAPPUserIsPopHotTipKey(Long screenItemId, String userPin) {
        return "robot_jdh_app_user_is_pop_hot_tip_key_" + screenItemId + "_" + userPin + "_" + DateUtil.getShortDate();
    }

    /**
     * 用户推荐过的小贴士
     */
    public static String getJdhAppUserPopHotTipIdKey(Long screenItemId, String userPin) {
        return "robot_jdh_app_user_pop_hot_tip_id_key_" + screenItemId + "_" + userPin;
    }

    /**
     * 获取用户是否弹过心情树洞缓存key
     */
    public static String getJDHAPPUserIsPopMoodHoldKey(Long screenItemId, String userPin) {
        return "robot_jdh_app_user_is_pop_mood_hole_key_" + screenItemId + "_" + userPin + "_" + DateUtil.getShortDate();
    }

    /**
     * 获取用户是否点击心情树洞key
     */
    public static String getJDHAPPUserIsClickPopMoodHoleKey(Long screenItemId, String userPin) {
        return "robot_jdh_app_user_is_click_pop_mood_hole_key_" + screenItemId + "_" + userPin;
    }

    /**
     * 用户推荐过的心情树洞
     */
    public static String getJdhAppUserPopMoodHoleTextKey(Long screenItemId, String userPin) {
        return "robot_jdh_app_user_pop_mood_hole_text_key_" + screenItemId + "_" + userPin;
    }

    /**
     * 获取用户是否弹过内容缓存key
     */
    public static String getKBMYUserIsPopContentKey(Long screenItemId, String userPin) {
        return "robot_kbmy_user_is_pop_content_key_" + screenItemId + "_" + userPin + "_" + DateUtil.getShortDate();
    }


    /**
     * 获取用户是否弹过AI工具缓存key
     */
    public static String getJDHAPPUserIsAiToolKey(Long screenItemId, String userPin) {
        return "robot_jdh_app_user_is_ai_tool_key_" + screenItemId + "_" + userPin;
    }

    /**
     * 获取用户是否弹过二级类型AI工具缓存key
     */
    public static String getJDHAPPUserIsSecondLevelAiToolKey(Long screenItemId, String secondLevel, String userPin) {
        return "robot_jdh_app_user_is_second_level_ai_tool_key_" + screenItemId + "_" + secondLevel + "_" + userPin;
    }


    /**
     * 检测Id维度，最后一条用户query
     *
     * @param screenRecordId
     * @param pin
     * @return
     */
    public static String getScreenRecordLastUserMsgKey(Long screenRecordId, String pin) {
        return "robot_record_last_user_msg_" + screenRecordId + "_" + pin;
    }

    /**
     * 检测Id维度，最后一条用户主诉
     *
     * @param screenRecordId
     * @param pin
     * @return
     */
    public static String getScreenRecordLastChiefComplaintKey(String screenRecordId, String pin) {
        return "robot_record_last_chief_complaint_" + screenRecordId + "_" + pin;
    }

    /**
     * 检测Id维度，SKUId缓存
     *
     * @param screenRecordId
     * @param pin
     * @return
     */
    public static String getScreenRecordLastSkuIdKey(String screenRecordId, String pin) {
        return "robot_record_last_sku_id_" + screenRecordId + "_" + pin;
    }

    /**
     * 缓存当前uuidKey
     *
     * @param pin
     * @param robotUuid
     * @return
     */
    public static String getMsgUuidChiefComplaintKey(String pin, String robotUuid) {
        return "robotCardDoctorJumpComplaint_" + pin + "_" + robotUuid;
    }

    /**
     * 提取sku名称缓存
     *
     * @param skuId
     * @return
     */
    public static String getExtractSkuNameKey(String skuId) {
        return "chatbot_llm_sku_name_extract_" + skuId;
    }

    public static String getStreamChatShowEndLockKey(Long screenRecordId, Long mid) {
        return String.format("robot_streamchat_showend_lock_key_%s_%s", screenRecordId, mid);
    }

    public static String getStreamChatSkuParamsCacheKey(Long screenRecordId, String pin, String skuId) {
        return String.format("robot_streamchat_showend_lock_key_%s_%s_%s", screenRecordId, pin, skuId);
    }


    public static String getCurrentMessageStreamCouponCardInfo(String screenRecordId, String pin) {
        return String.format("current_message_stream_coupon_card_info_redis_key_%s_%s", screenRecordId, pin);
    }

    public static String getCurrentMessageCouponIsCallShowEnd(String screenRecordId, String pin) {
        return String.format("current_message_stream_coupon_is_call_show_end_redis_key_%s_%s", screenRecordId, pin);
    }

    public static String getRobotRecordTurnNum(String screenRecordId, String pin) {
        return String.format("robot_record_turn_num_%s_%s", screenRecordId, pin);
    }

    public static String getRobotRecordTurnNumGlobal(String screenRecordId, String pin) {
        return String.format("robot_record_turn_num_global_%s_%s", screenRecordId, pin);
    }

    /**
     * 获取是否展示过慢病复购提醒弹窗缓存key
     *
     * @param screenItemId 屏ID
     * @param pin          用户pin
     * @param genericName  通用名
     * @return
     */
    public static String getChronicDiseaseRepurchasePopupDisplayCahceKey(Long screenItemId, String pin, String genericName) {
        return "chronic_disease_repurchase_popup_display_" + screenItemId + "_" + pin + "_" + genericName;
    }

    /**
     * 获取慢病复购提醒弹窗时缓存提醒卡片缓存key
     *
     * @param screenItemId 屏ID
     * @param pin          用户pin
     * @param genericName  通用名
     * @return
     */
    public static String getChronicDiseaseRepurchasePopupCacheCardDisplayCahceKey(Long screenItemId, String pin, String genericName) {
        return "chronic_disease_repurchase_popup_cache_card_display_" + screenItemId + "_" + pin + "_" + genericName;
    }

    /**
     * 获取是否展示过慢病复购提醒卡片缓存key
     *
     * @param screenItemId 屏ID
     * @param pin          用户pin
     * @param genericName  通用名
     * @return
     */
    public static String getChronicDiseaseRepurchaseCardDisplayCahceKey(Long screenItemId, String pin, String genericName) {
        return "chronic_disease_repurchase_card_display_" + screenItemId + "_" + pin + "_" + genericName;
    }

    /**
     * 获取是否展示过慢病复购提醒卡片展示次数缓存key
     *
     * @param screenItemId 屏ID
     * @param pin          用户pin
     * @param genericName  通用名
     * @return
     */
    public static String getChronicDiseaseRepurchaseCardDisplayTimesCahceKey(Long screenItemId, String pin, String genericName) {
        return "chronic_disease_repurchase_card_display_times_" + screenItemId + "_" + pin + "_" + genericName;
    }

    /**
     * 获取慢病用药提醒卡片缓存信息key
     *
     * @param pin    用户pin
     * @param drugId 药品id
     * @return
     */
    public static String getChronicDiseaseRepurchaseCardInfoCacheKey(String pin, String drugId) {
        return "chronic_disease_repurchase_card_info_" + pin + "_" + drugId;
    }

    public static String getUserKBMYHasRecommendDPGName(String pin, Long screenItemId) {
        return "user_kbmy_has_recommend_dpg_name_" + pin + "_" + screenItemId;
    }

    public static String getKBMYUserIsPopBestCouponKey(Long screenItemId, String userPin) {
        return "robot_kbmy_user_is_pop_content_best_coupon_key_" + screenItemId + "_" + userPin;
    }

    public static String getKBMYUserIsPopSkuBestCouponKey(Long screenItemId, String userPin) {
        return "robot_kbmy_user_is_pop_content_sku_best_coupon_key_" + screenItemId + "_" + userPin;
    }

    public static String getKBMYUserIsPopMatchDPGKey(Long screenItemId, String userPin) {
        return "robot_kbmy_user_is_pop_match_sku_dpg_key_" + screenItemId + "_" + userPin;
    }

    public static String getKBMYUserIsPopBestCouponInfoKey(Long screenItemId, String userPin) {
        return "robot_kbmy_user_is_pop_content_best_coupon_info_key_" + screenItemId + "_" + userPin;
    }

    public static String getKBMYUserTagListRedisKey() {
        return "chatbot_kbmy_user_tag_list_redis_key";
    }

    /**
     * 获取症状自查补充信息缓存text
     *
     * @param pin
     * @param screenItemId
     * @param screenRecordId
     * @return
     */
    public static String getSelfCheckAppendTextKey(String pin, Long screenItemId, Long screenRecordId) {
        return "robot_selfcheck_appendtext_" + screenItemId + "_" + pin + "_" + screenRecordId;
    }

    /**
     * 获取检测id选中的就诊人数据
     *
     * @param pin
     * @param screenItemId
     * @param screenRecordId
     * @return
     */
    public static String getPatientSelectCacheKey(String pin, Long screenItemId, Long screenRecordId) {
        return "robot_record_patient_select_" + screenItemId + "_" + pin + "_" + screenRecordId;
    }

    /**
     * 补充信息卡片数据缓存
     *
     * @param pin
     * @param screenRecordId
     * @param streamChatId
     * @return
     */
    public static String getAddInfoMsgImgUrlCacheKey(String pin, Long screenRecordId, String streamChatId) {
        return "robot_add_info_msg_" + pin + "_" + screenRecordId + "_" + streamChatId;
    }

    /**
     * 详细问诊标记数据数据
     *
     * @param userPin
     * @param screenRecordId
     * @return
     */
    public static String getDetailedQaInfoCacheKey(String userPin, Long screenRecordId) {
        return "robot_detailed_qa_info_key_" + userPin + "_" + screenRecordId;
    }

    public static String getRecordLastKeywordCacheKey(String userPin, Long screenRecordId) {
        return "robot_record_jdsearch_last_keyword_key_" + userPin + "_" + screenRecordId;
    }


    public static String getChatBotItemConfigCacheKey(Long screenItemId) {
        return "robot_screen_item_info_config_key_" + screenItemId;
    }

    public static String getUserContentListKey(String chatCode, String pin) {
        return "get_User_Content_List_Key_" + chatCode + "_" + pin;
    }

    //用于存储舌诊商品运营库数据
    public static String getTongueDetectionSkusPoolKey() {
        return "robot_hash_tongue_detection_skus_pool";
    }

    public static String getSseUserQueryParamKey(String streamChatId) {
        return "robot_record_get_sse_user_query_param_Key_" + streamChatId;
    }

    public static String getRobotCidQaPoolKey(Long screenItemId) {
        return "robot_cid_qa_pool_" + screenItemId;
    }

    public static String getSkuLlmQuestionKey(Long screenItemId, String skuId, String pin) {
        return "robot_sku_llm_question_" + screenItemId + "_" + pin + "_" + skuId;
    }

    public static String getDetailedQaChiefComplaintInfoKey(Long screenItemId, String detailedQaId) {
        return "robot_detailed_qa_chief_complaint_info_key_" + screenItemId + "_" + detailedQaId;
    }

    public static String getOfflineGuessWantReplyTextRedisKey(Long screenItemId, String skuId, String query) {
        return "robot_offline_guess_want_reply_text_redis_key_" + screenItemId + "_" + skuId + "_" + query;
    }

    public static String getOfflineGuessWantReplyTextRedisKey(Long screenItemId, String query) {
        return "robot_offline_guess_want_reply_text_redis_key_" + screenItemId + "_" + query;
    }

    public static String getNutritionistOpSkuHKey() {
        return "robot_nutritionist_operation_product_skus";
    }

    public static String getRobotChatbotXiaoWeiHowSelectSkuKeyword(String skuKeyword) {
        return "robot_chatbot_xiaowei_how_select_skuKeyword_" + skuKeyword;
    }

    public static String getUserRealFeedbackCardRedisKey(String userPin, Long screenRecordId) {
        return "robot_user_real_feedback_card_redis_key_" + userPin + "_" + screenRecordId;
    }

    public static String getRobotShopGuideSkuMarkRedisKey(String streamChatId, String skuId) {
        return "robot_shop_guide_sku_mark_redis_key_" + streamChatId + "_" + skuId;
    }

    public static String getRobotDoctorDiseaseTestItemSkuPoolKey() {
        return "robot_doctor_disease_test_item_sku_pool";
    }


    public static String getDetailedQaFirstQueryInfoKey(Long screenItemId, String detailedQaId) {
        return "robot_detailed_qa_first_query_info_key_" + screenItemId + "_" + detailedQaId;
    }

    public static String getRecordDeleteLockKey(Long screenItemId, String userPin) {
        return "robot_record_delete_lock_" + screenItemId + "_" + userPin;
    }

    public static String getRobotUserLastDatHasBuySkuRedisKey(String userPin, String skuId) {
        return "robot_user_last_day_has_buy_sku_redis_key_" + userPin + "_" + skuId;
    }
    /**
     * drugContent 槽位结果key
     * @param streamChatId
     * @return
     */
    public static String getRobotDrugContentSlotKey(String streamChatId){
        return "robot_drug_content_slot_key_" + streamChatId;
    }

    /**
     * drugQAContent 槽位结果key
     * @param streamChatId
     * @return
     */
    public static String getRobotDrugQAContentSlotKey(String streamChatId){
        return "robot_drug_qa_content_slot_key_" + streamChatId;
    }

    /**
     * web_search_content 槽位结果key
     * @param streamChatId
     * @return
     */
    public static String getRobotWebSearchContentSlotKey(String streamChatId){
        return "robot_web_search_content_slot_key_" + streamChatId;
    }


    /**
     * 联合用药槽位- 主品: 前5个的药师点评 和疾病标签
     * @param streamChatId
     * @return
     */
    public static String getRobotDrugCombinationContentSlotKey(String streamChatId){
        return "robot_drug_combination_content_slot_key_" + streamChatId;
    }

    /**
     * 联合用药槽位- 主品的所有疾病标签
     * @param streamChatId
     * @return
     */
    public static String getRobotDrugCombinationLabelContentSlotKey(String streamChatId){
        return "robot_drug_combination_label_content_slot_key_" + streamChatId;
    }

    /**
     * 药师信息采集过程-总结
     * @param infoCollectId
     * @return
     */
    public static String getRobotDrugInfoCollectChiefSummaryKey(String infoCollectId){
        return "robot_drug_info_collect_chief_summary_key_" + infoCollectId;
    }
}
