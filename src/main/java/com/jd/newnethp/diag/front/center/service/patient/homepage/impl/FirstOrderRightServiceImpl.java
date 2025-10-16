package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.job.helper.ApplicationContextHelper;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorSearchAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.rpc.review.FirstOrderRightsRpc;
import com.jd.newnethp.diag.review.center.export.dto.FirstOrderRightsDTO;
import com.jd.newnethp.diag.review.center.export.param.FirstOrderRightsParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 用户首单信息服务
 *
 * @author wuhongguang1
 * @version 1.0
 * @date 2022/4/20 6:26 下午
 */
@Slf4j
@Service("firstOrderRight")
public class FirstOrderRightServiceImpl implements FloorElementService {

    /**
     * 空分页集
     */
    private static final Pagination<DoctorListItemDTO> EMPTY_PAGINATION = new Pagination<>();

    /**
     * 问诊单类型
     */
    private static final Integer DEFAULT_DIAG_TYPE = 10001;
    /**
     * 推荐医生可开方状态
     */
    private static final Integer OPERATIONAL_OPEN_RX = 1;

    /**
     * 用户首单服务RPC
     */
    @Autowired
    private FirstOrderRightsRpc firstOrderRightsRpc;

    /**
     * 主数据医生查询RPC
     */
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    /**
     * ducc工具
     */
    @Autowired
    private DuccUtil duccUtil;

    /**
     * 应用上下文组件
     */
    @Autowired
    private ApplicationContextHelper applicationContextHelper;

    /**
     * 医生信息异步构造服务
     */
    @Autowired
    private DoctorSearchAsyncService doctorSearchAsyncService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private DoctorListService doctorListService;

    @Override
    public Object getElement(Map map) {
        log.info("FirstOrderRightServiceImpl-->getElement begin!!!");
        Object userPin = map.get("pin");
        if (Objects.isNull(userPin)) {
            log.warn("FirstOrderRightServiceImpl-->getElement userPin is null!!!");
            return EMPTY_PAGINATION;
        }
        Object pageIndex = map.get("pageIndex");
        Object pageSize = map.get("pageSize");
        Object diagType = map.get("diagType");

        // 查询用户绑定的医生列表
        FirstOrderRightsParam param = buildParam(userPin, diagType, pageIndex, pageSize);
        Pagination<FirstOrderRightsDTO> forPagination = firstOrderRightsRpc.pageFirstOrderRight(param);
        if (Objects.isNull(forPagination) || CollectionUtil.isEmpty(forPagination.getData())) {
            log.warn("FirstOrderRightServiceImpl-->getElement FirstOrderRights rpc result  is empty!!!");
            return EMPTY_PAGINATION;
        }
        // 获取对应的医生pin集合,做去重
        Set<String> doctorPinSet = forPagination.getData().stream().map(FirstOrderRightsDTO::getDoctorPin).collect(Collectors.toSet());
        Map<String,FirstOrderRightsDTO> doctorPinMap=forPagination.getData().stream().collect(Collectors.toMap(FirstOrderRightsDTO::getDoctorPin, Function.identity(),(i1,i2)->{return i1;}));
        // 主数据查询医生信息
        List<DoctorInfoClientDTO> doctorInfoClientDTOS = doctorSearchRpc.queryDoctorInfoByPinListEs(doctorPinSet, "JD8888");
        if (CollectionUtil.isEmpty(doctorInfoClientDTOS)) {
            log.warn("FirstOrderRightServiceImpl-->getElement doctorInfoClientDTOS is empty!!!");
            return EMPTY_PAGINATION;
        }
        //一个doctorPin可能会有多个doctorId数据，取最近的一条数据 Map<String,DoctorInfoClientDTO> doctorPinInfoMap=
        Map<String,DoctorInfoClientDTO> doctorPinMapFilter=doctorInfoClientDTOS.stream().filter(Objects::nonNull).collect(Collectors.groupingBy(DoctorInfoClientDTO::getPin,Collectors.collectingAndThen(Collectors.reducing((c1, c2) -> (c2.getCreateTime().compareTo(c1.getCreateTime())>0) ? c1 : c2), Optional::get)));
        doctorInfoClientDTOS=new ArrayList<>(doctorPinMapFilter.values());
        log.info("FirstOrderRightServiceImpl-->getElement doctorInfoClientDTOS size:{}", doctorInfoClientDTOS.size());

        DoctorListSearchSupportDTO doctorListSearchSupport = buildDoctorSupport(String.valueOf(userPin));
        log.info("FirstOrderRightServiceImpl-->getElement doctorListSearchSupport : {}", JsonUtil.toJSONString(doctorListSearchSupport));
        // 组装数据
        List<DoctorListItemDTO> doctorListItemDTOS = doctorInfoClientDTOS.stream().map(d -> {
            DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
            doctorListItemDTO.setDoctorId(d.getDocId());
            doctorListItemDTO.setDiagId(doctorPinMap.getOrDefault(d.getPin(),new FirstOrderRightsDTO()).getDiagId());
            doctorListItemDTO.setCreateTime(doctorPinMap.getOrDefault(d.getPin(),new FirstOrderRightsDTO()).getCreateTime());
            return doctorListItemDTO;
        }).sorted(Comparator.comparing(DoctorListItemDTO::getCreateTime).reversed()).collect(Collectors.toList());
        doctorListService.multithreadExecuteComponent(doctorListSearchSupport.getDoctorModuleList(), doctorInfoClientDTOS, doctorListSearchSupport, doctorListItemDTOS);

        // 构建医生分页结果
        Pagination<DoctorListItemDTO> doctorPagination = new Pagination<>();
        BeanUtil.copyProperties(forPagination, doctorPagination);
        doctorPagination.setData(doctorListItemDTOS);
        log.info("FirstOrderRightServiceImpl-->getElement end!!!");
        return doctorPagination;
    }

    /**
     * 构造用户首单查询入参
     *
     * @param userPin   用户pin
     * @param pageIndex 页码
     * @param pageSize  页大小
     * @return 入参条件
     */
    private FirstOrderRightsParam buildParam(Object userPin, Object diagType, Object pageIndex, Object pageSize) {
        FirstOrderRightsParam param = new FirstOrderRightsParam();
        param.setUserPin(String.valueOf(userPin));
        param.setDiagType(Objects.isNull(diagType) ? DEFAULT_DIAG_TYPE : (int) diagType);
        param.setPageIndex(Objects.isNull(pageIndex) ? 1 : (int) pageIndex);
        param.setPageSize(Objects.isNull(pageSize) ? 10 : (int) pageSize);
        return param;
    }

    /**
     * 构造医生信息查询支持条件
     *
     * @param userPin 用户pin
     * @return 条件信息
     */
    private DoctorListSearchSupportDTO buildDoctorSupport(String userPin) {
        DoctorListSearchSupportDTO supportDTO = new DoctorListSearchSupportDTO();
        supportDTO.setPin(userPin);
        // 获取DUCC组件配置，如果DUCC配置中心异常导致未获得配置，则显示所有信息
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.FIRST_ORDER_RIGHT_DOCTOR_LIST, "");
        List<String> doctorModuleList = applicationContextHelper.getDoctorModules();
        ;
        if (StringUtil.isNotEmpty(stringConfig)) {
            Map<String, Object> configMap = JsonUtil.parseObject(stringConfig, Map.class);
            supportDTO.setDoctorListConfig(configMap);
            if (MapUtils.isNotEmpty(configMap)) {
                List<String> floorConfig = (List<String>) configMap.get(DuccConstant.FLOOR_SHOW);
                if (CollectionUtils.isNotEmpty(floorConfig)) {
                    doctorModuleList = floorConfig;
                }
            }
        }
        supportDTO.setDoctorModuleList(doctorModuleList);
        if (StringUtil.isNotBlank(MDC.get(SystemConstant.RX_LOGID))) {
            supportDTO.setLogId(MDC.get(SystemConstant.RX_LOGID));
        }
        return supportDTO;
    }
}
