package com.admin.backend.service;

import com.admin.backend.entity.ApprovalApply;
import com.admin.backend.entity.ApprovalLog;
import com.admin.backend.mapper.ApprovalApplyMapper;
import com.admin.backend.mapper.ApprovalLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ApprovalService {

    @Autowired
    private ApprovalApplyMapper applyMapper;

    @Autowired
    private ApprovalLogMapper logMapper;

    // 用户发起申请
    public void submit(Long userId, String title, String content) {
        ApprovalApply apply = new ApprovalApply();
        apply.setApplyNo("APL" + DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now()));
        apply.setUserId(userId);
        apply.setTitle(title);
        apply.setContent(content);
        apply.setStatus(0);  // 审批中
        applyMapper.insert(apply);

        // 记录操作日志
        saveLog(apply.getId(), userId, "SUBMIT", null);
    }

    // 管理员审批通过
    public void approve(Long applyId, Long operatorId) {
        updateApplyStatus(applyId, 1);  // 1=已通过
        saveLog(applyId, operatorId, "APPROVE", null);
    }

    // 管理员打回
    public void reject(Long applyId, Long operatorId, String comment) {
        if (comment == null || comment.isBlank()) {
            throw new RuntimeException("打回时必须填写原因");
        }
        updateApplyStatus(applyId, 2);  // 2=已打回
        saveLog(applyId, operatorId, "REJECT", comment);
    }

    // 查询所有申请（管理员用，可按状态筛选）
    public Page<ApprovalApply> listAll(int pageNum, int pageSize, Integer status) {
        Page<ApprovalApply> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ApprovalApply> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(ApprovalApply::getStatus, status);
        }
        return applyMapper.selectPage(page, wrapper);
    }

    // 查询我的申请（普通用户用）
    public Page<ApprovalApply> listMine(int pageNum, int pageSize, Long userId) {
        Page<ApprovalApply> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ApprovalApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApprovalApply::getUserId, userId);
        return applyMapper.selectPage(page, wrapper);
    }

    // 查看某条申请的审批历史
    public List<ApprovalLog> listLogs(Long applyId) {
        LambdaQueryWrapper<ApprovalLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ApprovalLog::getApplyId, applyId).orderByAsc(ApprovalLog::getCreatedAt);
        return logMapper.selectList(wrapper);
    }

    private void updateApplyStatus(Long applyId, Integer status) {
        ApprovalApply apply = new ApprovalApply();
        apply.setId(applyId);
        apply.setStatus(status);
        applyMapper.updateById(apply);
    }

    private void saveLog(Long applyId, Long operatorId, String action, String comment) {
        ApprovalLog log = new ApprovalLog();
        log.setApplyId(applyId);
        log.setOperatorId(operatorId);
        log.setAction(action);
        log.setComment(comment);
        logMapper.insert(log);
    }
}
