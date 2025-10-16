package com.jd.newnethp.diag.front.center.service.prediagguide.domain;

public enum PreDiagComponentEnum{
    CHECK_CURRENCY(PreDiagComponentModuleEnum.CHECK,"1","preDiagCurrencyCheck","校验-通用校验组件"),
    /* init组件 */
    INIT_NEW_USER(PreDiagComponentModuleEnum.INIT,"1","preDiagNewUserInit","新人初始化"),
    INIT_PATIENT_INFO_LIST(PreDiagComponentModuleEnum.INIT,"2","preDiagPatientInfoListInit","患者档案数据初始化"),
    INIT_ADVICE_CONFIG(PreDiagComponentModuleEnum.INIT,"3","preDiagAdviceConfigInit","配置位信息初始化"),
    INIT_PLUS_BENEFICIAL(PreDiagComponentModuleEnum.INIT,"4","preDiagPlusBeneficialInit","plus权益信息初始化"),
    INIT_SPECIFIC_SKU_PRICE(PreDiagComponentModuleEnum.INIT,"5","preDiagSpecificSkuPriceInit","查询问医生服务价格"),
    INIT_JD_DOCTOR_ADVICE_CONFIG(PreDiagComponentModuleEnum.INIT,"6","preDiagJDDoctorAdviceConfigInit","配置位京东问医生"),

    INIT_DOCTOR_BASE_INFO(PreDiagComponentModuleEnum.INIT,"7","preDiagDoctorBaseInfoInit","查询医生信息"),

    INIT_DRUG_INFO(PreDiagComponentModuleEnum.INIT,"8","preDiagDrugInfoInit","查询药品用法用量信息"),
    INIT_SKU_INFO(PreDiagComponentModuleEnum.INIT,"9","preDiagSkuInfoInit","查询sku信息"),

    INIT_SKU_PRICE_INFO(PreDiagComponentModuleEnum.INIT,"10","preDiagSkuPriceInit","查询sku价格信息"),

    INIT_PATIENT_MEDICAL_REPORT_INFO(PreDiagComponentModuleEnum.INIT,"11","preDiagMedicalReportInit","体检报告解读初始化组件"),

    INIT_AI_ASSISTANT_PATIENT_INFO(PreDiagComponentModuleEnum.INIT,"12","preDiagAiAssistantPatientDataInit","患者数据初始化组件"),
    INIT_PATIENT_INFO_BY_PID(PreDiagComponentModuleEnum.INIT,"13","preDiagPatientDataByPidInit","患者数据通过pid初始化组件"),

    INIT_PAT_INFO_REPORT_INFO(PreDiagComponentModuleEnum.INIT,"14","preDiagPatInfoReportInit","检后接互医极速问诊初始化组件"),
    INIT_ROBOT_DISEASE_DESC(PreDiagComponentModuleEnum.INIT,"14","preDiagRobotDiseaseDescInit","机器人4.0引导来预问诊主诉初始化组件"),

    INIT_DOCTOR_SKU_INFO_BY_SKU_ID(PreDiagComponentModuleEnum.INIT,"15","preDiagDoctorSkuInfoInit","查询医生服务信息"),

    INIT_DIAG_ORDER_INFO(PreDiagComponentModuleEnum.INIT,"16","preDiagDiagOrderInit","查询问诊单"),

    INIT_DIAG_ORDER_DEFAULT_PATIENT_INFO(PreDiagComponentModuleEnum.INIT,"17","preDiagDiagOrderDefaultPatientInit","问诊单默认选患者"),
    INIT_DIAG_DOCTOR_WAIT_RECEPT(PreDiagComponentModuleEnum.INIT,"18","preDiagWaitDoctorReceptInit","查询医生和大盘同级别医生待接诊等待时间"),
    INIT_DRUG_SKU_INFO(PreDiagComponentModuleEnum.INIT,"19","preDiagDrugSkuInfoInit","查询药品sku信息"),
    INIT_DRUG_ORDER_QUERY(PreDiagComponentModuleEnum.INIT,"20","preDiagOrderQueryInit","查询进行中问诊单信息"),

    INIT_DOCTOR_PATIENT_RELATION(PreDiagComponentModuleEnum.INIT,"21","preDiagDoctorPatientRelationInit","查询医患历史问诊单信息"),
    INIT_CHIEF_COMPLAINT_QUERY(PreDiagComponentModuleEnum.INIT,"22","preDiagChiefComplaintInit","查询主诉"),

    INIT_DIAG_BENEFICIAL_INFO(PreDiagComponentModuleEnum.INIT,"23","preDiagBeneficialInit","用户权益信息"),

    INIT_CHIEF_QUERY_PRESCRIPTION(PreDiagComponentModuleEnum.INIT,"24","PreDiagQueryPrescriptionInit","查询处方信息"),
    /**
     * 查询定向问诊猜你想问
     */
    INIT_DIRECTED_DIAG_GUESSASK_QUERY(PreDiagComponentModuleEnum.INIT,"25","preDiagDirectedGuessAskInit","查询定向问诊猜你想问"),
    INIT_PREDIAG_MEDICALPROMISE_REPORTID(PreDiagComponentModuleEnum.INIT,"26","preDiagMedicalPromiseInit","检验单患者信息初始化组件"),

    INIT_PRE_DIAG_DIGITAL_DOCTOR(PreDiagComponentModuleEnum.INIT,"27","preDiagDigitalDoingServiceInit","医生数字人"),
    INIT_PRE_DIAG_DIGITAL_DIAG(PreDiagComponentModuleEnum.INIT,"28","preDiagDigitalRecentDiagInit","医患最新单"),

    INIT_PRE_DIAG_DIGITAL_DOCTOR_SERVICE(PreDiagComponentModuleEnum.INIT,"29","preDiagDoctorServiceInfoInit","数字人医生服务信息"),
    INIT_PRE_DIAG_DIGITAL_DOING_DIAG(PreDiagComponentModuleEnum.INIT,"30","preDiagDigitalDoingDiagInit","数字人医生进行中问诊"),
    INIT_PRE_DIAG_DIGITAL_DOING_PRIVATE(PreDiagComponentModuleEnum.INIT,"31","preDiagDigitalDoingPrivateInit","数字人医生进行中私人医生"),
    INIT_PRE_DIAG_DIGITAL_DOING_SURVEY(PreDiagComponentModuleEnum.INIT,"32","preDiagDigitalDoingSurveyInit","数字人医生进行中随访"),
    INIT_PRE_DIAG_DIRECTED_DIAG(PreDiagComponentModuleEnum.INIT,"33","preDiagDirectedRecentDiagInit","医患最新单-定向图文"),

    INIT_DIAG_ORDER_INFO_V2(PreDiagComponentModuleEnum.INIT,"34","preDiagDiagOrderInitV2","查询问诊单-根据最新单"),

    INIT_DIAG_SKIN_ALLERGY_BENEFICIAL_INFO(PreDiagComponentModuleEnum.INIT,"35","preDiagSkinAllergyBeneficialInit","皮肤过敏季权益信息查询"),

    INIT_DIAG_SKIN_ALLERGY_ORDER_INFO(PreDiagComponentModuleEnum.INIT,"36","preDiagSkinAllergyDiagOrderInit","皮肤过敏季权益信息查询"),
    QUICK_REPROT_INIT(PreDiagComponentModuleEnum.INIT,"37","preDiagUserQuickReportInit","查询最近七天患者的报告"),

    INIT_CHECK_DAY_INFO(PreDiagComponentModuleEnum.INIT,"38","preDiagCheckDayInit","检查是否白天"),

    /**
     * 初始化多次卡服务信息
     */
    INIT_MULTI_USE_CARD_SERVICE(PreDiagComponentModuleEnum.INIT,"39","preDiagMultiUseCardServiceInit","初始化多次卡服务信息"),

    /* 流程组件 */
    PROCESS_CURRENCY(PreDiagComponentModuleEnum.PROCESS,"1","preDiagCurrencyProcess","流程-通用配置流程"),
    PROCESS_NON_DOCTOR_GREETING(PreDiagComponentModuleEnum.PROCESS,"2","preDiagNonDoctorGreetingProcess","流程-非医引导语生成"),
    PROCESS_JD_DOCTOR_BACKGROUND_IMG_URL(PreDiagComponentModuleEnum.PROCESS,"3","preDiagJdDoctorBackGroundImgUrlProcess","流程-背景图(非医)"),
    PROCESS_NON_DOCTOR_SYMPTOM(PreDiagComponentModuleEnum.PROCESS,"4","preDiagNonDoctorSymptomProcess","流程-非医主诉"),
    PROCESS_GREETING(PreDiagComponentModuleEnum.PROCESS,"5","preDiagGreetingProcess","流程-引导语生成"),
    PROCESS_SYMPTOM(PreDiagComponentModuleEnum.PROCESS,"6","preDiagSymptomProcess","流程-主诉(非医带猜你想问)"),
    PROCESS_JD_DOCTOR_TITLE_COLOR(PreDiagComponentModuleEnum.PROCESS,"8","preDiagJdDoctorTitleColorProcess","流程-医生title颜色(非医)"),
    PROCESS_SELECT_PATIENT(PreDiagComponentModuleEnum.PROCESS,"10","preDiagSelectPatientProcess","流程-患者档案"),
    PROCESS_AI_AUTO_GUIDE(PreDiagComponentModuleEnum.PROCESS,"11","preDiagAIGuideAutoProcess","流程-ai自动引导"),
    PROCESS_AI_GUIDE_SHOW_CARD(PreDiagComponentModuleEnum.PROCESS,"12","preDiagAIGuideShowCardProcess","流程-ai引导给用户提示"),

    PROCESS_DOCTOR_TITLE_COLOR(PreDiagComponentModuleEnum.PROCESS,"14","preDiagDoctorTitleColorProcess","流程-医生title颜色(医生)"),

    PROCESS_DOCTOR_SYMPTOM(PreDiagComponentModuleEnum.PROCESS,"16","preDiagDoctorSymptomProcess","流程-主诉(医生)"),
    PROCESS_DOCTOR_BACKGROUND_IMG_URL(PreDiagComponentModuleEnum.PROCESS,"18","preDiagDoctorBackGroundImgUrlProcess","流程-背景图(医生流程专用)"),
    PROCESS_DRUG_INFO_SYMPTOM(PreDiagComponentModuleEnum.PROCESS,"17","preDiagDrugInfoProcess","流程-药品用量主治功能等信息"),

    PROCESS_SKU_INFO_SYMPTOM(PreDiagComponentModuleEnum.PROCESS,"19","preDiagSkuInfoProcess","流程-sku信息"),

    PROCESS_DRUG_NON_INDICATION_PROCESS_SYMPTOM(PreDiagComponentModuleEnum.PROCESS,"20","preDiagDrugNonIndicationProcess","流程-药品无主治功能等信息"),

    PROCESS_DEFAULT_DISEASEDESC(PreDiagComponentModuleEnum.PROCESS,"21","preDiagMedicalReportDiseaseDescProcess","流程-默认病情描述)"),
    PROCESS_TRIAGE_DEPARTMENT_INFO(PreDiagComponentModuleEnum.PROCESS,"22","preDiagMedicalReportTriageDepartmentProcess","流程-默认病情描述)"),

    PROCESS_REPORT_INFO(PreDiagComponentModuleEnum.PROCESS,"23","preDiagMedicalReportInfoProcess","流程-报告信息"),

    PROCESS_MAIN_SUIT_INFO(PreDiagComponentModuleEnum.PROCESS,"24","preDiagMainSuitProcess","流程-主诉信息"),

    PROCESS_DIRECTED_GREETING(PreDiagComponentModuleEnum.PROCESS,"25","preDiagDirectedGreetingProcess","流程-定向问诊引导语生成"),
    PROCESS_BENEFICIAL_BIND_DEPT_TIP(PreDiagComponentModuleEnum.PROCESS,"26","beneficialBindDepInfoTipProcess","流程-收费提示"),

    PROCESS_GUESSASK_SYMPTOM(PreDiagComponentModuleEnum.PROCESS,"4","preDiagGuessAskProcess","流程-主诉(猜你想问)"),

    PROCESS_DIRECTED_GREETING_V2(PreDiagComponentModuleEnum.PROCESS,"26","preDiagDirectedGreetingV2Process","流程-定向问诊引导语生成"),

    PROCESS_DRUG_INFO_TIPS_SYMPTOM(PreDiagComponentModuleEnum.PROCESS,"27","preDiagDrugInfoTipsProcess","流程-药品用量主治功能等信息提示"),
    PROCESS_DRUG_INFO_BUTTON_SYMPTOM(PreDiagComponentModuleEnum.PROCESS,"28","preDiagDrugInfoAndButtonProcess","流程-药品用量主治功能等信息与跳转按钮"),
    PROCESS_DRUG_QUERY_SYMPTOM(PreDiagComponentModuleEnum.PROCESS,"29","preDiagSymptomNewProcess","流程-药品咨询购买按钮导诊语"),
    PROCESS_DRUG_CONFIG_DATA(PreDiagComponentModuleEnum.PROCESS,"30","preDiagConfigDataProcess","流程-透传ducc配置信息"),
    PROCESS_PATIENT_BY_PRESCRIPTION(PreDiagComponentModuleEnum.PROCESS,"31","preDiagSelectPatientByPrescriptionProcess","流程-患者档案根据处方查患者信息"),

    PROCESS_DIGITAL_GREETING(PreDiagComponentModuleEnum.PROCESS,"32","preDiagDigitalGreetingProcess","流程-数字人欢迎语生成"),
    PROCESS_PRE_DIAG_DIRECTED_GREETING_V3_PROCESS(PreDiagComponentModuleEnum.PROCESS,"33","preDiagDirectedGreetingV3Process","定向问诊引导语V3"),

    PROCESS_SKIN_ALLERGY_SELECT_PATIENT(PreDiagComponentModuleEnum.PROCESS,"34","preDiagSkinAllergySelectPatientProcess","流程-患者档案-皮肤过敏"),

    /* 能力组件 */
    ABILITY_CURRENCY(PreDiagComponentModuleEnum.ABILITY,"1","preDiagCurrencyAbility","能力-通用能力组件"),
    ABILITY_NON_DOCTOR(PreDiagComponentModuleEnum.ABILITY,"3","preDiagNonDoctorAbility","能力-NonDoctor"),

    /*反参结果处理组件 */
    RESULT_OLD_DATA_TRANSFORMATION(PreDiagComponentModuleEnum.RESULT,"1","preDiagOldDataTransformationResult","反参转换-兼容另一版本的预问诊"),
    ;

    private PreDiagComponentModuleEnum module;
    /**
     */
    private String id;
    /**
     */
    private String name;


    private String desc;


    PreDiagComponentEnum(PreDiagComponentModuleEnum module,String id, String name, String desc) {
        this.module = module;
        this.id = id;
        this.name = name;
        this.desc = desc;
    }

    public PreDiagComponentModuleEnum getModule() {
        return module;
    }

    public void setModule(PreDiagComponentModuleEnum module) {
        this.module = module;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
