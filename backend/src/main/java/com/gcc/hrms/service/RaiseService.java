package com.gcc.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gcc.hrms.common.BusinessException;
import com.gcc.hrms.dto.RaiseRequest;
import com.gcc.hrms.dto.RaiseReviewRequest;
import com.gcc.hrms.dto.RaiseView;
import com.gcc.hrms.entity.Department;
import com.gcc.hrms.entity.Employee;
import com.gcc.hrms.entity.SalaryAdjustmentRequest;
import com.gcc.hrms.entity.SysUser;
import com.gcc.hrms.mapper.DepartmentMapper;
import com.gcc.hrms.mapper.EmployeeMapper;
import com.gcc.hrms.mapper.SalaryAdjustmentRequestMapper;
import com.gcc.hrms.mapper.SysUserMapper;
import com.gcc.hrms.security.LoginUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RaiseService {

    public static final String PENDING_MANAGER = "PENDING_MANAGER";
    public static final String PENDING_HR = "PENDING_HR";
    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";
    public static final String REVOKED = "REVOKED";

    private final SalaryAdjustmentRequestMapper requestMapper;
    private final EmployeeMapper employeeMapper;
    private final DepartmentMapper departmentMapper;
    private final SysUserMapper userMapper;

    public RaiseService(SalaryAdjustmentRequestMapper requestMapper,
                        EmployeeMapper employeeMapper,
                        DepartmentMapper departmentMapper,
                        SysUserMapper userMapper) {
        this.requestMapper = requestMapper;
        this.employeeMapper = employeeMapper;
        this.departmentMapper = departmentMapper;
        this.userMapper = userMapper;
    }

    @Transactional
    public RaiseView submit(RaiseRequest request, LoginUser user) {
        if (user.employeeId() == null) {
            throw new BusinessException("当前账号未关联员工，无法提交调薪申请");
        }
        Employee employee = requireEmployee(user.employeeId());
        if (!"ACTIVE".equals(employee.getStatus())) {
            throw new BusinessException("离职员工不能提交调薪申请");
        }
        BigDecimal target = request.targetSalary().setScale(2, java.math.RoundingMode.HALF_UP);
        if (target.compareTo(employee.getBaseSalary()) <= 0) {
            throw new BusinessException("期望工资必须高于当前基本工资");
        }
        Long pending = requestMapper.selectCount(new LambdaQueryWrapper<SalaryAdjustmentRequest>()
                .eq(SalaryAdjustmentRequest::getEmployeeId, employee.getId())
                .in(SalaryAdjustmentRequest::getStatus, PENDING_MANAGER, PENDING_HR));
        if (pending != null && pending > 0) {
            throw new BusinessException("已有待审批的调薪申请，请等待处理");
        }
        SalaryAdjustmentRequest entity = new SalaryAdjustmentRequest();
        entity.setEmployeeId(employee.getId());
        entity.setCurrentSalary(employee.getBaseSalary());
        entity.setTargetSalary(target);
        entity.setReason(request.reason().trim());
        entity.setStatus(PENDING_MANAGER);
        entity.setSubmitterUserId(user.id());
        requestMapper.insert(entity);
        return view(entity);
    }

    public List<RaiseView> list(LoginUser user) {
        LambdaQueryWrapper<SalaryAdjustmentRequest> query = new LambdaQueryWrapper<>();
        if ("EMPLOYEE".equals(user.role())) {
            if (user.employeeId() == null) {
                return List.of();
            }
            query.eq(SalaryAdjustmentRequest::getEmployeeId, user.employeeId());
        } else if ("MANAGER".equals(user.role())) {
            List<Long> memberIds = departmentMembers(user);
            if (memberIds.isEmpty()) {
                return List.of();
            }
            query.in(SalaryAdjustmentRequest::getEmployeeId, memberIds);
        }
        query.orderByDesc(SalaryAdjustmentRequest::getId);
        return requestMapper.selectList(query).stream().map(this::view).toList();
    }

    @Transactional
    public RaiseView review(Long id, RaiseReviewRequest request, LoginUser user) {
        SalaryAdjustmentRequest entity = requestMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "调薪申请不存在");
        }
        boolean approve = "APPROVE".equals(request.decision());
        String comment = StringUtils.hasText(request.comment()) ? request.comment().trim() : null;
        if ("MANAGER".equals(user.role())) {
            if (!PENDING_MANAGER.equals(entity.getStatus())) {
                throw new BusinessException("该申请不在经理审批阶段");
            }
            if (!departmentMembers(user).contains(entity.getEmployeeId())) {
                throw new BusinessException(HttpStatus.FORBIDDEN, "只能审批本部门员工的申请");
            }
            entity.setManagerUserId(user.id());
            entity.setManagerComment(comment);
            entity.setManagerReviewedAt(LocalDateTime.now());
            entity.setStatus(approve ? PENDING_HR : REJECTED);
        } else if ("HR".equals(user.role()) || "ADMIN".equals(user.role())) {
            if (!PENDING_HR.equals(entity.getStatus())) {
                throw new BusinessException("该申请不在 HR 审批阶段");
            }
            entity.setHrUserId(user.id());
            entity.setHrComment(comment);
            entity.setHrReviewedAt(LocalDateTime.now());
            entity.setStatus(approve ? APPROVED : REJECTED);
            if (approve) {
                Employee employee = requireEmployee(entity.getEmployeeId());
                employee.setBaseSalary(entity.getTargetSalary());
                employeeMapper.updateById(employee);
            }
        } else {
            throw new BusinessException(HttpStatus.FORBIDDEN, "没有审批调薪申请的权限");
        }
        requestMapper.updateById(entity);
        return view(entity);
    }

    @Transactional
    public RaiseView revoke(Long id, LoginUser user) {
        SalaryAdjustmentRequest entity = requestMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "调薪申请不存在");
        }
        if (!PENDING_MANAGER.equals(entity.getStatus())) {
            throw new BusinessException("只有待经理审批的申请可以撤销");
        }
        if (!user.id().equals(entity.getSubmitterUserId())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "只能撤销本人提交的申请");
        }
        entity.setStatus(REVOKED);
        entity.setRevokedAt(LocalDateTime.now());
        requestMapper.updateById(entity);
        return view(entity);
    }

    @Transactional
    public RaiseView sendBack(Long id, LoginUser user) {
        SalaryAdjustmentRequest entity = requestMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "调薪申请不存在");
        }
        if (!PENDING_HR.equals(entity.getStatus())) {
            throw new BusinessException("只有待 HR 审批的申请可以打回经理");
        }
        if (!"HR".equals(user.role()) && !"ADMIN".equals(user.role())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "没有打回该申请的权限");
        }
        entity.setStatus(PENDING_MANAGER);
        entity.setHrUserId(user.id());
        entity.setHrComment("HR 打回，请部门经理重新确认");
        entity.setHrReviewedAt(LocalDateTime.now());
        requestMapper.sendBackToManager(
                entity.getId(),
                PENDING_MANAGER,
                user.id(),
                "HR 打回，请部门经理重新确认",
                LocalDateTime.now()
        );
        entity = requestMapper.selectById(id);
        return view(entity);
    }

    private List<Long> departmentMembers(LoginUser user) {
        if (user.employeeId() == null) {
            return List.of();
        }
        Long departmentId = departmentMapper.selectList(null).stream()
                .filter(department -> user.employeeId().equals(department.getManagerEmployeeId()))
                .map(Department::getId)
                .findFirst()
                .orElse(null);
        if (departmentId == null) {
            return List.of();
        }
        return employeeMapper.selectList(new LambdaQueryWrapper<Employee>()
                        .eq(Employee::getDepartmentId, departmentId))
                .stream()
                .map(Employee::getId)
                .toList();
    }

    private Employee requireEmployee(Long id) {
        Employee employee = employeeMapper.selectById(id);
        if (employee == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "员工不存在");
        }
        return employee;
    }

    private RaiseView view(SalaryAdjustmentRequest entity) {
        Employee employee = employeeMapper.selectById(entity.getEmployeeId());
        Department department = employee == null ? null : departmentMapper.selectById(employee.getDepartmentId());
        Map<Long, SysUser> users = userMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        SysUser manager = entity.getManagerUserId() == null ? null : users.get(entity.getManagerUserId());
        SysUser hr = entity.getHrUserId() == null ? null : users.get(entity.getHrUserId());
        SysUser submitter = entity.getSubmitterUserId() == null ? null : users.get(entity.getSubmitterUserId());
        return new RaiseView(
                entity.getId(),
                entity.getEmployeeId(),
                employee == null ? null : employee.getEmpNo(),
                employee == null ? null : employee.getName(),
                department == null ? null : department.getName(),
                entity.getCurrentSalary(),
                entity.getTargetSalary(),
                entity.getReason(),
                entity.getStatus(),
                submitter == null ? null : submitter.getDisplayName(),
                entity.getCreatedAt(),
                manager == null ? null : manager.getDisplayName(),
                entity.getManagerComment(),
                entity.getManagerReviewedAt(),
                hr == null ? null : hr.getDisplayName(),
                entity.getHrComment(),
                entity.getHrReviewedAt(),
                entity.getRevokedAt(),
                entity.getCreatedAt()
        );
    }
}
