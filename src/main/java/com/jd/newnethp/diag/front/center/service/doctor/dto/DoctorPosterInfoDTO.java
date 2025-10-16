package com.jd.newnethp.diag.front.center.service.doctor.dto;

import com.jd.medicine.base.common.util.JsonUtil;
import lombok.Data;

import java.util.Map;

/**
 * 医生海报信息
 * @author chaijin12
 * @date 2020-02-06 17:13
 */
@Data
public class DoctorPosterInfoDTO {

    /**
     * 头像
     */
    private String docHeadPic;
    /**
     * 姓名
     */
    private String docName;
    /**
     * 科室
     */
    private String departName;
    /**
     * 医院
     */
    private String hospitalName;
    /**
     * 复诊二维码
     */
    private String afterDiagQRCodeUrl;

    /**
     *查询医生下某一时间段中除去diagType类型订单之外的接诊的订单数量
     * @return
     */
    private long receptionOrderNum;

    public static void main(String[] args) {
        String jsonStr="{\n" +
                "    \"floor\":[\"doctorHead\",\"serviceList\",\"doctorDesc\"],\n" +
                "    \"doctorHead\":{\n" +
                "        \"lable\":[\n" +
                "            {\n" +
                "                \"icon\":\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAB4AAAAkCAMAAACpD3pbAAAAeFBMVEUAAAAfifkfiPkgifkgiPkgiPkfiPkfifgfifkiivgji/8lj/8ykf8fiPggifkgifkgifkhjPogifggifkfiPgfifgfifkhiPggivofifkhi/gjiPskjPkgj/8gifggiPghivsfiPj1+PuKwPlrsPnw9vuOw/nr8/uztbwJAAAAIXRSTlMA+/WG+PHu6rElHRQK5dfSrDHh2MOcj3RgWU06KhDCuT2EXN+NAAAAy0lEQVQ4y6XTyQ6DIBSF4aPYOg8dnLUtOL3/G7YhGsUCLvw3hHwhdwFgW00eD1JDVlClNuXZaRWI5heOSTeZTuEv5uZPKumZuz8kEVUWEVBtejZgCPu+13HPWK/hjrFuu7dgnWDziM0TfJl5HJjQMM584evEdk0L605fOctnc76eYPuIIx3HIDom8Cz1fVseQNSvhQAIYqoo5r/BC+UaeuA1d5neG8z5zr86PtZKW8SwhFCbGSsaWYt9brJo4kLW7c2H3qDq80oEPOoLqaFpFzHlFfoAAAAASUVORK5CYII=\",\n" +
                "                \"name\":\"三甲\",\n" +
                "                \"showRule\":\"!com('${doctor.top3}','3')\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"icon\":\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACMAAAAhCAMAAABkz+JgAAAAtFBMVEUAAAAgifkfivofivkji/4fiPggifkii/sgiPkgifkgifkfifofiPkfifkeifkhivogifogivkwr/8giPkfifkfiPgfifofifkgifkgifkgiPkhifspj/8rlf8kkv8giPkgi/sgiv8fiPj1+PsukPjx9/vV6Put0vqCvPpQovnu9fve7PvF3/q21/qHvvp6uPpssflgqvlbqPg1lfjj7/vh7vu82vufy/qQxPllrflLn/kpjfhGXmxNAAAAInRSTlMAgL+JIeeyNfnwevje18xmXk0F0MW/taSGdlhFGQwHn0AYagQ+EwAAATNJREFUOMvN0tlSwkAQheEegwmJ7DuIqKcjmwoI7r7/e9lNMmZxSm79Ciah+GvSlYQSHe8cJdVeQAUeHMJpoTmHS5MSoyr+VquQJCdEhJOMNkTHcsfMLzHEcs0LPZ4RmWLzxGIvJ3s5zt0N4jXzEjg8M999uhr1wLw4rrxFqenY5k2v8S7JI2wzAiK9e4FttvL3h3zv45/GB5q6eLZZsUwinxUSfboNdYuJnN+kzRcLnTs1mA2AOhE15Id9pHPOhhGNuixtaSq557mww2RkEI0asDZ2GOtiTKmJL3ult3qTC7pehXJaUAd+zZJ6h0p8qF2c7RJQ2VUXRS2i35GfL8I2ObVqsIYyrNusfa1BbWwLt+TlpP/QTJvGGG36xkSXziQIkTd0NT0UuXaqlprIOW2mOPk368VaThNW3n4AAAAASUVORK5CYII=\",\n" +
                "                \"name\":\"开方\",\n" +
                "                \"showRule\":\"!com('${doctor.needRx}','true')\"\n" +
                "            }\n" +
                "        ]\n" +
                "    },\n" +
                "    \"doctorDesc\":[\n" +
                "        {\n" +
                "        \"title\":\"专业擅长\",\n" +
                "        \"content\":\"医生擅长治疗心脏病\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"title\":\"个人简介\",\n" +
                "            \"content\":\"主任医生，三级教授\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"doctorService\":{\n" +
                "        \"sort\":[\"1-0-basic\",\"1-0-round\"],\n" +
                "        \"showServiceInfo\":[\n" +
                "            {\n" +
                "                \"1-0-basic\":{\n" +
                "                \"price\":\"20\",\n" +
                "                    \"ext\":{\n" +
                "                        \"activityName\":\"${activity.name}\",\n" +
                "                        \"num\":\"剩${avtivity.num}个\"\n" +
                "                    }\n" +
                "                }\n" +
                "            },\n" +
                "            {\n" +
                "            \"1-1-basic\":{\n" +
                "                \"price\":\"30\",\n" +
                "                \"ext\":{\n" +
                "                    \"activityName\":\"${activity.name}\",\n" +
                "                    \"num\":\"剩${avtivity.num}个\"\n" +
                "                }\n" +
                "            }\n" +
                "        }\n" +
                "        ]\n" +
                "    }\n" +
                "}";
        Map<String, Object> configMap = JsonUtil.parseObject(jsonStr, Map.class);
        System.out.println(configMap);
    }
}
