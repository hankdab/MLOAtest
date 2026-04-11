# OA系统一期接口清单

## 1. 说明

本接口清单用于指导一期后端开发，覆盖以下范围：

- 登录认证
- 用户、部门、角色、业务条线管理
- 客户与项目档案管理
- 外部极简报事入口
- 内部采购申请
- 审批、加签、抄送
- 附件与签名
- 执行与归档
- 筛选查询与批量导出
- 表单模板与审批规则配置

接口风格建议：

- RESTful 为主
- 统一前缀：`/api`
- 返回格式统一
- 列表接口统一支持分页
- 列表接口统一支持筛选条件

## 2. 统一返回结构建议

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

分页返回建议：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "list": [],
    "total": 0,
    "pageNo": 1,
    "pageSize": 20
  }
}
```

## 3. 认证接口

## 3.1 登录与当前用户

### `POST /api/auth/login`

用途：

- 用户登录

请求参数：

- `username`
- `password`

返回：

- `token`
- `userInfo`
- `roleCodes`

### `POST /api/auth/logout`

用途：

- 用户退出登录

### `GET /api/auth/me`

用途：

- 获取当前登录人信息

返回：

- 用户基本信息
- 角色
- 部门
- 菜单权限

### `POST /api/auth/change-password`

用途：

- 修改密码

## 4. 基础管理接口

## 4.1 用户管理

### `GET /api/system/users`

用途：

- 分页查询用户

筛选参数：

- `userType`
- `deptId`
- `roleCode`
- `keyword`
- `status`

### `POST /api/system/users`

用途：

- 新增用户

### `PUT /api/system/users/{id}`

用途：

- 编辑用户

### `GET /api/system/users/{id}`

用途：

- 查询用户详情

### `PUT /api/system/users/{id}/status`

用途：

- 启用/停用用户

### `PUT /api/system/users/{id}/reset-password`

用途：

- 重置密码

## 4.2 角色管理

### `GET /api/system/roles`

### `POST /api/system/roles`

### `PUT /api/system/roles/{id}`

### `GET /api/system/roles/{id}`

## 4.3 部门管理

### `GET /api/system/depts/tree`

### `POST /api/system/depts`

### `PUT /api/system/depts/{id}`

### `GET /api/system/depts/{id}`

## 4.4 业务条线管理

### `GET /api/system/business-lines`

### `POST /api/system/business-lines`

### `PUT /api/system/business-lines/{id}`

### `GET /api/system/business-lines/{id}`

## 4.5 字典管理

### `GET /api/system/dicts/{dictType}`

用途：

- 获取前端下拉字典

## 5. 客户与项目接口

## 5.1 客户档案

### `GET /api/customers`

筛选参数：

- `keyword`
- `status`

### `POST /api/customers`

### `PUT /api/customers/{id}`

### `GET /api/customers/{id}`

## 5.2 客户联系人

### `GET /api/customers/{customerId}/contacts`

### `POST /api/customers/{customerId}/contacts`

### `PUT /api/customers/contacts/{id}`

### `PUT /api/customers/contacts/{id}/reset-password`

## 5.3 项目管理

### `GET /api/projects`

筛选参数：

- `keyword`
- `businessLineId`
- `status`

### `POST /api/projects`

### `PUT /api/projects/{id}`

### `GET /api/projects/{id}`

### `GET /api/projects/{id}/members`

### `POST /api/projects/{id}/members`

### `PUT /api/projects/members/{id}`

## 6. 表单模板与引导配置接口

## 6.1 表单模板

### `GET /api/form-templates`

### `POST /api/form-templates`

### `PUT /api/form-templates/{id}`

### `GET /api/form-templates/{id}`

### `GET /api/form-templates/{id}/fields`

### `POST /api/form-templates/{id}/fields`

### `PUT /api/form-template-fields/{id}`

## 6.2 外部引导配置

### `GET /api/guides/scenes`

### `POST /api/guides/scenes`

### `PUT /api/guides/scenes/{id}`

### `GET /api/guides/scenes/{id}/questions`

### `POST /api/guides/scenes/{id}/questions`

### `PUT /api/guides/questions/{id}`

### `GET /api/guides/questions/{id}/options`

### `POST /api/guides/questions/{id}/options`

### `PUT /api/guides/options/{id}`

### `GET /api/guides/route-rules`

### `POST /api/guides/route-rules`

### `PUT /api/guides/route-rules/{id}`

## 7. 申请接口

## 7.1 外部极简报事

### `POST /api/external/requests/simple`

用途：

- 外部客户提交极简报事单

请求参数：

- `requestDate`
- `requestType`
- `demandDesc`

返回：

- 申请单号
- 当前状态
- 自动匹配的业务条线

### `GET /api/external/requests/my`

用途：

- 查询外部客户自己的申请

筛选参数：

- `requestType`
- `status`
- `dateStart`
- `dateEnd`

### `GET /api/external/requests/{id}`

用途：

- 查询外部申请详情

## 7.2 内部采购申请

### `GET /api/internal/purchase/templates`

用途：

- 获取内部可选预设模板

筛选参数：

- `deptId`
- `businessLineId`

### `POST /api/internal/purchase/requests`

用途：

- 新增内部采购申请

请求参数重点：

- `templateId`
- `requestDate`
- `projectId`
- `purchasePurpose`
- `contactName`
- `contactMobile`
- `laborHandlingFee`
- `otherExtraFee`
- `items`

### `PUT /api/internal/purchase/requests/{id}`

用途：

- 编辑内部采购申请

### `GET /api/internal/purchase/requests/{id}`

用途：

- 查询内部采购申请详情

## 7.3 申请总列表与详情

### `GET /api/requests`

用途：

- 分页查询申请总列表

筛选参数：

- `projectId`
- `requestType`
- `status`
- `processStatus`
- `dateStart`
- `dateEnd`
- `applicantType`
- `keyword`

说明：

- `processStatus` 至少支持：
  - `processing`
  - `completed`

### `GET /api/requests/{id}`

用途：

- 查询申请详情

返回建议包含：

- 主表信息
- 扩展表信息
- 采购明细
- 比价信息
- 附件信息
- 审批时间线
- 执行记录

### `PUT /api/requests/{id}/accept`

用途：

- 内部经办员受理外部极简报事单，并补充详细信息

### `PUT /api/requests/{id}/cancel`

用途：

- 撤销申请

## 7.4 预算与比价校验

### `GET /api/requests/{id}/budget-check`

用途：

- 查询当前申请预算校验结果

### `POST /api/requests/{id}/compare-quotes`

用途：

- 新增比价记录

### `PUT /api/requests/compare-quotes/{quoteId}`

用途：

- 编辑比价记录

### `GET /api/requests/{id}/compare-quotes`

用途：

- 查询比价记录

## 8. 审批接口

## 8.1 待办与已办

### `GET /api/approvals/todo`

筛选参数：

- `projectId`
- `requestType`
- `processStatus`
- `dateStart`
- `dateEnd`

### `GET /api/approvals/done`

筛选参数：

- `projectId`
- `requestType`
- `processStatus`
- `dateStart`
- `dateEnd`

### `GET /api/approvals/cc`

用途：

- 查询抄送给我的单据

筛选参数：

- `projectId`
- `requestType`
- `processStatus`
- `dateStart`
- `dateEnd`

## 8.2 审批动作

### `POST /api/approvals/{requestId}/agree`

请求参数：

- `comment`
- `signatureFileId`

### `POST /api/approvals/{requestId}/reject`

请求参数：

- `comment`
- `signatureFileId`

### `POST /api/approvals/{requestId}/return`

请求参数：

- `comment`
- `signatureFileId`

### `POST /api/approvals/{requestId}/addsign`

请求参数：

- `comment`
- `targetUserId`

### `POST /api/approvals/{requestId}/cc`

请求参数：

- `comment`
- `targetUserIds`

### `GET /api/approvals/{requestId}/timeline`

用途：

- 查询审批进度时间线

## 9. 附件与签名接口

## 9.1 附件上传

### `POST /api/files/upload`

用途：

- 上传图片、附件、报价单、结果文件

请求参数：

- `file`
- `bizType`
- `bizId`
- `fileType`

### `GET /api/files`

筛选参数：

- `requestId`
- `bizType`
- `fileType`

### `DELETE /api/files/{id}`

用途：

- 删除附件

## 9.2 签名文件

### `POST /api/signatures/upload`

用途：

- 上传签名图片

### `GET /api/signatures/{id}`

用途：

- 查询签名信息

## 10. 执行与归档接口

## 10.1 执行任务

### `GET /api/executions/todo`

### `GET /api/executions/processing`

### `GET /api/executions/completed`

### `POST /api/executions`

用途：

- 新增执行记录或指派执行人

### `PUT /api/executions/{id}`

用途：

- 更新执行计划或执行结果

## 10.2 归档

### `POST /api/archives`

用途：

- 归档申请单

### `GET /api/archives`

用途：

- 查询归档记录

## 11. 筛选查询与导出接口

## 11.1 列表筛选查询

### `GET /api/query/requests`

用途：

- 统一查询申请列表，可供后台列表页和导出中心复用

筛选参数：

- `projectId`
- `requestType`
- `processStatus`
- `dateStart`
- `dateEnd`
- `pageNo`
- `pageSize`

说明：

- `processStatus` 需支持 `processing`、`completed`

## 11.2 导出

### `POST /api/exports/request-pdf`

用途：

- 导出单个申请单 PDF

请求参数：

- `requestId`

### `POST /api/exports/request-batch`

用途：

- 批量导出申请单

请求参数支持两种模式：

- `requestIds`
- 或筛选条件：
  - `projectId`
  - `requestType`
  - `processStatus`
  - `dateStart`
  - `dateEnd`

返回：

- 导出任务号
- 下载地址

### `GET /api/exports/tasks`

用途：

- 查询导出任务记录

## 12. 审批规则与流程配置接口

## 12.1 审批规则

### `GET /api/approval-rules`

筛选参数：

- `requestType`
- `businessLineId`
- `projectId`

### `POST /api/approval-rules`

### `PUT /api/approval-rules/{id}`

### `GET /api/approval-rules/{id}`

## 12.2 流程模板

### `GET /api/workflows/templates`

### `POST /api/workflows/templates`

### `PUT /api/workflows/templates/{id}`

### `GET /api/workflows/templates/{id}`

## 13. 消息接口

### `GET /api/messages`

用途：

- 查询消息列表

筛选参数：

- `messageType`
- `readStatus`

### `PUT /api/messages/{id}/read`

用途：

- 标记已读

## 14. 日志接口

### `GET /api/logs/operation`

### `GET /api/logs/login`

## 15. 一期优先实现顺序

建议后端接口开发顺序：

1. 登录认证
2. 用户、部门、角色、项目、客户基础接口
3. 外部极简报事接口
4. 内部采购申请接口
5. 申请总列表与详情接口
6. 审批待办、同意、驳回、退回、时间线
7. 附件上传与签名上传
8. 执行记录
9. 筛选查询与批量导出
10. 审批规则配置与模板配置

