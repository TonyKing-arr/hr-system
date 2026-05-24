package com.hr.workflow.controller;

import com.hr.workflow.dto.*;
import com.hr.workflow.service.*;
import com.hr.common.dto.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "工作流引擎", description = "工作流引擎接口")
@RestController
@RequestMapping("/api/v1/workflow")
@RequiredArgsConstructor
public class WorkflowController {

    private final WorkflowEngine workflowEngine;
    private final ApprovalActionService approvalActionService;

    @Operation(summary = "部署流程定义")
    @PostMapping("/definition/deploy")
    public Result<String> deployWorkflow(@RequestBody WorkflowDeployDTO dto) {
        return Result.success(workflowEngine.deployWorkflow(dto));
    }

    @Operation(summary = "启动流程实例")
    @PostMapping("/instance/start")
    public Result<String> startWorkflow(@RequestBody WorkflowStartDTO dto) {
        return Result.success(workflowEngine.startWorkflow(dto));
    }

    @Operation(summary = "挂起流程")
    @PutMapping("/instance/{instanceNo}/suspend")
    public Result<Void> suspendWorkflow(@PathVariable String instanceNo, @RequestParam String reason) {
        workflowEngine.suspendWorkflow(instanceNo, reason);
        return Result.success();
    }

    @Operation(summary = "恢复流程")
    @PutMapping("/instance/{instanceNo}/resume")
    public Result<Void> resumeWorkflow(@PathVariable String instanceNo) {
        workflowEngine.resumeWorkflow(instanceNo);
        return Result.success();
    }

    @Operation(summary = "取消流程")
    @PutMapping("/instance/{instanceNo}/cancel")
    public Result<Void> cancelWorkflow(@PathVariable String instanceNo, @RequestParam String reason) {
        workflowEngine.cancelWorkflow(instanceNo, reason);
        return Result.success();
    }

    @Operation(summary = "流程实例详情")
    @GetMapping("/instance/{instanceNo}")
    public Result<WorkflowInstanceDTO> getWorkflowInstance(@PathVariable String instanceNo) {
        return Result.success(workflowEngine.getWorkflowInstance(instanceNo));
    }

    @Operation(summary = "流程进度")
    @GetMapping("/instance/{instanceNo}/progress")
    public Result<WorkflowProgressDTO> getWorkflowProgress(@PathVariable String instanceNo) {
        return Result.success(workflowEngine.getWorkflowProgress(instanceNo));
    }

    @Operation(summary = "审批通过")
    @PostMapping("/approval/approve")
    public Result<Void> approve(@RequestBody ApprovalActionDTO dto) {
        approvalActionService.approve(dto);
        return Result.success();
    }

    @Operation(summary = "审批拒绝")
    @PostMapping("/approval/reject")
    public Result<Void> reject(@RequestBody ApprovalActionDTO dto) {
        approvalActionService.reject(dto);
        return Result.success();
    }

    @Operation(summary = "退回上一节点")
    @PostMapping("/approval/return")
    public Result<Void> returnToPrevious(@RequestBody ApprovalActionDTO dto) {
        approvalActionService.returnToPrevious(dto);
        return Result.success();
    }

    @Operation(summary = "审批转交")
    @PostMapping("/approval/transfer")
    public Result<Void> transfer(@RequestBody TransferDTO dto) {
        approvalActionService.transfer(dto);
        return Result.success();
    }

    @Operation(summary = "审批加签")
    @PostMapping("/approval/add-sign")
    public Result<Void> addSign(@RequestBody AddSignDTO dto) {
        approvalActionService.addSign(dto);
        return Result.success();
    }

    @Operation(summary = "催办")
    @PostMapping("/approval/urge")
    public Result<Void> urge(@RequestBody UrgeDTO dto) {
        approvalActionService.urge(dto);
        return Result.success();
    }

    @Operation(summary = "审批记录")
    @GetMapping("/approval/records/{instanceNo}")
    public Result<List<ApprovalRecordDTO>> getApprovalRecords(@PathVariable String instanceNo) {
        return Result.success(approvalActionService.getApprovalRecords(instanceNo));
    }

    @Operation(summary = "待办列表")
    @GetMapping("/approval/pending/{approverId}")
    public Result<List<ApprovalRecordDTO>> getPendingApprovals(@PathVariable String approverId) {
        return Result.success(approvalActionService.getPendingApprovals(approverId));
    }
}