package com.kangyang.nursing.mapper;

import java.util.List;
import com.kangyang.nursing.domain.NursingPlan;

/**
 * 护理计划Mapper接口
 * 
 * @author ieogu
 * @date 2026-12-14
 */
public interface NursingPlanMapper 
{
    /**
     * 查询护理计划
     * 
     * @param id 护理计划主键
     * @return 护理计划
     */
    public NursingPlan selectNursingPlanById(Long id);

    /**
     * 查询护理计划列表
     * 
     * @param nursingPlan 护理计划
     * @return 护理计划集合
     */
    public List<NursingPlan> selectNursingPlanList(NursingPlan nursingPlan);

    /**
     * 新增护理计划
     * 
     * @param nursingPlan 护理计划
     * @return 结果
     */
    public int insertNursingPlan(NursingPlan nursingPlan);

    /**
     * 修改护理计划
     * 
     * @param nursingPlan 护理计划
     * @return 结果
     */
    public int updateNursingPlan(NursingPlan nursingPlan);

    /**
     * 检查计划是否被护理等级引用
     * 
     * @param ids 护理计划主键集合
     * @return 是否存在引用
     */
    public boolean existsNursingLevelReference(Long[] ids);

    /**
     * 批量删除护理计划
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteNursingPlanByIds(Long[] ids);
}
