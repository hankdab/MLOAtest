CREATE DATABASE IF NOT EXISTS `mulin_oa`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE `mulin_oa`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS `sys_dept` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `parent_id` BIGINT NOT NULL DEFAULT 0,
  `dept_name` VARCHAR(100) NOT NULL,
  `dept_code` VARCHAR(50) NOT NULL,
  `leader_user_id` BIGINT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `sort_no` INT NOT NULL DEFAULT 0,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_dept_code` (`dept_code`),
  KEY `idx_sys_dept_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='部门表';

CREATE TABLE IF NOT EXISTS `sys_post` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `post_code` VARCHAR(50) NOT NULL,
  `post_name` VARCHAR(100) NOT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `sort_no` INT NOT NULL DEFAULT 0,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_post_code` (`post_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='岗位表';

CREATE TABLE IF NOT EXISTS `sys_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `role_code` VARCHAR(50) NOT NULL,
  `role_name` VARCHAR(100) NOT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `sort_no` INT NOT NULL DEFAULT 0,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色表';

CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_type` VARCHAR(20) NOT NULL COMMENT 'internal/external',
  `username` VARCHAR(50) NOT NULL,
  `password_hash` VARCHAR(255) NOT NULL,
  `real_name` VARCHAR(50) NOT NULL,
  `mobile` VARCHAR(20) NULL,
  `email` VARCHAR(100) NULL,
  `dept_id` BIGINT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `last_login_time` DATETIME NULL,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_username` (`username`),
  KEY `idx_sys_user_dept` (`dept_id`),
  KEY `idx_sys_user_type` (`user_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

CREATE TABLE IF NOT EXISTS `sys_user_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `role_id` BIGINT NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_role` (`user_id`, `role_id`),
  KEY `idx_sur_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户角色关联表';

CREATE TABLE IF NOT EXISTS `sys_user_post` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `post_id` BIGINT NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_post` (`user_id`, `post_id`),
  KEY `idx_sup_post_id` (`post_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户岗位关联表';

CREATE TABLE IF NOT EXISTS `sys_menu` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `parent_id` BIGINT NOT NULL DEFAULT 0,
  `menu_type` VARCHAR(20) NOT NULL COMMENT 'catalog/menu/button',
  `menu_name` VARCHAR(100) NOT NULL,
  `menu_code` VARCHAR(100) NOT NULL,
  `route_path` VARCHAR(255) NULL,
  `component_path` VARCHAR(255) NULL,
  `permission_code` VARCHAR(100) NULL,
  `icon` VARCHAR(100) NULL,
  `is_visible` TINYINT NOT NULL DEFAULT 1,
  `status` TINYINT NOT NULL DEFAULT 1,
  `sort_no` INT NOT NULL DEFAULT 0,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_menu_code` (`menu_code`),
  KEY `idx_sys_menu_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='菜单权限表';

CREATE TABLE IF NOT EXISTS `sys_dict_type` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `dict_type` VARCHAR(100) NOT NULL,
  `dict_name` VARCHAR(100) NOT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_dict_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='字典类型表';

CREATE TABLE IF NOT EXISTS `sys_dict_data` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `dict_type` VARCHAR(100) NOT NULL,
  `dict_label` VARCHAR(100) NOT NULL,
  `dict_value` VARCHAR(100) NOT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `sort_no` INT NOT NULL DEFAULT 0,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_sys_dict_data_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='字典数据表';

CREATE TABLE IF NOT EXISTS `sys_business_line` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `line_code` VARCHAR(50) NOT NULL,
  `line_name` VARCHAR(100) NOT NULL,
  `dept_id` BIGINT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_business_line_code` (`line_code`),
  KEY `idx_sys_business_line_dept` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='业务条线表';

CREATE TABLE IF NOT EXISTS `ext_customer` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `customer_code` VARCHAR(50) NOT NULL,
  `customer_name` VARCHAR(200) NOT NULL,
  `customer_type` VARCHAR(50) NULL,
  `address` VARCHAR(255) NULL,
  `industry_type` VARCHAR(100) NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ext_customer_code` (`customer_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='外部客户主表';

CREATE TABLE IF NOT EXISTS `ext_customer_contact` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `customer_id` BIGINT NOT NULL,
  `user_id` BIGINT NULL,
  `contact_name` VARCHAR(50) NOT NULL,
  `mobile` VARCHAR(20) NOT NULL,
  `email` VARCHAR(100) NULL,
  `is_default` TINYINT NOT NULL DEFAULT 0,
  `status` TINYINT NOT NULL DEFAULT 1,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_ext_customer_contact_customer` (`customer_id`),
  KEY `idx_ext_customer_contact_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='外部联系人表';

CREATE TABLE IF NOT EXISTS `project_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `project_code` VARCHAR(50) NOT NULL,
  `project_name` VARCHAR(200) NOT NULL,
  `business_line_id` BIGINT NULL,
  `dept_id` BIGINT NULL,
  `customer_id` BIGINT NULL,
  `project_manager_id` BIGINT NULL,
  `leader_user_id` BIGINT NULL,
  `budget_amount` DECIMAL(18,2) NOT NULL DEFAULT 0.00,
  `used_budget_amount` DECIMAL(18,2) NOT NULL DEFAULT 0.00,
  `status` TINYINT NOT NULL DEFAULT 1,
  `start_date` DATE NULL,
  `end_date` DATE NULL,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_project_info_code` (`project_code`),
  KEY `idx_project_info_line` (`business_line_id`),
  KEY `idx_project_info_customer` (`customer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='项目主表';

CREATE TABLE IF NOT EXISTS `project_member` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `project_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `member_role` VARCHAR(50) NOT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_project_member` (`project_id`, `user_id`, `member_role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='项目成员表';

CREATE TABLE IF NOT EXISTS `project_customer_rel` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `project_id` BIGINT NOT NULL,
  `customer_id` BIGINT NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_project_customer_rel` (`project_id`, `customer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='项目客户关联表';

CREATE TABLE IF NOT EXISTS `form_template` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `template_code` VARCHAR(50) NOT NULL,
  `template_name` VARCHAR(100) NOT NULL,
  `template_type` VARCHAR(50) NOT NULL,
  `business_line_id` BIGINT NULL,
  `dept_id` BIGINT NULL,
  `default_workflow_code` VARCHAR(100) NULL,
  `default_cc_rule_id` BIGINT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `sort_no` INT NOT NULL DEFAULT 0,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_form_template_code` (`template_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='表单模板表';

CREATE TABLE IF NOT EXISTS `form_template_field` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `template_id` BIGINT NOT NULL,
  `field_code` VARCHAR(100) NOT NULL,
  `field_name` VARCHAR(100) NOT NULL,
  `field_type` VARCHAR(50) NOT NULL,
  `is_required` TINYINT NOT NULL DEFAULT 0,
  `default_value` VARCHAR(500) NULL,
  `is_visible` TINYINT NOT NULL DEFAULT 1,
  `sort_no` INT NOT NULL DEFAULT 0,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_form_template_field_template` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='模板字段表';

CREATE TABLE IF NOT EXISTS `guide_scene` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `scene_code` VARCHAR(50) NOT NULL,
  `scene_name` VARCHAR(100) NOT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_guide_scene_code` (`scene_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='外部引导场景表';

CREATE TABLE IF NOT EXISTS `guide_question` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `scene_id` BIGINT NOT NULL,
  `question_title` VARCHAR(255) NOT NULL,
  `question_type` VARCHAR(50) NOT NULL,
  `sort_no` INT NOT NULL DEFAULT 0,
  `is_required` TINYINT NOT NULL DEFAULT 1,
  `status` TINYINT NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  KEY `idx_guide_question_scene` (`scene_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='引导问题表';

CREATE TABLE IF NOT EXISTS `guide_option` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `question_id` BIGINT NOT NULL,
  `option_label` VARCHAR(100) NOT NULL,
  `option_value` VARCHAR(100) NOT NULL,
  `sort_no` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_guide_option_question` (`question_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='引导选项表';

CREATE TABLE IF NOT EXISTS `guide_route_rule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `scene_id` BIGINT NOT NULL,
  `rule_name` VARCHAR(100) NOT NULL,
  `match_expression` VARCHAR(2000) NOT NULL,
  `target_template_id` BIGINT NULL,
  `target_business_line_id` BIGINT NULL,
  `target_project_id` BIGINT NULL,
  `target_handler_user_id` BIGINT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_guide_route_rule_scene` (`scene_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='引导分流规则表';

CREATE TABLE IF NOT EXISTS `request_form` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_no` VARCHAR(50) NOT NULL,
  `request_type` VARCHAR(20) NOT NULL COMMENT 'repair/purchase/project',
  `applicant_type` VARCHAR(20) NOT NULL COMMENT 'internal/external',
  `template_id` BIGINT NULL,
  `business_line_id` BIGINT NULL,
  `project_id` BIGINT NULL,
  `customer_id` BIGINT NULL,
  `customer_contact_id` BIGINT NULL,
  `dept_id` BIGINT NULL,
  `applicant_user_id` BIGINT NOT NULL,
  `title` VARCHAR(200) NOT NULL,
  `content` TEXT NULL,
  `request_date` DATE NOT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'draft',
  `current_node_code` VARCHAR(100) NULL,
  `current_node_name` VARCHAR(100) NULL,
  `current_approver_user_id` BIGINT NULL,
  `budget_control_result` VARCHAR(20) NOT NULL DEFAULT 'normal',
  `total_amount` DECIMAL(18,2) NOT NULL DEFAULT 0.00,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_request_form_no` (`request_no`),
  KEY `idx_request_form_type` (`request_type`),
  KEY `idx_request_form_status` (`status`),
  KEY `idx_request_form_project` (`project_id`),
  KEY `idx_request_form_applicant` (`applicant_user_id`),
  KEY `idx_request_form_request_date` (`request_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='申请主表';

CREATE TABLE IF NOT EXISTS `request_purchase` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NOT NULL,
  `purchase_scene` VARCHAR(50) NULL,
  `receive_address` VARCHAR(255) NULL,
  `contact_name` VARCHAR(50) NOT NULL,
  `contact_mobile` VARCHAR(20) NOT NULL,
  `purchase_purpose` VARCHAR(500) NULL,
  `cost_belong_type` VARCHAR(50) NULL,
  `purchase_amount` DECIMAL(18,2) NOT NULL DEFAULT 0.00,
  `labor_handling_fee` DECIMAL(18,2) NOT NULL DEFAULT 0.00,
  `other_extra_fee` DECIMAL(18,2) NOT NULL DEFAULT 0.00,
  `final_total_amount` DECIMAL(18,2) NOT NULL DEFAULT 0.00,
  `is_compare_required` TINYINT NOT NULL DEFAULT 0,
  `compare_vendor_count` INT NOT NULL DEFAULT 0,
  `recommended_vendor_name` VARCHAR(200) NULL,
  `budget_amount` DECIMAL(18,2) NOT NULL DEFAULT 0.00,
  `budget_balance_amount` DECIMAL(18,2) NOT NULL DEFAULT 0.00,
  `is_over_budget` TINYINT NOT NULL DEFAULT 0,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_request_purchase_request` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='采购申请扩展表';

CREATE TABLE IF NOT EXISTS `request_purchase_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NOT NULL,
  `item_name` VARCHAR(200) NOT NULL,
  `item_spec` VARCHAR(200) NULL,
  `item_unit` VARCHAR(50) NULL,
  `item_qty` DECIMAL(18,2) NOT NULL DEFAULT 0.00,
  `item_price` DECIMAL(18,2) NOT NULL DEFAULT 0.00,
  `item_amount` DECIMAL(18,2) NOT NULL DEFAULT 0.00,
  `remark` VARCHAR(500) NULL,
  `sort_no` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_request_purchase_item_request` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='采购明细表';

CREATE TABLE IF NOT EXISTS `request_compare_quote` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NOT NULL,
  `vendor_name` VARCHAR(200) NOT NULL,
  `quote_amount` DECIMAL(18,2) NOT NULL DEFAULT 0.00,
  `quote_date` DATE NULL,
  `is_recommended` TINYINT NOT NULL DEFAULT 0,
  `quote_file_id` BIGINT NULL,
  `remark` VARCHAR(500) NULL,
  PRIMARY KEY (`id`),
  KEY `idx_request_compare_quote_request` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='比价记录表';

CREATE TABLE IF NOT EXISTS `request_repair` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NOT NULL,
  `site_address` VARCHAR(255) NOT NULL,
  `issue_desc` TEXT NOT NULL,
  `urgent_level` VARCHAR(20) NULL,
  `expect_finish_time` DATETIME NULL,
  `onsite_desc` VARCHAR(1000) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_request_repair_request` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='维修申请扩展表';

CREATE TABLE IF NOT EXISTS `request_project` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NOT NULL,
  `project_category` VARCHAR(100) NULL,
  `project_goal` VARCHAR(500) NOT NULL,
  `project_desc` TEXT NULL,
  `expect_start_date` DATE NULL,
  `expect_end_date` DATE NULL,
  `estimated_amount` DECIMAL(18,2) NOT NULL DEFAULT 0.00,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_request_project_request` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='项目申请扩展表';

CREATE TABLE IF NOT EXISTS `workflow_instance` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NOT NULL,
  `workflow_engine` VARCHAR(50) NOT NULL DEFAULT 'flowable',
  `process_definition_key` VARCHAR(100) NOT NULL,
  `process_instance_id` VARCHAR(100) NOT NULL,
  `process_status` VARCHAR(20) NOT NULL,
  `started_by` BIGINT NOT NULL,
  `started_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `ended_at` DATETIME NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_workflow_instance_process` (`process_instance_id`),
  KEY `idx_workflow_instance_request` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='流程实例映射表';

CREATE TABLE IF NOT EXISTS `workflow_task_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NOT NULL,
  `process_instance_id` VARCHAR(100) NOT NULL,
  `task_id` VARCHAR(100) NOT NULL,
  `node_code` VARCHAR(100) NOT NULL,
  `node_name` VARCHAR(100) NOT NULL,
  `assignee_user_id` BIGINT NULL,
  `task_status` VARCHAR(20) NOT NULL,
  `received_at` DATETIME NULL,
  `completed_at` DATETIME NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_workflow_task_record_task` (`task_id`),
  KEY `idx_workflow_task_record_request` (`request_id`),
  KEY `idx_workflow_task_record_process` (`process_instance_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='流程任务记录表';

CREATE TABLE IF NOT EXISTS `approval_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NOT NULL,
  `task_record_id` BIGINT NULL,
  `approval_type` VARCHAR(20) NOT NULL,
  `approver_user_id` BIGINT NOT NULL,
  `approval_comment` VARCHAR(2000) NULL,
  `signature_file_id` BIGINT NULL,
  `approved_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_approval_record_request` (`request_id`),
  KEY `idx_approval_record_approver` (`approver_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='审批记录表';

CREATE TABLE IF NOT EXISTS `approval_cc_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NOT NULL,
  `cc_user_id` BIGINT NOT NULL,
  `cc_from_user_id` BIGINT NOT NULL,
  `cc_reason` VARCHAR(500) NULL,
  `read_status` TINYINT NOT NULL DEFAULT 0,
  `read_time` DATETIME NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_approval_cc_record_request` (`request_id`),
  KEY `idx_approval_cc_record_user` (`cc_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='抄送记录表';

CREATE TABLE IF NOT EXISTS `approval_addsign_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NOT NULL,
  `origin_task_record_id` BIGINT NOT NULL,
  `addsign_user_id` BIGINT NOT NULL,
  `addsign_type` VARCHAR(20) NOT NULL,
  `status` VARCHAR(20) NOT NULL,
  `completed_at` DATETIME NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_approval_addsign_request` (`request_id`),
  KEY `idx_approval_addsign_user` (`addsign_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='加签记录表';

CREATE TABLE IF NOT EXISTS `approval_actor_rule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `rule_name` VARCHAR(100) NOT NULL,
  `request_type` VARCHAR(20) NOT NULL,
  `business_line_id` BIGINT NULL,
  `dept_id` BIGINT NULL,
  `project_id` BIGINT NULL,
  `handler_user_id` BIGINT NULL,
  `project_manager_id` BIGINT NULL,
  `leader_user_id` BIGINT NULL,
  `default_cc_user_ids` VARCHAR(1000) NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `remark` VARCHAR(500) NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_approval_actor_rule_query` (`request_type`, `business_line_id`, `dept_id`, `project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='审批人规则表';

CREATE TABLE IF NOT EXISTS `attachment_file` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NULL,
  `biz_type` VARCHAR(50) NOT NULL,
  `biz_id` BIGINT NULL,
  `file_type` VARCHAR(50) NOT NULL,
  `file_name` VARCHAR(255) NOT NULL,
  `file_ext` VARCHAR(20) NULL,
  `file_size` BIGINT NOT NULL DEFAULT 0,
  `storage_type` VARCHAR(20) NOT NULL DEFAULT 'minio',
  `storage_path` VARCHAR(500) NOT NULL,
  `uploaded_by` BIGINT NOT NULL,
  `uploaded_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_attachment_file_request` (`request_id`),
  KEY `idx_attachment_file_biz` (`biz_type`, `biz_id`),
  KEY `idx_attachment_file_type` (`file_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='附件表';

CREATE TABLE IF NOT EXISTS `signature_file` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NOT NULL,
  `approval_record_id` BIGINT NULL,
  `sign_user_id` BIGINT NOT NULL,
  `file_name` VARCHAR(255) NOT NULL,
  `storage_path` VARCHAR(500) NOT NULL,
  `signed_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_signature_file_request` (`request_id`),
  KEY `idx_signature_file_approval` (`approval_record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='签名文件表';

CREATE TABLE IF NOT EXISTS `execution_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NOT NULL,
  `executor_user_id` BIGINT NOT NULL,
  `execute_plan` VARCHAR(2000) NULL,
  `execute_result` VARCHAR(2000) NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'pending',
  `started_at` DATETIME NULL,
  `finished_at` DATETIME NULL,
  `created_by` BIGINT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_by` BIGINT NULL,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_execution_record_request` (`request_id`),
  KEY `idx_execution_record_executor` (`executor_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='执行记录表';

CREATE TABLE IF NOT EXISTS `archive_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NOT NULL,
  `archive_no` VARCHAR(50) NOT NULL,
  `archive_user_id` BIGINT NOT NULL,
  `archive_status` VARCHAR(20) NOT NULL,
  `archive_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `archive_remark` VARCHAR(1000) NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_archive_record_no` (`archive_no`),
  KEY `idx_archive_record_request` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='归档记录表';

CREATE TABLE IF NOT EXISTS `notice_message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `request_id` BIGINT NULL,
  `message_type` VARCHAR(30) NOT NULL,
  `receiver_user_id` BIGINT NOT NULL,
  `message_title` VARCHAR(200) NOT NULL,
  `message_content` VARCHAR(2000) NOT NULL,
  `read_status` TINYINT NOT NULL DEFAULT 0,
  `read_time` DATETIME NULL,
  `sent_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_notice_message_receiver` (`receiver_user_id`),
  KEY `idx_notice_message_request` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='消息通知表';

CREATE TABLE IF NOT EXISTS `operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `request_id` BIGINT NULL,
  `operation_type` VARCHAR(50) NOT NULL,
  `operation_desc` VARCHAR(1000) NULL,
  `ip` VARCHAR(64) NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_operation_log_user` (`user_id`),
  KEY `idx_operation_log_request` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='操作日志表';

CREATE TABLE IF NOT EXISTS `login_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NULL,
  `username` VARCHAR(50) NOT NULL,
  `login_type` VARCHAR(20) NOT NULL,
  `login_ip` VARCHAR(64) NULL,
  `login_status` VARCHAR(20) NOT NULL,
  `login_message` VARCHAR(500) NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_login_log_user` (`user_id`),
  KEY `idx_login_log_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='登录日志表';

SET FOREIGN_KEY_CHECKS = 1;
