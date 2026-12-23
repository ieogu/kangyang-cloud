package com.kangyang.nursing.service.impl;

import java.util.List;
import com.kangyang.common.exception.ServiceException;
import com.kangyang.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import com.kangyang.nursing.mapper.NursingPlanMapper;
import com.kangyang.nursing.domain.NursingPlan;
import com.kangyang.nursing.service.INursingPlanService;

/**
 * 护理计划Service业务层处理
 * 
 * @author ieogu
 * @date 2026-12-14
 */
@Service
public class NursingPlanServiceImpl implements INursingPlanService 
{
    private static final String PLAN_IN_USE = "护理等级正在使用所选计划，请先调整关联后再删除";

    @Autowired
    private NursingPlanMapper nursingPlanMapper;

    /**
     * 查询护理计划
     * 
     * @param id 护理计划主键
     * @return 护理计划
     */
    @Override
    public NursingPlan selectNursingPlanById(Long id)
    {
        return nursingPlanMapper.selectNursingPlanById(id);
    }

    /**
     * 查询护理计划列表
     * 
     * @param nursingPlan 护理计划
     * @return 护理计划
     */
    @Override
    public List<NursingPlan> selectNursingPlanList(NursingPlan nursingPlan)
    {
        return nursingPlanMapper.selectNursingPlanList(nursingPlan);
    }

    /**
     * 新增护理计划
     * 
     * @param nursingPlan 护理计划
     * @return 结果
     */
    @Override
    public int insertNursingPlan(NursingPlan nursingPlan)
    {
        nursingPlan.setCreateTime(DateUtils.getNowDate());
        return nursingPlanMapper.insertNursingPlan(nursingPlan);
    }

    /**
     * 修改护理计划
     * 
     * @param nursingPlan 护理计划
     * @return 结果
     */
    @Override
    public int updateNursingPlan(NursingPlan nursingPlan)
    {
        nursingPlan.setUpdateTime(DateUtils.getNowDate());
        return nursingPlanMapper.updateNursingPlan(nursingPlan);
    }

    /**
     * 批量删除护理计划
     * 
     * @param ids 需要删除的护理计划主键
     * @return 结果
     */
    @Override
    public int deleteNursingPlanByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0)
        {
            return 0;
        }
        if (nursingPlanMapper.existsNursingLevelReference(ids))
        {
            throw new ServiceException(PLAN_IN_USE);
        }
        try
        {
            return nursingPlanMapper.deleteNursingPlanByIds(ids);
        }
        catch (DataIntegrityViolationException e)
        {
            // 外键也会拦截在检查之后新建的关联。
            if (nursingPlanMapper.existsNursingLevelReference(ids))
            {
                throw new ServiceException(PLAN_IN_USE);
            }
            throw e;
        }
    }

    /**
     * 删除护理计划信息
     * 
     * @param id 护理计划主键
     * @return 结果
     */
    @Override
    public int deleteNursingPlanById(Long id)
    {
        return deleteNursingPlanByIds(new Long[] { id });
    }
}
