package com.jd.newnethp.diag.front.center.doctorteam;

import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.elextend.StrEq;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamMemberDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamPageDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamQueryParam;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailHeadConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailTagConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.doctorteam.DoctorTeamService;
import com.jd.pop.nethp.base.export.param.DoctorTeamListParam;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamListQueryParam;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生专家团队FASS脚本自测
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
public class DoctorTeamTest2 {
    @Mock
    private DoctorTeamService doctorTeamService;

    @Mock
    private DoctorSearchRpc doctorSearchRpc;

    @Mock
    private DuccUtil duccUtil;

    static {
        AviatorEvaluator.addFunction(new StrEq());
    }

    @Test
    public void test(){
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.DOCTORTEAMEXPORTIMPL_GETDOCTORTEAMBASEINFO);
        //校验参数
        Map<String, Object> result = new HashMap<>();
//        Map param = binding.getVariables();
//        DoctorTeamQueryParam queryParam = JsonUtil.parseObject(JsonUtil.toJSONString(param),DoctorTeamQueryParam.class);


        DoctorTeamQueryParam queryParam = new DoctorTeamQueryParam();
        queryParam.setTeamId(1151363485263111L);
        queryParam.setDoctorId(350012763777L);
        // 根据teamId 查询，如果空，直接返回参数错误
        if (queryParam.getTeamId() == null && queryParam.getDoctorId() == null){
//            return JsfResultUtil.buildJsfResult(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DoctorTeamPageDTO teamBaseInfo= null;
        if(queryParam.getTeamId() != null) {
            PowerMockito.when(doctorTeamService.getDoctorTeamBaseInfoLogicSwitch()).thenReturn(true);
            if (doctorTeamService.getDoctorTeamBaseInfoLogicSwitch()){
                PowerMockito.when(doctorTeamService.getDoctorTeamBaseInfo(Mockito.any())).thenReturn(buildDoctorTeamPageDTO());
                teamBaseInfo = doctorTeamService.getDoctorTeamBaseInfo(queryParam);
            } else {
                teamBaseInfo = doctorTeamService.getDoctorTeamBaseInfo(queryParam, ClientUtil.buildJSFClientInfo("newnethp-diag-front-center.DoctorTeamExportImpl.getDoctorTeamBaseInfo"));
            }
        }
        else {
            List<DoctorTeamPageDTO> doctorTeamPageList = null;
            if (doctorTeamService.getDoctorPageListLogicSwitch()) {
                NethpTeamListQueryParam nethpTeamListQueryParam = new NethpTeamListQueryParam();
                nethpTeamListQueryParam.setCreatOnly(true);
                nethpTeamListQueryParam.setHaveMember(true);
                nethpTeamListQueryParam.setDoctorId(queryParam.getDoctorId());
                //只查2，已接收的群成员
                Set<Integer> doctorStateList = queryParam.getDoctorStateList();
                if(CollectionUtil.isEmpty(queryParam.getDoctorStateList())){
                    doctorStateList = new HashSet<>();
                    doctorStateList.add(2);
                }
                nethpTeamListQueryParam.setDoctorStateList(doctorStateList);
                nethpTeamListQueryParam.setOnSellStatus(8);
                Pagination<DoctorTeamPageDTO> dp = doctorTeamService.getDoctorPageList(nethpTeamListQueryParam);
                if (Objects.nonNull(dp)) {
                    doctorTeamPageList = dp.getData();
                }
            } else {
                DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
                doctorDetailClientParam.setDoctorId(queryParam.getDoctorId());
                NhpClientInfo nhpClientInfo = new NhpClientInfo();
                DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, nhpClientInfo);
                DoctorTeamListParam doctorTeamListParam = new DoctorTeamListParam();
                doctorTeamListParam.setCreatOnly(true);
                doctorTeamListParam.setHaveMember(true);
                doctorTeamListParam.setDoctorPin(doctorBaseInfoClientDTO.getPin());
                //只查2，已接收的群成员
                Set<Integer> doctorStateList = queryParam.getDoctorStateList();
                if(CollectionUtil.isEmpty(queryParam.getDoctorStateList())){
                    doctorStateList = new HashSet<>();
                    doctorStateList.add(2);
                }
                doctorTeamListParam.setDoctorStateList(doctorStateList);
                doctorTeamPageList = doctorTeamService.getDoctorTeamPageList(doctorTeamListParam);
            }
            if(CollectionUtil.isNotEmpty(doctorTeamPageList)){
                Integer teamTypeParam = queryParam.getTeamType();
                teamBaseInfo = doctorTeamPageList.stream().filter(item -> Objects.equals(item.getDoctorTeamDTO().getTeamType(), teamTypeParam)).findFirst().orElse(null);
            }
        }

        //补充医生信息
        buidDoctorInfo(teamBaseInfo,queryParam);

        result.put("code",BusinessErrorCode.SUCCESS.getCode());
        result.put("msg",BusinessErrorCode.SUCCESS.getDescription());
        result.put("date",teamBaseInfo);
        System.out.println("DoctorTeamExportImpl-->getDoctorTeamBaseInfo result:{}"+ JsonUtil.toJSONString(result));

    }

    private DoctorTeamPageDTO buildDoctorTeamPageDTO() {
        DoctorTeamPageDTO dto = new  DoctorTeamPageDTO();

        DoctorTeamDTO doctorTeamDTO = new DoctorTeamDTO();
        doctorTeamDTO.setTeamId(1151363485263111L);
        doctorTeamDTO.setTeamName("定远县团队");

        dto.setDoctorTeamDTO(doctorTeamDTO);
        List<DoctorTeamMemberDTO> list = new ArrayList<>();
        DoctorTeamMemberDTO doctorTeamMemberDTO = new DoctorTeamMemberDTO();
        doctorTeamMemberDTO.setDoctorId(350012763777L);
        doctorTeamMemberDTO.setTeamId(1151363485263111L);
        doctorTeamMemberDTO.setAcceptTime(new Date());
        list.add(doctorTeamMemberDTO);
        DoctorTeamMemberDTO doctorTeamMemberDTO1 = new DoctorTeamMemberDTO();
        doctorTeamMemberDTO1.setDoctorId(351512796175L);
        doctorTeamMemberDTO1.setTeamId(1151363485263111L);
        doctorTeamMemberDTO1.setAcceptTime(new Date());
        list.add(doctorTeamMemberDTO1);
        dto.setDoctorTeamMemberDTOList(list);
        return dto;
    }

    private String buildDucc() {
        return "{\n" +
                "  \"tag\": [\n" +
                "    {\n" +
                "      \"tagBackgroundUrl\": \"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAB4AAAAkCAMAAACpD3pbAAAAeFBMVEUAAAAfifkfiPkgifkgiPkgiPkfiPkfifgfifkiivgji/8lj/8ykf8fiPggifkgifkgifkhjPogifggifkfiPgfifgfifkhiPggivofifkhi/gjiPskjPkgj/8gifggiPghivsfiPj1+PuKwPlrsPnw9vuOw/nr8/uztbwJAAAAIXRSTlMA+/WG+PHu6rElHRQK5dfSrDHh2MOcj3RgWU06KhDCuT2EXN+NAAAAy0lEQVQ4y6XTyQ6DIBSF4aPYOg8dnLUtOL3/G7YhGsUCLvw3hHwhdwFgW00eD1JDVlClNuXZaRWI5heOSTeZTuEv5uZPKumZuz8kEVUWEVBtejZgCPu+13HPWK/hjrFuu7dgnWDziM0TfJl5HJjQMM584evEdk0L605fOctnc76eYPuIIx3HIDom8Cz1fVseQNSvhQAIYqoo5r/BC+UaeuA1d5neG8z5zr86PtZKW8SwhFCbGSsaWYt9brJo4kLW7c2H3qDq80oEPOoLqaFpFzHlFfoAAAAASUVORK5CYII=\",\n" +
                "      \"tagContent\": \"三甲\",\n" +
                "      \"showRule\": \"compareString('${doctor.hospitalGrade}','3')\",\n" +
                "      \"showRuleNew\": \"strEq(doctor.hospitalGrade,'3')\",\n" +
                "      \"tagType\": 1\n" +
                "    },\n" +
                "    {\n" +
                "      \"tagBackgroundUrl\": \"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACMAAAAhCAMAAABkz+JgAAAAtFBMVEUAAAAgifkfivofivkji/4fiPggifkii/sgiPkgifkgifkfifofiPkfifkeifkhivogifogivkwr/8giPkfifkfiPgfifofifkgifkgifkgiPkhifspj/8rlf8kkv8giPkgi/sgiv8fiPj1+PsukPjx9/vV6Put0vqCvPpQovnu9fve7PvF3/q21/qHvvp6uPpssflgqvlbqPg1lfjj7/vh7vu82vufy/qQxPllrflLn/kpjfhGXmxNAAAAInRSTlMAgL+JIeeyNfnwevje18xmXk0F0MW/taSGdlhFGQwHn0AYagQ+EwAAATNJREFUOMvN0tlSwkAQheEegwmJ7DuIqKcjmwoI7r7/e9lNMmZxSm79Ciah+GvSlYQSHe8cJdVeQAUeHMJpoTmHS5MSoyr+VquQJCdEhJOMNkTHcsfMLzHEcs0LPZ4RmWLzxGIvJ3s5zt0N4jXzEjg8M999uhr1wLw4rrxFqenY5k2v8S7JI2wzAiK9e4FttvL3h3zv45/GB5q6eLZZsUwinxUSfboNdYuJnN+kzRcLnTs1mA2AOhE15Id9pHPOhhGNuixtaSq557mww2RkEI0asDZ2GOtiTKmJL3ult3qTC7pehXJaUAd+zZJ6h0p8qF2c7RJQ2VUXRS2i35GfL8I2ObVqsIYyrNusfa1BbWwLt+TlpP/QTJvGGG36xkSXziQIkTd0NT0UuXaqlprIOW2mOPk368VaThNW3n4AAAAASUVORK5CYII=\",\n" +
                "      \"tagContent\": \"名医\",\n" +
                "      \"showRule\": \"compareString('${doctor.famous}','true')\",\n" +
                "      \"showRuleNew\": \"strEq(doctor.famous,'true')\",\n" +
                "      \"tagType\": 3\n" +
                "    }\n" +
                "  ]\n" +
                "}";
    }

    private DoctorBaseInfoClientDTO  buildDoctorBaseInfoClientDTO() {
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = new DoctorBaseInfoClientDTO();
        doctorBaseInfoClientDTO.setDoctorId(350012763777L);
        doctorBaseInfoClientDTO.setDoctorTitleId(3);
        doctorBaseInfoClientDTO.setDoctorTitleName("测试职称，医生");
        doctorBaseInfoClientDTO.setHospitalGrade(3);
        doctorBaseInfoClientDTO.setFamous(true);
        return doctorBaseInfoClientDTO;
    }

    private List<DoctorInfoClientDTO>  buildDoctorBaseInfoClientDTOList() {
        List<DoctorInfoClientDTO> list = new ArrayList<>();


        DoctorInfoClientDTO doctorBaseInfoClientDTO = new DoctorInfoClientDTO();
        doctorBaseInfoClientDTO.setDocId(350012763777L);
        doctorBaseInfoClientDTO.setDocTitle(3);
        doctorBaseInfoClientDTO.setDocTitleName("测试职称，医生");
        doctorBaseInfoClientDTO.setHospitalGrade(3);
        doctorBaseInfoClientDTO.setIsFamous(1);
        list.add(doctorBaseInfoClientDTO);

        DoctorInfoClientDTO doctorBaseInfoClientDTO2 = new DoctorInfoClientDTO();
        doctorBaseInfoClientDTO2.setDocId(351512796175L);
        doctorBaseInfoClientDTO2.setDocTitle(3);
        doctorBaseInfoClientDTO2.setDocTitleName("测试职称，医生");
        doctorBaseInfoClientDTO2.setHospitalGrade(3);
        doctorBaseInfoClientDTO2.setIsFamous(1);
        list.add(doctorBaseInfoClientDTO2);
        return list;
    }

    /**
     * 补充医生信息
     * @param teamBaseInfo
     */
    private void buidDoctorInfo(DoctorTeamPageDTO teamBaseInfo,DoctorTeamQueryParam queryParam ) {
        //补充团队医生
        if (null == teamBaseInfo || CollectionUtil.isEmpty(teamBaseInfo.getDoctorTeamMemberDTOList())) {
            return;
        }
        String stringConfig = buildDucc();
        //查询团队医生信息
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorId(queryParam.getDoctorId());
        NhpClientInfo nhpClientInfo = new NhpClientInfo();
        PowerMockito.when(doctorSearchRpc.queryDoctorBaseInfoByDocId(Mockito.any(),Mockito.any())).thenReturn(buildDoctorBaseInfoClientDTO());
        DoctorBaseInfoClientDTO dto = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, nhpClientInfo);

        if (null == dto) {
            return;
        }
        List<Long> doctors = teamBaseInfo.getDoctorTeamMemberDTOList().stream().map(DoctorTeamMemberDTO::getDoctorId).collect(Collectors.toList());

        PowerMockito.when(doctorSearchRpc.queryDoctorInfoByIdList(Mockito.any(),Mockito.any())).thenReturn(buildDoctorBaseInfoClientDTOList());
        List<DoctorInfoClientDTO> doctorInfoClientDTOS = doctorSearchRpc.queryDoctorInfoByIdList(doctors,dto.getTenantId());
        if (CollectionUtil.isEmpty(doctorInfoClientDTOS)) {
            return;
        }
        // 医生集合
        Map<Long,DoctorInfoClientDTO> doctorInfoClientDTOMap = doctorInfoClientDTOS.stream().collect(Collectors.toMap(DoctorInfoClientDTO::getDocId,each->each,(value1, value2) -> value1));
        System.out.println("*******" + JsonUtil.toJSONString(doctorInfoClientDTOMap));
        for (DoctorTeamMemberDTO temp: teamBaseInfo.getDoctorTeamMemberDTOList()
        ) {
            System.out.println("" + temp.getDoctorId());
            //获取当前医生信息
            DoctorInfoClientDTO doctorInfoClientDTO = doctorInfoClientDTOMap.get(temp.getDoctorId());
            System.out.println("*******00000" + doctorInfoClientDTO);
            //职称
            temp.setDoctorTitleId(doctorInfoClientDTO.getDocTitle());
            temp.setDoctorTitleName(doctorInfoClientDTO.getDocTitleName());
            //标签
            DoctorDetailHeadConfig doctorDetailHeadConfig = JsonUtil.parseObject(stringConfig, DoctorDetailHeadConfig.class);
            setTags(doctorInfoClientDTO, temp,doctorDetailHeadConfig);
        }
        //按加入时间正序
        List<DoctorTeamMemberDTO> teamMemberDTOList = teamBaseInfo.getDoctorTeamMemberDTOList().stream().sorted(Comparator.comparing(DoctorTeamMemberDTO::getAcceptTime)).collect(Collectors.toList());
        teamBaseInfo.setDoctorTeamMemberDTOList(teamMemberDTOList);
    }

    /**
     * 设置标签
     * @param doctorDetailHeadConfig 配置信息
     */
    private void setTags(DoctorInfoClientDTO doctorInfoClientDTO,DoctorTeamMemberDTO doctorTeamMemberDTO , DoctorDetailHeadConfig doctorDetailHeadConfig) {
        if (CollectionUtils.isEmpty(doctorDetailHeadConfig.getTag())) {
            return;
        }

        List<DoctorTagDTO> doctorTagList = new ArrayList<>();
        Map<String, Object> tagParamMap = new HashMap<>();
        tagParamMap.put("doctor", doctorInfoClientDTO);
        for (DoctorDetailTagConfig doctorDetailTagConfig : doctorDetailHeadConfig.getTag()) {
            boolean isShow = (Boolean) AviatorEvaluator.execute(doctorDetailTagConfig.getShowRuleNew(), tagParamMap, true);
            if (!isShow) {
                continue;
            }
            DoctorTagDTO doctorTag = new DoctorTagDTO();
            doctorTag.setTagContent(doctorDetailTagConfig.getTagContent());
            doctorTag.setTagBackgroundUrl(doctorDetailTagConfig.getTagBackgroundUrl());
            doctorTag.setTagType(doctorDetailTagConfig.getTagType());
            doctorTag.setTagSort(0);
            doctorTagList.add(doctorTag);
        }

        doctorTeamMemberDTO.setDoctorTagList(doctorTagList);
    }

}
