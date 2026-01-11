# Requirements Document

## Introduction

本文档定义了使用 Qwik 框架构建"好服务平台"管理员展示界面的需求。该管理员界面将作为独立的前端应用，连接现有的 Spring Boot 后端 API，为管理员提供用户管理、服务需求管理、服务响应管理和数据统计展示功能。Qwik 框架的可恢复性（Resumability）特性将确保界面具有优秀的首屏加载性能。

## Glossary

- **Admin_Dashboard**: 管理员展示界面，用于管理和监控平台数据的 Web 应用
- **Qwik**: 一个基于可恢复性的现代前端框架，提供即时加载体验
- **User**: 平台用户实体，包含普通用户和管理员两种类型
- **ServiceRequest**: 服务需求实体，用户发布的服务请求
- **ServiceResponse**: 服务响应实体，用户对服务需求的响应
- **Region**: 地区实体，包含省、市、区三级地域信息
- **ServiceType**: 服务类型实体，定义服务的分类
- **SuccessfulService**: 成功服务记录，记录已完成匹配的服务

## Requirements

### Requirement 1

**User Story:** As an administrator, I want to view and manage all platform users, so that I can maintain user accounts and ensure platform security.

#### Acceptance Criteria

1. WHEN the administrator navigates to the user management page THEN the Admin_Dashboard SHALL display a paginated list of all users with username, real name, phone, user type, and creation time
2. WHEN the administrator clicks on a user record THEN the Admin_Dashboard SHALL display a detail panel showing complete user information
3. WHEN the administrator edits user information THEN the Admin_Dashboard SHALL validate input fields and persist changes to the backend API
4. WHEN the user list exceeds 20 records THEN the Admin_Dashboard SHALL provide pagination controls with page size options

### Requirement 2

**User Story:** As an administrator, I want to view and manage all service requests, so that I can monitor platform activity and handle issues.

#### Acceptance Criteria

1. WHEN the administrator navigates to the service requests page THEN the Admin_Dashboard SHALL display a list of all service requests with title, service type, region, status, and creation time
2. WHEN the administrator applies filters by status, region, or service type THEN the Admin_Dashboard SHALL update the displayed list to show only matching requests
3. WHEN the administrator views a service request detail THEN the Admin_Dashboard SHALL display the request information including associated user details and any responses received
4. WHEN the administrator changes a request status THEN the Admin_Dashboard SHALL update the status via the backend API and reflect the change immediately

### Requirement 3

**User Story:** As an administrator, I want to view all service responses, so that I can monitor service provider activity and quality.

#### Acceptance Criteria

1. WHEN the administrator navigates to the service responses page THEN the Admin_Dashboard SHALL display a list of all responses with associated request title, responder name, status, and creation time
2. WHEN the administrator views a response detail THEN the Admin_Dashboard SHALL display the response content, attached media files, and linked request information
3. WHEN the administrator filters responses by status THEN the Admin_Dashboard SHALL display only responses matching the selected status

### Requirement 4

**User Story:** As an administrator, I want to view platform statistics, so that I can understand platform performance and make data-driven decisions.

#### Acceptance Criteria

1. WHEN the administrator navigates to the statistics page THEN the Admin_Dashboard SHALL display summary cards showing total users, total requests, total responses, and successful service count
2. WHEN the administrator selects a date range THEN the Admin_Dashboard SHALL update all statistics to reflect data within the selected period
3. WHEN the administrator views regional statistics THEN the Admin_Dashboard SHALL display a breakdown of service activity by province and city
4. WHEN the administrator views service type statistics THEN the Admin_Dashboard SHALL display a pie chart or bar chart showing distribution by service type

### Requirement 5

**User Story:** As an administrator, I want a responsive navigation layout, so that I can efficiently access different management functions.

#### Acceptance Criteria

1. WHEN the Admin_Dashboard loads THEN the system SHALL display a sidebar navigation with links to Users, Service Requests, Service Responses, and Statistics pages
2. WHEN the administrator clicks a navigation item THEN the Admin_Dashboard SHALL route to the corresponding page without full page reload
3. WHEN the viewport width is less than 768 pixels THEN the Admin_Dashboard SHALL collapse the sidebar into a hamburger menu
4. WHEN the administrator is authenticated THEN the Admin_Dashboard SHALL display the current user name and a logout option in the header

### Requirement 6

**User Story:** As an administrator, I want secure authentication, so that only authorized users can access the admin dashboard.

#### Acceptance Criteria

1. WHEN an unauthenticated user accesses any admin page THEN the Admin_Dashboard SHALL redirect to the login page
2. WHEN the administrator submits valid credentials THEN the Admin_Dashboard SHALL authenticate via the backend API and store the session token
3. WHEN the administrator clicks logout THEN the Admin_Dashboard SHALL clear the session and redirect to the login page
4. IF the session token expires or becomes invalid THEN the Admin_Dashboard SHALL redirect to the login page and display an appropriate message

### Requirement 7

**User Story:** As an administrator, I want the dashboard to load quickly, so that I can work efficiently without waiting.

#### Acceptance Criteria

1. WHEN the Admin_Dashboard initial page loads THEN the system SHALL render interactive content within 1 second on a standard broadband connection
2. WHEN navigating between pages THEN the Admin_Dashboard SHALL complete the transition within 300 milliseconds
3. WHEN fetching data from the backend API THEN the Admin_Dashboard SHALL display loading indicators until data is available
