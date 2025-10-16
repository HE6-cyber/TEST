package com.jd.newnethp.diag.front.center.service.vega.script

import com.google.common.collect.Lists
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.DateUtil
import com.jd.medicine.base.common.util.IpUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.domain.QueryDoctorListParam
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListResultDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartClientDTO
import com.jdh.nethp.doctor.base.client.dto.depart.query.DepartParam
import com.jdh.nethp.doctor.base.client.service.department.DepartmentInfoSearchExportClient
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value

import java.util.stream.Collectors

/**
 * 订单详情根据问诊单类型-选择性下发【服务推荐】标识
 * @author wangjunren1
 * @since 2023/5/9
 */
class OrderRecommendDoctorFlagScript extends SingletonScript {
    /**
     * 日志
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    GrayscaleService grayscaleService

    @Autowired
    DoctorListService doctorListService;

    @Autowired
    RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc

    @Autowired
    DepartmentInfoSearchExportClient departmentInfoSearchExportClient

    /**
     * 问诊单类型
     * 10004，10005、10010、10003
     */
    private final static List<Integer> diagTypeList = Lists.newArrayList(
            DiagTypeEnum.IMAGE_TEXT_MEDICINE_RX_DIAG.getId(),
            DiagTypeEnum.IMAGE_TEXT_SHOP_RX_DIAG.getId(),
            DiagTypeEnum.IMAGE_TEXT_FULL_TIME.getId(),
            DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId());
    /**
     * 定向单问诊单类型
     * 20231212 定向问诊取消取消，增加10013、30000、20000、10000四个类型，需求prd:https://cf.jd.com/pages/viewpage.action?pageId=1380337885
     */
    private final static List<Integer> directDiagTypeList = Lists.newArrayList(
            DiagTypeEnum.IMAGE_TEXT_COMMON.getId(),
            DiagTypeEnum.VIDEO.getId(),
            DiagTypeEnum.PHONE.getId(),
            DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId());

    /**
     * 问诊单状态
     */
    private final static List<Integer> diagnoseStatusList = Lists.newArrayList(
            DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus());

    /**
     * 取消状态
     */
    private final static List<Integer> cancelStatusList = Lists.newArrayList(
            CancelStatusEnum.CANCELED.getCancelStatus(),
            CancelStatusEnum.CANCEL_FAILED.getCancelStatus()
    );

    /**
     * 环境
     */
    @Value('${ducc-env}')
    private String env;

    @Autowired
    private ABTestService abTestService;

    @Override
    Object run(Binding binding) {
        logger.info("OrderRecommendDoctorFlagScript -> run(); env={}", env)
        // 1、获取上下文
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            logger.error("OrderDetailButtonFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        HashMap<String,Object> mapOrderDetailContextDTO = (HashMap<String,Object>)paramObj;
        OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO)mapOrderDetailContextDTO.get("orderDetailContextDTO")
        logger.info("OrderRecommendDoctorFlagScript run(); orderDetailContextDTO={}", JsonUtil.toJSONString(orderDetailContextDTO));
        NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
        MainOrderDetailDTO result = orderDetailContextDTO.getResult();
        // 判断问诊单类型在10004，10005、10010、10003范围内
        if (!this.checkDiagType(nethpDiagInfo)) {
            // 问诊单类型不在范围内
            return
        }
        if (!this.checkDiagBusinessScene(nethpDiagInfo)) {
            // 问诊单场景不在范围内
            return
        }
        // 试金石判断处理，2023.6.28试金石实验关闭，去掉试金石校验逻辑
//        BusinessTouchstoneResult stoneResult = this.checkTouchStone(nethpDiagInfo.userPin, result)
//        if (!"recommand".equals(stoneResult?.getGrayscaleResult())) {
//            return
//        }
        // 已完成、已取消的问诊单通过
        if (!this.checkDiagnoseStatus(nethpDiagInfo)) {
            // 状态不是已完成、已取消
            return
        }
        // 构建返回对象
        def orderDetailRecommendDTO = this.createResult(result)
        // 组装子标题
        def subTitleMap = createSubTitle(nethpDiagInfo);
        logger.info("OrderRecommendDoctorFlagScript run(); subTitleMap:{}", JsonUtil.toJSONString(subTitleMap))
        orderDetailRecommendDTO.subTitle = subTitleMap.subTitle
        // 获取医生数据
        orderDetailRecommendDTO.doctorList = queryDoctorList(subTitleMap, nethpDiagInfo.userPin, orderDetailContextDTO.getOrderDetailParam().getBusinessSource());
        def havaSubTitle = subTitleMap.subTitle && subTitleMap.subTitle.size() > 1
        def pathParam = havaSubTitle? "1?querySentence=" + subTitleMap.subTitle[1] :"";
        pathParam = (pathParam? pathParam + "&" : '?') + "saveDoctorListClickHistory=true"
        if (Objects.nonNull(orderDetailContextDTO.getOrderDetailParam().getBusinessSource())) {
            pathParam = pathParam + "&businessSource=" + orderDetailContextDTO.getOrderDetailParam().getBusinessSource();
        }
        orderDetailRecommendDTO.moreDoctorButton = [
                jumpUrl: "https://m.healthjd.com/doctorHospitalList/" + pathParam,
                more: "更多医生推荐",
        ]
        // 组装医生楼层
//        orderDetailRecommendDTO.orderDetailRecommendCards = createRecommendCard(subTitleMap, nethpDiagInfo.userPin)
    }


    /**
     * 判断问诊单类型 10003、10004、10005、10010 通过
     * @param nethpDiagInfo
     * @return
     */
    private boolean checkDiagType(NethpDiagInfo nethpDiagInfo) {
        //获取问诊单类型
        Integer diagType = nethpDiagInfo.getDiagType()
        // 20231212 定向问诊取消需求增加定向单类型，这些定向单也推荐医生
        if (diagTypeList.contains(diagType) || directDiagTypeList.contains(diagType)) {
            //封装为您推荐标识
            return true
        }
        return false
    }
    private boolean checkDiagBusinessScene(NethpDiagInfo nethpDiagInfo) {
        def innerBusinessDataInfo = nethpDiagInfo.getInnerBusinessDataInfo()
        if (innerBusinessDataInfo){
            def businessScene= innerBusinessDataInfo.getBusinessScene();
            if ("598".equals(businessScene.toString())){
                return false;
            }
        }
        return true;
    }

    /**
     * 判断问诊单状态 已完成、已取消 通过
     * @return
     */
    private boolean checkDiagnoseStatus(NethpDiagInfo nethpDiagInfo) {
        Integer diagnoseStatus = nethpDiagInfo.getDiagnoseStatus()
        Integer cancelStatus = nethpDiagInfo.getCancelStatus();
        if (diagnoseStatusList.contains(diagnoseStatus) || cancelStatusList.contains(cancelStatus)) {
            //封装为您推荐标识
            return true
        }
        return false
    }

    /**
     * 6.2 调用搜索医生列表接口com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService#queryDoctorList，
     * 查询医生列表(入参size为5，6.1查到的数据作为keyWord，再增加三甲参数)
     * 入参示例：{"channel":3,"pageIndex":1,"pageSize":4,"keyWords":{"querySentence":"痤疮","sortItem":1,"hospitalGradeIds":[3],"isSettled":0},"sceneCode":"masterStation"}
     * @return
     */
    private def queryDoctorList(def subTitleMap, String userPin, String businessSource) {
        if (!subTitleMap || !subTitleMap?.subTitle?.get(1)) {
            return
        }
        String diagResultStr = subTitleMap.subTitle[1];
        // 构建医生查询参数
        QueryDoctorListParam queryDoctorListParam = new QueryDoctorListParam(
                userPin: userPin,
                channel: 3,
                pageIndex: 1,
                pageSize: 5,
                sceneCode: "masterStation",
                querySentence: diagResultStr,
                sortItem: 1,
                isSettled: 0,
                businessSource: businessSource
        )
        // 查询医生信息
        logger.info("OrderRecommendDoctorFlagScript -> createThirdClassCard doctorListParam:{}", JsonUtil.toJSONString(queryDoctorListParam))
        DoctorListResultDTO doctorListResultDTO = doctorListService.queryDoctorList(queryDoctorListParam);
        logger.info("OrderRecommendDoctorFlagScript -> createThirdClassCard DoctorListResultDTO result={}", JsonUtil.toJSONString(doctorListResultDTO))
        // 转换医生查询结果
//        def docList = [];
        List<DoctorListItemDTO> doctorList = doctorListResultDTO?.doctorList
        return doctorList;
    }


    /**
     * 构建返回值
     * @param result
     * @return
     */
    private def createResult(MainOrderDetailDTO result) {
        def orderDetailRecommend = [
                floorTitle: "为您推荐",
                subTitle: [],
//                orderDetailRecommendCards:[],
                doctorList:[]
        ]
        def extendMap = result.getExtendMap()
        extendMap.recommendFloor = orderDetailRecommend
        return orderDetailRecommend;
    }

    /**
     *
     *  // 6、调用接口获取诊断信息，接口文档：https://cf.jd.com/pages/viewpage.action?pageId=920254158
     // 6.1 对处方列表按rxCreateTime排序，找到第一个rxStatus==6(审核通过)的数据，
     取诊断(diagResult != null 取 diagResult，
     否则 看disease，disease不为空取disease[0]，
     否则看NethpDiagInfo.receptionDoctorPin是否为空， 不为空取NethpDiagInfo.receptionDoctorPin，
     否则取NethpDiagInfo.InnerBusinessData.PreTriageBusinessData.triageDepCode)
     //
     * 构建子标题
     * @return
     */
    private def createSubTitle(NethpDiagInfo nethpDiagInfo) {
        def subTitle =[
                "在线咨询", "", "相关问题"
        ]
        // 从问诊单接诊医生上拿诊断信息
        String receptionDoctorPin = nethpDiagInfo.getReceptionDoctorPin()
        logger.info("OrderRecommendDoctorFlagScript -> createSubTitle receptionDoctorPin:{}", receptionDoctorPin)
        // 获取诊断结果文案
        def diagResultStr = this.generateDoctorRxInfo(nethpDiagInfo.getPlatformDiagId(), receptionDoctorPin)
        if (diagResultStr) {
            subTitle[1] = diagResultStr
            return [
                    subTitle : subTitle,
                    doctor: true
            ]
        }
        // 取科室信息，非定单的取分诊科室，定向单取医生科室
        String triageDepCode = null;

        // 非定向单，取分行怎科室
        if (diagTypeList.contains(nethpDiagInfo.getDiagType())) {
            String innerBusinessData = nethpDiagInfo.getInnerBusinessData()
            logger.info("OrderRecommendDoctorFlagScript -> createSubTitle innerBusinessData:{}", innerBusinessData)
            if (innerBusinessData) {
                InnerBusinessData data = JsonUtil.parseObject(innerBusinessData, InnerBusinessData.class)
                logger.info("OrderRecommendDoctorFlagScript -> createSubTitle innerBusinessData:{}", JsonUtil.toJSONString(data))
                triageDepCode = data.getPreTriageBusinessData()?.getTriageDepCode();
            }
        } else if (directDiagTypeList.contains(nethpDiagInfo.getDiagType())) {
            // 定向单取医生科室
            triageDepCode = nethpDiagInfo.getSecondDepartmentCode();
        }
        if (triageDepCode) {
            // 查询部门信息
            def department = this.queryDepartment(triageDepCode, nethpDiagInfo.tenantType)
            if (department) {
                subTitle[1] = department.departName;
                logger.info("OrderRecommendDoctorFlagScript -> createSubTitle departName:{}", department.departName)
                return [
                        subTitle : subTitle,
                        department: true,
                        departmentCode: triageDepCode,
                        departmentName: subTitle[1]
                ]
            }
        }
        // 最终兜底 在线咨询${}相关信息不展示
        return [subTitle: null];
    }

    /**
     * 通过 pin 获取诊断信息
     * @param pin
     * @return
     */
    private String generateDoctorRxInfo(Long diagId, String pin) {
        logger.info("OrderRecommendDoctorFlagScript -> generateDoctorRxInfo diagId:{},pin:{}", diagId, pin)
        if (!pin) {
            return
        }
        // 取处方诊断信息
        List<RxInfoDTO> rsInfos =  rxCenterDoctorExportServiceRpc.findRxInfoListByDiagId(diagId, pin)
        logger.info("OrderRecommendDoctorFlagScript -> generateDoctorRxInfo rsInfos:{}", JsonUtil.toJSONString(rsInfos))
        if (!rsInfos) {
            return
        }
        List<RxInfoDTO> collect = rsInfos.stream()
                // 所有审核通过的处方
                .filter((one) -> {
                    return 6 == one.getRxStatus()  || 8 == one.getRxStatus() || 9 == one.getRxStatus() || 10 == one.getRxStatus()
                })// 按创建时间排序顺序排序，最早的在第一个
                .sorted((a, b) -> {
                    Long aCreateTime = DateUtil.parseDate(a.getRxCreateTime(), FrontConstant.DATE_TIME_FORMAT)?.getTime();
                    Long bCreateTime = DateUtil.parseDate(b.getRxCreateTime(), FrontConstant.DATE_TIME_FORMAT)?.getTime();
                    if (aCreateTime && aCreateTime && (aCreateTime < bCreateTime)) {
                        return -1
                    }
                    return aCreateTime == bCreateTime ? 0 : 1
                }).collect(Collectors.toList())
        if (!collect) {
            return
        }
        def rxInfo = collect.get(0);
        // 取诊断结果
        String diagResult = rxInfo.getDiagResult();
        String disease = rxInfo.getDisease();
        if (diagResult) {
            return diagResult.split(" ")?.toList()?.get(0)
        } else if (disease) {
            logger.info("OrderRecommendDoctorFlagScript -> generateDoctorRxInfo disease:{}", disease)
            // TODO 确认格式，测试验证
            return disease.split(" ")?.toList()?.get(0)
        }
        return
    }

    /**
     * 查询部门信息
     * @return
     */
    private TenantLineDepartClientDTO queryDepartment (String triageDepCode, String tenantType) {
        logger.info("OrderRecommendDoctorFlagScript -> queryDepartment triageDepCode:{},tenantType:{}", triageDepCode, tenantType)
        if (!triageDepCode || !tenantType) {
            return
        }
        DepartParam departParam = new DepartParam(
                departId: triageDepCode as Long,
                tenantCode: tenantType
        )
        NhpClientInfo nhpClientInfo = new NhpClientInfo(
                appCode : FrontConstant.APP_ID,
                appToken: "GetYinfatongIndexScript",
                clientIp: IpUtil.getInet4AddressNoException()
        )
        logger.info("OrderRecommendDoctorFlagScript -> queryDepartment departParam:{},nhpClientInfo:{}", JsonUtil.toJSONString(departParam), JsonUtil.toJSONString(nhpClientInfo))
        def param = departmentInfoSearchExportClient.queryDepartByParam(departParam, nhpClientInfo);
        logger.info("OrderRecommendDoctorFlagScript -> queryDepartment queryDepartByParam result departParam:{},nhpClientInfo:{}", JsonUtil.toJSONString(param))
        return param?.data
    }
}
