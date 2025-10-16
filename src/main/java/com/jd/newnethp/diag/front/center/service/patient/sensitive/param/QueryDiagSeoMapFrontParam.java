package com.jd.newnethp.diag.front.center.service.patient.sensitive.param;

/**
 * 查询问诊单SEO网站地图
 *
 * @author dupenglun
 * @date 2022-02-23 17:23
 */
public class QueryDiagSeoMapFrontParam {

    /**
     * 页码
     */
    private Integer index;

    /**
     * 每页条数
     */
    private Integer pageSize;

    /**
     * 查询时间-年月日
     */
    private String queryDate;

    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public String getQueryDate() {
        return queryDate;
    }

    public void setQueryDate(String queryDate) {
        this.queryDate = queryDate;
    }

    @Override
    public String toString() {
        return "QueryDiagSeoMapParam{" +
                "index=" + index +
                ", pageSize=" + pageSize +
                ", queryDate='" + queryDate + '\'' +
                '}';
    }
}
