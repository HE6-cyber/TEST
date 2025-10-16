package com.jd.newnethp.diag.front.center.doctorteam;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FinalPriceCouponResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamMemberDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamPageDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.teamquery.NethpTeamQueryClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.FinalPriceCouponDtoConvertor;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamDTO;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamMemberDTO;
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamListQueryParam;
import com.jdh.user.front.jsf.export.dto.price.*;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @className: FrontFassGetDoctorTeamList
 * @description: 查询专家团队列表
 * @author: guoyi11
 * @date: 2023/5/17
 **/
public class FrontFassGetDoctorTeamList extends SingletonScript {

    /** logger*/
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private NethpTeamQueryClientRpc nethpTeamQueryClientRpc;
    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private DoctorInfoSearchExportClientRpc doctorInfoSearchExportClientRpc;


    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassGetDoctorTeamList->run={}", JsonUtil.toJSONString(binding));
        String userPin = (String) binding.getVariable("pin");
        Integer channel = (Integer) binding.getVariable("channel");
        Map param = binding.getVariables();
        NethpTeamListQueryParam queryParam = null;
        try {
            queryParam = JsonUtil.parseObject(JsonUtil.toJSONString(param), NethpTeamListQueryParam.class);
            // 0代表页面上可以露出看的团队，这个字段的含义是指派，医生团队分大小团队，isAssigned==1的是小团队，小团队不能被用户看到，用户只能下单到大团队，医生再指派到小团队
            queryParam.setIsAssigned(0);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        logger.info("DoctorTeamServiceImpl->getDoctorPageList->queryParam={}", JsonUtil.toJSONString(queryParam));
        Map<String,Object> result = new HashMap<>();
        com.jd.medicine.b2c.base.export.domain.Pagination<NethpTeamDTO> doctorPageListPage = nethpTeamQueryClientRpc.getDoctorPageList(queryParam);
        if (Objects.isNull(doctorPageListPage) || Objects.isNull(doctorPageListPage.getData())) {
            result.put("data", Collections.EMPTY_LIST);
            result.put("pageNo",doctorPageListPage.getPageNo());
            result.put("pageSize",doctorPageListPage.getPageSize());
            result.put("totalCount", 0);
        }
        List<DoctorTeamPageDTO> doctorTeamPageDTOList = new ArrayList<>();
        for (NethpTeamDTO nethpTeam : doctorPageListPage.getData()) {
            doctorTeamPageDTOList.add(this.buildDoctorTeamPage(nethpTeam, queryParam.getDoctorId()));
        }
        //团队列表中，先展示创建的，再展示加入的
        doctorTeamPageDTOList = doctorTeamPageDTOList.stream().sorted(Comparator.comparing(DoctorTeamPageDTO::getOwnerTeamSortFlag).reversed()).collect(Collectors.toList());


        // 进行实验，命中，则走到手价接口获取价格
        if (CollectionUtil.isNotEmpty(doctorTeamPageDTOList)) {
            List<JdhFinalPriceSkuParam> skuParamList = doctorTeamPageDTOList.stream().filter(e -> Objects.nonNull(e.getDoctorTeamDTO().getSkuId())).map(e -> {
                JdhFinalPriceSkuParam skuParam = new JdhFinalPriceSkuParam();
                skuParam.setSkuId(String.valueOf(e.getDoctorTeamDTO().getSkuId()));
                skuParam.setBusinessScene(14);
                return skuParam;
            }).collect(Collectors.toList());
            PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(userPin);
            if (StringUtil.isNotBlank(grayOfPlusV2Result.getBuriedStr())) {
                result.put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
            }
            if (StringUtil.isNotBlank(userPin) && (Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) || Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString()))) {
                DoctorDetailClientParam param1 = new DoctorDetailClientParam();
                param1.setDoctorId(queryParam.getDoctorId());
                DoctorBaseInfoClientDTO clientDTO = doctorInfoSearchExportClientRpc.queryDoctorBaseInfo(param1);
                // 只要不是base，就走到手价接口
                JdhFinalPriceParam finalPriceParam = new JdhFinalPriceParam();
                finalPriceParam.setUserPin(userPin);
                finalPriceParam.setTenantId(clientDTO.getTenantId());
                finalPriceParam.setFirstCalculate(true);
                finalPriceParam.setChannel(channel);
                finalPriceParam.setSkuParamList(skuParamList);
                finalPriceParam.setCalculateType("show");
                logger.info("调用到手价接口,FrontFassGetDoctorTeamList.run.111");
                Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = new HashMap<>();
                if (StringUtil.isNotBlank(userPin)) {
                    try {
                        JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(finalPriceParam);
                        feeMap = finalPriceResultDTO.getFeeMap();
                    } catch (Exception e) {
                        logger.error("FrontFassGetDoctorTeamList->调用手价接口异常", e);
                    }
                }
                for (DoctorTeamPageDTO teamPageDTO : doctorTeamPageDTOList) {
                    JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(teamPageDTO.getDoctorTeamDTO().getSkuId()));
                    if (Objects.isNull(feeDetailDTO)) {
                        continue;
                    }
                    teamPageDTO.getDoctorTeamDTO().setSkuPrice(feeDetailDTO.getFinalPrice());
                    teamPageDTO.getDoctorTeamDTO().setLinePrice(feeDetailDTO.getSkuPrice());

                    feeDetailDTO.getCanUseCouponList();
                    feeDetailDTO.getCanNotUseCouponList();
                    FinalPriceCouponResultDTO couponResultDTO = new FinalPriceCouponResultDTO();
                    couponResultDTO.setCanUseCouponList(FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanUseCouponList()));
                    couponResultDTO.setCanNotUseCouponList(FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanNotUseCouponList()));

                    List<JdhFinalPriceSkuFeeItemDTO> feeList = feeDetailDTO.getFeeList();
                    if (CollectionUtil.isNotEmpty(feeList)) {
                        for (JdhFinalPriceSkuFeeItemDTO feeItemDTO : feeList) {
                            if (Objects.equals(feeItemDTO.getFeeType(), "plusBeneficial")) {
                                // 当前有plus参与计算到手价
                                teamPageDTO.getExtendInfo().put("showPlusIcon", true);
                            }
                            break;
                        }
                    }

                    teamPageDTO.getExtendInfo().put("couponResultDTO", couponResultDTO);
                }
                result.put("finalPriceFlag", "jdhFinalPrice");
            }
        }

        result.put("data",doctorTeamPageDTOList);
        result.put("pageNo",doctorPageListPage.getPageNo());
        result.put("pageSize",doctorPageListPage.getPageSize());
        result.put("totalCount",doctorPageListPage.getTotalCount());

        logger.info("DoctorTeamServiceImpl->getDoctorPageList->result={}", JsonUtil.toJSONString(result));
        return result;

    }


    /**
     * 构建专家团队信息
     *
     * @param nethpTeam team info
     * @return result
     */
    private DoctorTeamPageDTO buildDoctorTeamPage(NethpTeamDTO nethpTeam,Long doctorId) {
        DoctorTeamPageDTO doctorTeamPage = new DoctorTeamPageDTO();
        // 转换团队基本信息
        if (Objects.nonNull(nethpTeam.getNethpTeamInfoDTO())) {
            doctorTeamPage.setDoctorTeamDTO(this.convertDoctorTeam(nethpTeam.getNethpTeamInfoDTO()));
        }
        // 转换团队信息
        List<DoctorTeamMemberDTO> memberList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(nethpTeam.getTeamMemberDTOS())) {
            for (NethpTeamMemberDTO teamMember : nethpTeam.getTeamMemberDTOS()) {
                memberList.add(this.convertDoctorTeamMember(teamMember));
            }
            doctorTeamPage.setDoctorTeamMemberDTOList(memberList);
        }
        //0 代表非自己创建的团 1 代表是自己创建的团队
        if (doctorId.equals(doctorTeamPage.getDoctorTeamDTO().getCreateDoctorId())) {
            doctorTeamPage.setOwnerTeamSortFlag(1);
        }

        return doctorTeamPage;
    }

    /**
     * 转换团队成员集合
     *
     * @param teamMember 原对象
     * @return 转换后对象
     */
    private DoctorTeamMemberDTO convertDoctorTeamMember(NethpTeamMemberDTO teamMember) {
        DoctorTeamMemberDTO teamMemberDTO = new DoctorTeamMemberDTO();
        if (Objects.isNull(teamMember)){
            return teamMemberDTO;
        }
        BeanUtil.copyProperties(teamMember, teamMemberDTO);
        teamMemberDTO.setDoctorPin(null);
        return teamMemberDTO;
    }

    /**
     * 转换专家团队基本信息对象
     *
     * @param nethpTeamInfo 原对象
     * @return 转换后对象
     */
    private DoctorTeamDTO convertDoctorTeam(NethpTeamInfoDTO nethpTeamInfo) {
        DoctorTeamDTO teamDTO = new DoctorTeamDTO();
        if (Objects.isNull(nethpTeamInfo)) {
            return teamDTO;
        }
        BeanUtil.copyProperties(nethpTeamInfo, teamDTO);
        teamDTO.setLinePrice(nethpTeamInfo.getSkuPrice());
        return teamDTO;
    }

    /**
     * plus v2.0实验
     * @param userPin
     * @return
     */
    private PageTouchstoneResult grayOfPlusV2(String userPin){
        //开始灰度
        PageABTestDTO dto=new PageABTestDTO();
        dto.setPageName("plusv2");
        dto.setPin(userPin==null? GrayscaleConstants.DEFAULT_NULL_PIN:userPin);
        dto.setBoolDefaultValue(true);
        PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(dto);
        logger.info("FrontFassGetDoctorTeamList.grayOfPlusV2 -> 灰度结果：{}", JsonUtil.toJSONString(grayResult));
        return grayResult;
    }
}
