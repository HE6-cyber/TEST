package com.jd.newnethp.diag.front.center.service.prediagguide.domain;

public class PreDiagGuideConstant {



    /**
     * 预问诊场景配置
     */
    public static String PRE_DIAG_GUIDE_SCENE_CONFIG_PROFIX = "pre_diag_guide_scene_config_";

    /**
     * 预问诊场景依赖关系配置
     */
    public static String PRE_DIAG_GUIDE_DEPENDENCIES_CONFIG = "pre_diag_guide_dependencies_config";

    /**
     * 预问诊超时时长
     */
    public static String PRE_DIAG_GUIDE_TIMEOUT_CONFIG = "pre_diag_guide_timeout_config";

    /**
     * 通用组件超时时长
     */
    public static String COMMON_TIMEOUT_CONFIG = "common_timeout_config";

    /**
     * 预问诊场景降级配置
     */
    public static String PRE_DIAG_GUIDE_SCENE_DEMOTION_CONFIG = "pre_diag_guide_scene_demotion_config";


    public static String COMPONENT_CONFIG = "config";


    /**
     * 运行时数据-functionId
     */
    public static final String EXECUTE_PARAM_FUNCTION_ID = "functionId";

    /**
     * 运行时数据-executeBeanName
     */
    public static final String EXECUTE_PARAM_EXECUTE_BEAN_NAME = "executeBeanName";

    /**
     * 路由匹配参数
     */
    public static final String PARAM_ROUTE_INQUIRY_GUIDE_SCENE = "inquiryGuideScene";

    //-----------------------------contextParamKey------------
    /**
     * 是否有猜你想问
     */
    public static final String CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK = "haveGuessAsk";

    /**
     * 猜你想问查询类型('1'代表同时查运营端配置和AI，'2'代表只查询运营端配置)
     */
    public static final String CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE = "guessAskQueryType";

    /**
     * 配置位信息
     */
    public static final String CONTEXT_PARAM_ADVICE_ASSOCIATE = "adviceAssociateDTO";

    /**
     * 配置位信息-跑马灯配置
     */
    public static final String CONTEXT_PARAM_ADVICE_ASSOCIATE_DYNAMIC_INFO = "dynamicInfo";

    /**
     * channel
     */
    public static final String CHANNEL = "channel";
    /**
     * channel
     */
    public static final String CONFIG_TYPE = "configType";
    /**
     * material
     */
    public static final String MATERIAL = "material";

    public static final String PAGE_FROM = "pageFrom";

    public static final String QYERY_WORD = "queryWord";

    /**
     * configId
     */
    public static final String CONFIG_ID = "configId";

    /**
     * 极速预问诊大盘下细分场景key
     */
    public static final String QUICK_ANSWER_SCENE = "quickAnswerScene";

    /**
     * 极速预问诊大盘下细分场景: 值wechatSearch微信搜索极速预问诊细分场景
     */
    public static final String QUICK_ANSWER_SCENE_WECHAT_SEARCH = "WechatSearch";

    /**
     * 是否配置了服务介绍卡片
     */
    public static final String CONTEXT_PARAM_ADVICE_HAVA_SERVICE_INTRODUCE_CARD = "haveServiceIntroduceCard";

    /**
     * 预问诊导诊语头图url配置key
     */
    public static final String INTRODUCE_CARD_URL = "IntroduceCardUrl";

    /**
     * 医生skuId
     */
    public static final String CONTEXT_PARAM_DOCTOR_SKU_ID = "skuId";

    /**
     * 医生id
     */
    public static final String CONTEXT_PARAM_DOCTOR_ID = "doctorId";

    /**
     * 租户
     */
    public static final String CONTEXT_PARAM_TENANT_TYPE = "tenantType";

    /**
     * 医生详情
     */
    public static final String CONTEXT_PARAM_DOCTOR_BASE_INFO = "doctorBaseInfo";

    /**
     * 诊后病历资料
     */
    public static final String CONTEXT_PARAM_MEDICAL_RECORD_INFORMATION = "medicalRecordReview";



    //-----------------------------------配置key

    /**
     * 组件内 拓展参数ducc  key attr
     */
    public static final String PROCESS_ATTR = "attr";

    /**
     * 组件内 拓展参数ducc  key action
     */
    public static final String ACTION = "action";

    /**
     * 流程组件extendData
     */
    public static final String PROCESS_EXTEND_DATA = "extendData";

    /**
     * 能力
     */
    public static final String ABILITY = "ability";

    /**
     * 导诊语文案
     */
    public static final String TEXT = "text";

    /**
     * 选择患者
     */
    public static final String SELECT_PATIENT = "selectPatient";

    /**
     * 创建患者
     */
    public static final String CREATE_PATIENT = "createPatient";


    /**
     * 卡片场景
     */
    public static final String CARD_BUSINESS_SCENE = "cardBusinessScene";

    /**
     * 提单场景
     */
    public static final String SUBMIT_ORDER_BUSINESS_SCENE = "submitOrderBusinessScene";

    /**
     * 是否出历史主诉
     */
    public static final String IS_HIDE_HISTORY_DISEASE_DESC = "isHideHistoryDiseaseDesc";

    /**
     * 流程处理
     */
    public static final String BUSINESS_PROCESS = "businessProcess";

    /**
     * 自动提单
     */
    public static final String AUTO_SUBMIT_ORDER = "autoSubmitOrder";

    /**
     * 自动提单主诉文案
     */
    public static final String AUTO_SUBMIT_ORDER_TEXT = "autoSubmitOrderText";

    /**
     * 医生
     */
    public static final String DOCTOR_TEXT = "doctorText";

    /**
     * 最新单是复诊续方(10004)、购药店送(10005)、员工体检(10006)、药诊店(10007)、私人医生(10008)、豫中医健康咨询(10011)、豫中医特需医疗(10012）
     */
    public static final String DOCTOR_NON_DIAG_TYPE_TEXT = "doctorNonDiagTypeText";

    /**
     * https://joyspace.jd.com/pages/gUvvCgRHzjNjVkwXw6xt  根据医患是否存在医患关系
     * 决定导诊语和流程auto 导诊语走B桶的需要调整
     */
    public static final String DOCTOR_BASE_TEXT = "doctorBaseText";
    /**
     * 非医
     */
    public static final String NON_DOCTOR_TEXT = "nonDoctorText";



    //-----------------------------contextParamKey------------
    /**
     * 用户健康档案列表
     */
    public static final String CONTEXT_PARAM_PATIENT_INFO_LIST = "patientInfoList";

    /**
     * 是否有健康档案
     */
    public static final String CONTEXT_PARAM_HAVE_PATIENT_INFO = "havePatientInfo";

    /**
     * 价格标
     */
    public static final String FAST_ORDER_PRICE = "fastOrderPrice";

    /**
     * plus权益
     */
    public static final String CONTEXT_PARAM_PLUS_BENEFICIAL = "plusBeneficial";

    /**
     * 新用户优惠券
     */
    public static final String CONTEXT_PARAM_NEW_USER_COUPON = "newUserCoupon";

    /**
     * 新用户优惠券灌券标记
     */
    public static final String CONTEXT_PARAM_NEW_USER_COUPON_RECEVIE_MARK = "newUserCouponReceiveMark";

    /**
     * 白天黑夜
     */
    public static final String CONTEXT_PARAM_CHECK_NIGHT = "checkNight";

    /**
     * 京医新人优惠券
     */
    public static final String CONTEXT_PARAM_JD_DOCTOR_NEW_USER_COUPON = "jdDoctorNewUserCoupon";

    /**
     * 是否plus-只要主站有plus权益就算
     */
    public static final String IS_PLUS = "isPlus";
    /**
     * plus假包总剩余次数
     */
    public static final String VIRTUAL_PLUS_BENEFICIAL_RESIDUE_COUNT = "virtualPlusBeneficialResidueCount";
    /**
     * plus真包总剩余次数
     */
    public static final String REAL_PLUS_BENEFICIAL_RESIDUE_COUNT = "realPlusBeneficialResidueCount";

    //-----------------------------------常量key
    /**
     * clickAddCartSku
     */
    public static final String CLICK_ADD_CART_SKU = "clickAddCartSku";

    /**
     * showRecommend
     */
    public static final String SHOW_RECOMMEND = "showRecommend";

    //-----------------------------------faas上下文Key
    /**
     * faas初始化上入参key
     */
    public static final String FAAS_INIT_PARAM_KEY = "initParam";

    /**
     * faas流程组件入参key
     */
    public static final String FAAS_PROCESS_PARAM_KEY = "processParam";

    /**
     * faas能力组件入参key
     */
    public static final String FAAS_ABILITY_PARAM_KEY = "abilityParam";

    /**
     * faas执行参数
     */
    public static final String FAAS_EXECUTE_PARAM_KEY = "executeParam";

    /**
     * faas config key
     */
    public static final String FAAS_CONFIG_PARAM_KEY = "config";

    /**
     * faas 校验组件页面入参key
     */
    public static final String FAAS_CHECK_PARAM_KEY = "paramMap";

    /**
     * faas 校验组件上下文入参key
     */
    public static final String FAAS_CHECK_CONTEXT_KEY = "contextMap";


    /**
     * faas result 组件 key
     */
    public static final String FAAS_RESULT_CONTEXT_KEY = "resultContext";

    /**
     * 药品skuId的参数的key
     */
    public static final String DRUG_SKU_ID = "drugskuId";

    /**
     * 药品信息
     * 用法用量，主治功能等
     */
    public static final String DRUG_INFO_MAP = "drugInfoMap";

    /**
     * sku信息
     * 价格，名称，图片等信息
     */
    public static final String CONTEXT_SKU_INFO = "skuInfo";

    /**
     * sku信息
     * 价格，名称，图片等信息Map
     */
    public static final String CONTEXT_SKU_INFO_MAP = "skuInfoMap";

    public static final String SKU_PRICE = "skuPrice";


    /**
     * 是否有默认患者
     */
    public static final String CONTEXT_PARAM_HAVE_DEFAULT_PATIENT = "defaultPatientInfo";

    /**
     * 问诊单上的默认患者信息
     */
    public static final String CONTEXT_PARAM_DIAG_ORDER_DEFAULT_PATIENT = "diagOrderDefaultPatientInfo";

    /**
     * 默认患者
     */
    public static final String DEFAUL_PATIENT = "defaultPatient";

    /**
     * patient 问诊记录id
     */
    public static final String  DIAG_RECORD_ID = "diagRecordId";
    /**
     * 检验单类型
     */
    public static final String  DIAG_REPORT_TYPE = "diagReportType";
    /**
     * 检验单id
     */
    public static final String  DIAG_REPORT_ID = "diagReportId";

    /**
     * 问诊所需信息
     * pid、reportId、科室code、主诉等
     */
    public static final String  MEDICAL_REPORT_DIAG_NEED_INFO = "medicalReportNethpDiagInfo";

    /**
     * 医生分诊的科室信息
     */
    public static final String  MEDICAL_REPORT_TRIAGE_DEPARTMENT_INFO = "medicalReportTriageDepartmentInfo";

    /**
     * 医生根据提交报告给出的疾病描述
     */
    public static final String  PRE_DIAG_DISEASE_DESC = "medicialReportDiseaseDesc";

    /**
     * sid
     */
    public static final String  SID = "sessionId";

    /**
     * preMid
     */
    public static final String  PRE_MID = "preMid";

    /**
     * mid
     */
    public static final String  MID = "mid";


    /**
     * mid
     */
    public static final String  PID = "pid";

    /**
     * ai助手主诉
     */
    public static final String  AI_ASSISTANT = "aiMainSuitResponse";

    public static final String  DEFAULT_DISEASE_DESC = "defaultDiseaseDesc";

    public static final String IS_DAY = "isDay";
    /**
     * 体检信息查询字段
     */
    public static final String  INQUIRY_REPORT_ID = "inquiryReportId";
    /**
     * 机器人转来预问诊，从机器人查询信息的字段
     */
    public static final String  ROBOT_UUID = "robotUuid";

    /**
     * 引导语
     */
    public static final String  PRE_GUIDE_TEXT = "guideText";

    /**
     * 引导语提示示例
     */
    public static final String  PRE_GUIDE_EXAMPLE_TEXT = "guideExample";

    /**
     * 底部输入框文案
     */
    public static final String  PRE_GUIDE_EXAMPLE_BOTTOM_INPUT_TEXT = "bottomInputText";

    /**
     * 引导语提示示例的key
     */
    public static final String  PRE_GUIDE_EXAMPLE_KEY = "example";

    /**
     * 导购运营配置普通用户引导语获取key
     */
    public static final String  PRE_GUIDE_MAN_CONFIG_NORMAL_USER_GREETING_KEY = "greeting";

    /**
     * 导购运营配置plus用户引导语获取key
     */
    public static final String  PRE_GUIDE_MAN_CONFIG_PLUS_USER_GREETING_KEY = "plusGreeting";

    /**
     * 医生信息
     */
    public static final String CONTEXT_PARAM_DOCTOR_INFO_DETAIL_CLIENT_DTO="doctorInfoDetailClientDTO";

    /**
     * 医生sku信息
     */
    public static final String CONTEXT_PARAM_DOCTOR_SERVICE_INFO_CLIENT_DTO = "doctorServiceInfoClientDTO";

    /**
     * 问诊单信息
     */
    public static final String CONTEXT_PARAM_DIAG_ORDER_INFO_DTO="diagOrderInfoDTO";

    /**
     * 医生的职业信息
     */
    public static final String CONTEXT_PARAM_DOCTOR_PROFESSION_INFO_INFO = "doctorProfessionInfo";
    /**
     * 医生接诊等待时间对象
     */
    public static final String DOCTOR_WAIT_RECEPT_TIME = "waitRecept";

    /**
     * 是否显示我知道了按钮
     */
    public static final String SHOW_I_GET_IT_BTN = "showBtn";

    /**
     * 是否显示预期管理页面
     */
    public static final String SHOW_POPUP_INFO_BTN = "showPopupInfo";

    /**
     * 医生
     */
    public static final String DOCTOR_TEXT_DEFAULT = "doctorTextDefault";
    /**
     * 非医
     */
    public static final String NON_DOCTOR_TEXT_DEFAULT = "nonDoctorTextDefault";

    public static final String CONTEXT_PARAM_SPECIAL_AB_LABEL = "abtest_result";

    public static final String CONTEXT_PARAM_SPECIAL_AB_VALUE = "special_ab_value";

    /**
     * 问医生按钮
     */
    public static final String BUTTON_LIST = "buttonList";
    /**
     * 是否有进行中的问诊单
     */
    public static final String HAVE_ORDER = "haveOrder";
    /**
     * 查询主诉入参id
     */
    public static final String USER_COMPLAINT_ID = "userComplaintId";
    /**
     * 是否有医带患关系
     */
    public static final String HAS_DOCTOR_ONLINE_PATIENT = "hasDoctorOnlinePatient";

    /**
     * 权益id
     */
    public static final String  BENEFICIAL_ID = "beneficialId";
    /**
     * 属性别名-科室
     */
    public static final String   PROP_ALIAS = "doctorDepartment";

    /**
     * 权益中绑定的二级科室code
     */
    public static final String   BENEFICIAL_DEPARTMENT_LIST = "departmentCodeList";


    /**
     * 权益中绑定的二级科室名称
     */
    public static final String   BENEFICIAL_DEPARTMENTNAME_LIST = "departmentNameList";


    public static final String   BENEFICIAL_SUBMITORDER_BUSINESSSCENE_LIST = "cardBusinessSceneList";

    public static final String   USER_BENEFICIAL = "userBeneficialDTO";
    /**
     * 问诊单id
     */
    public static final String DIAG_ID = "diagId";
    /**
     * 疾病名称
     */
    public static final String DISEASE = "diseaseName";
    /**
     * 处方诊断药品
     */
    public static final String MEDICINE_NAME = "medicineName";
    /**
     * 商详渠道类型 1-小时购，2-普通商详
     */
    public static final String WARE_DETAIL_CHANNEL_TYPE = "wareDetailChannelType";
    /**
     * O2O场景的门店ID
     */
    public static final String O2O_STORE_ID = "storeId";

    /**
     * 垂搜带过来的query词
     */
    public static final String   QUERY_SENTENCE = "querySentence";

    /**
     * 是否存在定向问诊猜你想问  或者 曾经问过
     */
    public static final String   DIRECTED_DIAG_AI_GUESSASK = "hasDirectedDiagAiGuessAskOrOnce";

    /**
     * 短下单问诊单id
     */
    public static final String IN_DIAG_ID = "inDiagId";
    /**
     * 互医首页主诉
     */
    public static final String HOME_PAGE_QUERY_WORD = "homePageQueryWord";

    /**
     * 是否有进行中的服务
     */
    public static final String HAS_DOING_SERVICE = "hasDoingService";

    /**
     * 进行中的服务不可以下多单
     */
    public static final String CANNOT_SUBMIT_REPEAT_ORDER = "cannotSubmitRepeatOrder";

    /**
     * 是否隐藏猜你想问
     */
    public static final String HIDE_GUESS_QUESTION = "hideGuessQuestion";

    /**
     * 是否有医患关系
     */
    public static final String HAS_DOCTOR_PATIENT_RELATION = "hasDoctorPatientRelation";

    /**
     * 可以下单
     */
    public static final String CAN_ORDER = "canOrder";

    /**
     * 不可下单
     */
    public static final String CANNOT_ORDER = "cannotOrder";

    /**
     * 无最新单
     */
    public static final String NO_RECENT_DIAG = "noRecentDiag";

    /**
     * 医患最新单
     */
    public static final String DOCTOR_PATIENT_RECENT_DIAG = "doctorPatientRecentDiag";

    /**
     * 患者最近七天的报告数量
     */
    public static final String PATIENT_LAST_SEVEN_REPORTS_NUMS = "patientLastSevenReportsNums";

    /**
     * 患者最近七天的报告类型(仅一份报告时使用)
     */
    public static final String PATIENT_LAST_SEVEN_REPORTS_TYPE = "patientLastSevenReportsType";

    public static final String ATTR_DAY_VIDEO_URL_PREFIX = "dayVideoUrl";

    public static final String ATTR_NIGHT_VIDEO_URL_PREFIX = "nightVideoUrl";

    public static final String PARAM_AI_DOCTOR_VIODE_TARGET_PATH = "aiDoctorViodeTargetPath";
    /**
     * 用户的主诉
     */
    public static final String USER_CHIEF_COMPLAINT = "userChiefComplaint";

    /**
     * 用户拥有次卡服务包
     */
    public static final String HAS_MULTI_USE_CARD = "hasMultiUseCard";


}
