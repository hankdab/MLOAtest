# OA系统数据库设计总表

## 1. 设计目标

本数据库设计用于支撑以下一期核心能力：

- 内外部用户管理
- 客户预建档
- 部门、角色、岗位、业务条线管理
- 项目档案管理
- 内部预设表单
- 外部引导式申报
- 维修/采购/项目申请
- 多级审批、加签、抄送
- 审批进度与项目展示
- 预算控制、超预算提醒
- 报价单/比价审核
- 手写电子签名
- 照片与附件留痕
- 执行记录与归档
- PDF/ZIP 导出

## 2. 设计原则

- 采用“基础表 + 业务主表 + 明细表 + 流程表 + 附件表”的结构
- 流程引擎数据与业务单据数据逻辑分离
- 金额类字段统一使用 `decimal(18,2)`
- 所有业务表保留创建时间、更新时间、创建人、更新人
- 所有申请主表都具备统一状态字段，便于列表和统计
- 所有上传文件统一走附件中心，按业务类型和用途分类

## 3. 表分类总览

### 3.1 基础组织权限表

- `sys_user` 用户表
- `sys_role` 角色表
- `sys_user_role` 用户角色关联表
- `sys_dept` 部门表
- `sys_post` 岗位表
- `sys_user_post` 用户岗位关联表
- `sys_menu` 菜单权限表
- `sys_dict_type` 字典类型表
- `sys_dict_data` 字典数据表
- `sys_business_line` 业务条线表

### 3.2 外部客户与项目档案表

- `ext_customer` 外部客户主表
- `ext_customer_contact` 外部联系人表
- `project_info` 项目主表
- `project_member` 项目成员表
- `project_customer_rel` 项目与客户关联表

### 3.3 表单与引导配置表

- `form_template` 表单模板表
- `form_template_field` 模板字段表
- `guide_scene` 外部引导场景表
- `guide_question` 引导问题表
- `guide_option` 引导选项表
- `guide_route_rule` 引导分流规则表

### 3.4 申请业务表

- `request_form` 申请主表
- `request_repair` 维修申请扩展表
- `request_project` 项目申请扩展表
- `request_purchase` 采购申请扩展表
- `request_purchase_item` 采购明细表
- `request_compare_quote` 比价记录表

### 3.5 审批与流程表

- `workflow_instance` 业务流程实例映射表
- `workflow_task_record` 流程任务记录表
- `approval_record` 审批记录表
- `approval_cc_record` 抄送记录表
- `approval_addsign_record` 加签记录表
- `approval_actor_rule` 审批人规则表

### 3.6 文件与签名表

- `attachment_file` 附件表
- `signature_file` 签名文件表

### 3.7 执行与归档表

- `execution_record` 执行记录表
- `archive_record` 归档记录表

### 3.8 通知与日志表

- `notice_message` 消息通知表
- `operation_log` 操作日志表
- `login_log` 登录日志表

## 4. 核心表详细设计

## 4.1 用户与组织

### 4.1.1 `sys_user`

用途：

- 存储系统全部登录用户，包括内部用户与外部客户账号

关键字段：

- `id` bigint PK
- `user_type` varchar(20)
  - `internal`
  - `external`
- `username` varchar(50)
- `password_hash` varchar(255)
- `real_name` varchar(50)
- `mobile` varchar(20)
- `email` varchar(100)
- `dept_id` bigint
- `status` tinyint
- `last_login_time` datetime
- `created_at` datetime
- `updated_at` datetime

说明：

- 外部客户账号也统一进入用户体系，但资料详情单独放在客户表

### 4.1.2 `sys_role`

用途：

- 存储系统角色

关键字段：

- `id`
- `role_code`
- `role_name`
- `status`
- `remark`

建议角色：

- `admin`
- `employee`
- `handler`
- `project_manager`
- `leader`
- `executor`
- `archivist`
- `external_customer`

### 4.1.3 `sys_dept`

用途：

- 存储公司部门树结构

关键字段：

- `id`
- `parent_id`
- `dept_name`
- `dept_code`
- `leader_user_id`
- `status`

### 4.1.4 `sys_business_line`

用途：

- 存储业务条线

关键字段：

- `id`
- `line_code`
- `line_name`
- `dept_id`
- `status`
- `remark`

说明：

- 审批人默认按业务条线配置

## 4.2 客户与项目

### 4.2.1 `ext_customer`

用途：

- 外部客户主档案，由内部预先建档

关键字段：

- `id`
- `customer_code`
- `customer_name`
- `customer_type`
- `address`
- `industry_type`
- `status`
- `created_by`
- `created_at`

### 4.2.2 `ext_customer_contact`

用途：

- 一个客户单位下可维护多个联系人账号

关键字段：

- `id`
- `customer_id`
- `user_id`
- `contact_name`
- `mobile`
- `email`
- `is_default`
- `status`

### 4.2.3 `project_info`

用途：

- 存储项目基础信息

关键字段：

- `id`
- `project_code`
- `project_name`
- `business_line_id`
- `dept_id`
- `customer_id`
- `project_manager_id`
- `leader_user_id`
- `budget_amount` decimal(18,2)
- `used_budget_amount` decimal(18,2)
- `status`
- `start_date`
- `end_date`
- `remark`

说明：

- 用于审批关联项目展示
- 可用于项目级预算控制
- 可覆盖默认审批人

## 4.3 表单模板与引导配置

### 4.3.1 `form_template`

用途：

- 配置内部预设模板与外部申请模板

关键字段：

- `id`
- `template_code`
- `template_name`
- `template_type`
  - `internal_purchase`
  - `external_repair`
  - `external_purchase`
  - `external_project`
- `business_line_id`
- `dept_id`
- `default_workflow_code`
- `default_cc_rule_id`
- `status`
- `sort_no`

### 4.3.2 `form_template_field`

用途：

- 定义表单字段、是否必填、显示顺序、默认值

关键字段：

- `id`
- `template_id`
- `field_code`
- `field_name`
- `field_type`
- `is_required`
- `default_value`
- `is_visible`
- `sort_no`

### 4.3.3 `guide_scene`

用途：

- 外部引导式申报场景配置

关键字段：

- `id`
- `scene_code`
- `scene_name`
- `status`
- `remark`

### 4.3.4 `guide_question`

用途：

- 引导问题配置

关键字段：

- `id`
- `scene_id`
- `question_title`
- `question_type`
- `sort_no`
- `is_required`

### 4.3.5 `guide_option`

用途：

- 引导问题选项配置

关键字段：

- `id`
- `question_id`
- `option_label`
- `option_value`
- `sort_no`

### 4.3.6 `guide_route_rule`

用途：

- 根据引导答案自动匹配目标模板、审批链和默认处理人
- 外部极简申报只需支撑“时间、类型、需求说明”三项输入

关键字段：

- `id`
- `scene_id`
- `rule_name`
- `match_expression`
- `target_template_id`
- `target_business_line_id`
- `target_project_id`
- `target_handler_user_id`
- `status`

## 4.4 申请主表与扩展表

### 4.4.1 `request_form`

用途：

- 所有申请单的统一主表

关键字段：

- `id`
- `request_no`
- `request_type`
  - `repair`
  - `purchase`
  - `project`
- `applicant_type`
  - `internal`
  - `external`
- `template_id`
- `business_line_id`
- `project_id`
- `customer_id`
- `customer_contact_id`
- `dept_id`
- `applicant_user_id`
- `title`
- `content`
- `request_date`
- `status`
  - `draft`
  - `submitted`
  - `processing`
  - `rejected`
  - `returned`
  - `approved`
  - `executing`
  - `completed`
  - `archived`
- `current_node_code`
- `current_node_name`
- `current_approver_user_id`
- `budget_control_result`
  - `normal`
  - `warning`
  - `over_limit`
- `total_amount` decimal(18,2)
- `remark`
- `created_at`
- `updated_at`

说明：

- 所有申请列表统一从这张主表查询
- 外部极简入口提交后，先生成申请主表记录，再由内部受理人员补充业务扩展信息

### 4.4.2 `request_purchase`

用途：

- 采购申请扩展信息，内外部采购共用

关键字段：

- `id`
- `request_id`
- `purchase_scene`
- `receive_address`
- `contact_name`
- `contact_mobile`
- `purchase_purpose`
- `cost_belong_type`
- `purchase_amount` decimal(18,2)
- `labor_handling_fee` decimal(18,2)
- `other_extra_fee` decimal(18,2)
- `final_total_amount` decimal(18,2)
- `is_compare_required`
- `compare_vendor_count`
- `recommended_vendor_name`
- `budget_amount` decimal(18,2)
- `budget_balance_amount` decimal(18,2)
- `is_over_budget`

### 4.4.3 `request_purchase_item`

用途：

- 采购明细行

关键字段：

- `id`
- `request_id`
- `item_name`
- `item_spec`
- `item_unit`
- `item_qty` decimal(18,2)
- `item_price` decimal(18,2)
- `item_amount` decimal(18,2)
- `remark`
- `sort_no`

### 4.4.4 `request_compare_quote`

用途：

- 存储比价和报价审核信息

关键字段：

- `id`
- `request_id`
- `vendor_name`
- `quote_amount` decimal(18,2)
- `quote_date`
- `is_recommended`
- `quote_file_id`
- `remark`

说明：

- 一期可先要求上传多个报价附件并标识推荐供应商

### 4.4.5 `request_repair`

用途：

- 维修申请扩展信息

关键字段：

- `id`
- `request_id`
- `site_address`
- `issue_desc`
- `urgent_level`
- `expect_finish_time`
- `onsite_desc`

### 4.4.6 `request_project`

用途：

- 项目申请扩展信息

关键字段：

- `id`
- `request_id`
- `project_category`
- `project_goal`
- `project_desc`
- `expect_start_date`
- `expect_end_date`
- `estimated_amount` decimal(18,2)

## 4.5 审批与流程

### 4.5.1 `workflow_instance`

用途：

- 业务申请单与流程引擎实例映射

关键字段：

- `id`
- `request_id`
- `workflow_engine`
- `process_definition_key`
- `process_instance_id`
- `process_status`
- `started_by`
- `started_at`
- `ended_at`

### 4.5.2 `workflow_task_record`

用途：

- 每个流程节点的任务处理记录

关键字段：

- `id`
- `request_id`
- `process_instance_id`
- `task_id`
- `node_code`
- `node_name`
- `assignee_user_id`
- `task_status`
- `received_at`
- `completed_at`

### 4.5.3 `approval_record`

用途：

- 审批动作的业务记录

关键字段：

- `id`
- `request_id`
- `task_record_id`
- `approval_type`
  - `agree`
  - `reject`
  - `return`
  - `transfer`
  - `addsign`
  - `cc`
- `approver_user_id`
- `approval_comment`
- `signature_file_id`
- `approved_at`

### 4.5.4 `approval_cc_record`

用途：

- 抄送记录

关键字段：

- `id`
- `request_id`
- `cc_user_id`
- `cc_from_user_id`
- `cc_reason`
- `read_status`
- `read_time`

### 4.5.5 `approval_addsign_record`

用途：

- 加签记录

关键字段：

- `id`
- `request_id`
- `origin_task_record_id`
- `addsign_user_id`
- `addsign_type`
- `status`
- `completed_at`

### 4.5.6 `approval_actor_rule`

用途：

- 默认审批人和抄送规则配置

关键字段：

- `id`
- `rule_name`
- `request_type`
- `business_line_id`
- `dept_id`
- `project_id`
- `handler_user_id`
- `project_manager_id`
- `leader_user_id`
- `default_cc_user_ids`
- `status`

说明：

- 管理员可修改这张表，调整默认审批链

## 4.6 附件与签名

### 4.6.1 `attachment_file`

用途：

- 存储业务附件和照片

关键字段：

- `id`
- `request_id`
- `biz_type`
- `biz_id`
- `file_type`
  - `evidence_photo`
  - `goods_photo`
  - `damage_photo`
  - `quote_file`
  - `contract_file`
  - `result_file`
  - `other_file`
- `file_name`
- `file_ext`
- `file_size`
- `storage_type`
- `storage_path`
- `uploaded_by`
- `uploaded_at`

### 4.6.2 `signature_file`

用途：

- 存储电子签名文件

关键字段：

- `id`
- `request_id`
- `approval_record_id`
- `sign_user_id`
- `file_name`
- `storage_path`
- `signed_at`

## 4.7 执行与归档

### 4.7.1 `execution_record`

用途：

- 审批通过后的执行过程记录

关键字段：

- `id`
- `request_id`
- `executor_user_id`
- `execute_plan`
- `execute_result`
- `status`
- `started_at`
- `finished_at`

### 4.7.2 `archive_record`

用途：

- 业务归档记录

关键字段：

- `id`
- `request_id`
- `archive_no`
- `archive_user_id`
- `archive_status`
- `archive_time`
- `archive_remark`

## 4.8 通知与日志

### 4.8.1 `notice_message`

用途：

- 站内消息与后续微信通知映射

关键字段：

- `id`
- `request_id`
- `message_type`
  - `submit_success`
  - `todo_remind`
  - `reject_notice`
  - `return_notice`
  - `approve_notice`
  - `cc_notice`
  - `addsign_notice`
  - `finish_notice`
- `receiver_user_id`
- `message_title`
- `message_content`
- `read_status`
- `read_time`
- `sent_at`

### 4.8.2 `operation_log`

用途：

- 记录关键业务操作日志

关键字段：

- `id`
- `user_id`
- `request_id`
- `operation_type`
- `operation_desc`
- `ip`
- `created_at`

## 5. 核心关系说明

### 5.1 主关系

- 一个 `project_info` 可关联多个申请单
- 一个 `request_form` 对应一个具体扩展表记录
- 一个 `request_form` 可对应多条采购明细
- 一个 `request_form` 可对应多条审批记录
- 一个 `request_form` 可对应多条附件和照片
- 一个 `request_form` 对应一个或多个流程任务记录
- 一个客户可关联多个联系人

### 5.2 预算关系

- 预算可先按项目维度控制
- 后续可扩展部门维度预算表
- 申请提交时校验预算余额
- 超预算时写入 `budget_control_result`

## 6. 一期建议强制字段

这些字段建议作为一期必填：

- 申请类型
- 申请日期
- 申请人
- 业务条线
- 项目
- 联系人
- 联系电话
- 标题
- 采购明细中的品名、规格、数量、单价
- 人力搬运费

按业务类型补充：

- 维修申请必须有问题描述和现场地址
- 采购申请必须有至少一条采购明细
- 项目申请必须有关联项目或项目目标说明

## 7. 二期预留扩展

- `budget_dept_control` 部门预算表
- `supplier_info` 供应商表
- `request_contract` 合同表
- `wechat_bind` 微信绑定表
- `app_version` 移动端版本表
- `print_template` 打印模板表

## 8. 下一步建议

基于这份数据库设计，后续按以下顺序推进：

1. 输出 ER 图
2. 输出字段级 SQL 建表脚本
3. 初始化后端工程
4. 先落基础表与申请主链路
5. 再接流程引擎、签名、导出、移动端
