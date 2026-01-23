# 数据库表结构文档

**数据库名称**: `aiust`

**表总数**: 23

---

## 目录

1. [action_items](#action_items)
2. [audit_logs](#audit_logs)
3. [baselines](#baselines)
4. [data_source_configs](#data_source_configs)
5. [faq_feedbacks](#faq_feedbacks)
6. [faqs](#faqs)
7. [meeting_action_items](#meeting_action_items)
8. [meeting_weekly_reports](#meeting_weekly_reports)
9. [meetings](#meetings)
10. [organizations](#organizations)
11. [paper_comments](#paper_comments)
12. [paper_directions](#paper_directions)
13. [paper_drafts](#paper_drafts)
14. [paper_ratings](#paper_ratings)
15. [papers](#papers)
16. [project_directions](#project_directions)
17. [project_members](#project_members)
18. [project_weekly_reports](#project_weekly_reports)
19. [projects](#projects)
20. [radar_paper_directions](#radar_paper_directions)
21. [radar_papers](#radar_papers)
22. [research_directions](#research_directions)
23. [users](#users)

---

## action_items
76
**表注释**: ????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ???ID |
| `project_id` | varchar(50) | NO | MUL | NULL |  | ??ID |
| `project_name` | varchar(200) | YES |  | NULL |  | ??????????????? |
| `title` | varchar(500) | NO |  | NULL |  | ?? |
| `description` | text | YES |  | NULL |  | ?? |
| `assigned_to` | varchar(50) | NO | MUL | NULL |  | ?????ID |
| `assigned_to_name` | varchar(100) | YES |  | NULL |  | ????????????????? |
| `status` | enum('ToDo','Doing','Done') | YES | MUL | ToDo |  | ?? |
| `due_date` | date | YES | MUL | NULL |  | ???? |
| `completed_at` | timestamp | YES |  | NULL |  | ???? |
| `created_by` | varchar(50) | NO | MUL | NULL |  | ???ID |
| `created_by_name` | varchar(100) | YES |  | NULL |  | ???????????????? |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |
| `updated_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED on update CURRENT_TIMESTAMP | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `idx_project` | project_id | 是 |
| `idx_assigned_to` | assigned_to | 是 |
| `idx_status` | status | 是 |
| `idx_due_date` | due_date | 是 |
| `idx_created_by` | created_by | 是 |

---

## audit_logs

**表注释**: ?????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `user_id` | varchar(50) | NO | MUL | NULL |  | ????ID |
| `user_name` | varchar(100) | YES |  | NULL |  | ????????????????? |
| `action` | enum('create','edit','delete','permission_change') | NO | MUL | NULL |  | ???? |
| `resource` | varchar(50) | NO | MUL | NULL |  | ?????Paper/Project/User/Organization/FAQ?? |
| `resource_id` | varchar(50) | NO |  | NULL |  | ??ID |
| `details` | json | YES |  | NULL |  | ?????JSON??? |
| `timestamp` | timestamp | YES | MUL | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `idx_user` | user_id | 是 |
| `idx_action` | action | 是 |
| `idx_resource` | resource, resource_id | 是 |
| `idx_timestamp` | timestamp | 是 |

---

## baselines

**表注释**: Baseline?

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | Baseline ID |
| `name` | varchar(200) | NO | MUL | NULL |  | Baseline?? |
| `description` | text | YES |  | NULL |  | ?? |
| `paper_id` | varchar(50) | YES | MUL | NULL |  | ?????ID |
| `paper_title` | varchar(500) | YES |  | NULL |  | ?????????????????? |
| `repository` | varchar(500) | YES |  | NULL |  | ?????? |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |
| `updated_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED on update CURRENT_TIMESTAMP | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `idx_name` | name | 是 |
| `idx_paper` | paper_id | 是 |

---

## data_source_configs

**表注释**: ??????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `source` | enum('arXiv','OpenReview') | NO | UNI | NULL |  | ????? |
| `enabled` | tinyint(1) | YES |  | 1 |  | ???? |
| `categories` | json | YES |  | NULL |  | arXiv?????JSON??? |
| `venues` | json | YES |  | NULL |  | OpenReview venue???JSON??? |
| `last_fetch_time` | timestamp | YES |  | NULL |  | ?????? |
| `fetch_interval` | int | YES |  | 6 |  | ???????? |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |
| `updated_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED on update CURRENT_TIMESTAMP | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `source` | source | 否 |

---

## faq_feedbacks

**表注释**: FAQ???

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `faq_id` | varchar(50) | NO | MUL | NULL |  | FAQ ID |
| `user_id` | varchar(50) | NO | MUL | NULL |  | ??ID |
| `feedback_type` | enum('helpful','adopted') | NO |  | NULL |  | ?????????? |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `uk_faq_user_type` | faq_id, user_id, feedback_type | 否 |
| `idx_faq` | faq_id | 是 |
| `idx_user` | user_id | 是 |

---

## faqs

**表注释**: FAQ/?????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | FAQ ID |
| `type` | enum('FAQ','Pitfall') | NO | MUL | NULL |  | ???FAQ??? |
| `title` | varchar(500) | NO | MUL | NULL |  | ?? |
| `question` | text | YES |  | NULL |  | FAQ??? |
| `answer` | text | NO |  | NULL |  | FAQ??????????? |
| `problem` | text | YES |  | NULL |  | ??????? |
| `solution` | text | YES |  | NULL |  | ??????? |
| `tags` | json | NO |  | NULL |  | ?????JSON??? |
| `category` | varchar(100) | YES | MUL | NULL |  | ?? |
| `keywords` | json | NO |  | NULL |  | ??????JSON?????????? |
| `related_paper_id` | varchar(50) | YES | MUL | NULL |  | ?????ID |
| `related_paper_title` | varchar(500) | YES |  | NULL |  | ?????????????????? |
| `related_baseline_id` | varchar(50) | YES | MUL | NULL |  | ???Baseline ID |
| `related_baseline_name` | varchar(200) | YES |  | NULL |  | ???Baseline????????????? |
| `view_count` | int | YES |  | 0 |  | ???? |
| `helpful_count` | int | YES |  | 0 |  | ????? |
| `adopted_count` | int | YES |  | 0 |  | ????? |
| `created_by` | varchar(50) | NO | MUL | NULL |  | ???ID |
| `created_by_name` | varchar(100) | YES |  | NULL |  | ???????????????? |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |
| `updated_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED on update CURRENT_TIMESTAMP | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `idx_type` | type | 是 |
| `idx_title` | title | 是 |
| `idx_category` | category | 是 |
| `idx_created_by` | created_by | 是 |
| `idx_related_paper` | related_paper_id | 是 |
| `idx_related_baseline` | related_baseline_id | 是 |
| `idx_fulltext` | title, question, answer, problem, solution | 是 |

---

## meeting_action_items

**表注释**: ????????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `meeting_id` | varchar(50) | NO | MUL | NULL |  | ??ID |
| `action_item_id` | varchar(50) | NO | MUL | NULL |  | ???ID |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `uk_meeting_action` | meeting_id, action_item_id | 否 |
| `idx_meeting` | meeting_id | 是 |
| `idx_action` | action_item_id | 是 |

---

## meeting_weekly_reports

**表注释**: ???????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `meeting_id` | varchar(50) | NO | MUL | NULL |  | ??ID |
| `weekly_report_id` | varchar(50) | NO | MUL | NULL |  | ????ID |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `uk_meeting_report` | meeting_id, weekly_report_id | 否 |
| `idx_meeting` | meeting_id | 是 |
| `idx_report` | weekly_report_id | 是 |

---

## meetings

**表注释**: ???

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `date` | date | NO | MUL | NULL |  | ???? |
| `week` | varchar(20) | NO | MUL | NULL |  | ???YYYY-WW??? |
| `summary` | text | YES |  | NULL |  | ???? |
| `created_by` | varchar(50) | NO | MUL | NULL |  | ???ID |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |
| `updated_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED on update CURRENT_TIMESTAMP | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `idx_date` | date | 是 |
| `idx_week` | week | 是 |
| `idx_created_by` | created_by | 是 |

---

## organizations

**表注释**: ???

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `name` | varchar(200) | NO | MUL | NULL |  | ???? |
| `description` | text | YES |  | NULL |  | ???? |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |
| `updated_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED on update CURRENT_TIMESTAMP | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `idx_name` | name | 是 |

---

## paper_comments

**表注释**: ?????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `paper_id` | varchar(50) | NO | MUL | NULL |  | ??ID |
| `user_id` | varchar(50) | NO | MUL | NULL |  | ????ID |
| `user_name` | varchar(100) | YES |  | NULL |  | ??????????????? |
| `user_avatar` | varchar(500) | YES |  | NULL |  | ??????????????? |
| `content` | text | NO |  | NULL |  | ???? |
| `type` | enum('comment','question') | YES |  | comment |  | ???????? |
| `parent_id` | varchar(50) | YES | MUL | NULL |  | ???ID???? |
| `mentions` | json | YES |  | NULL |  | @???ID???JSON??? |
| `created_at` | timestamp | YES | MUL | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |
| `updated_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED on update CURRENT_TIMESTAMP | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `idx_paper` | paper_id | 是 |
| `idx_user` | user_id | 是 |
| `idx_parent` | parent_id | 是 |
| `idx_created_at` | created_at | 是 |

---

## paper_directions

**表注释**: ?????????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `paper_id` | varchar(50) | NO | MUL | NULL |  | ??ID |
| `direction_id` | varchar(50) | NO | MUL | NULL |  | ????ID |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `uk_paper_direction` | paper_id, direction_id | 否 |
| `idx_paper` | paper_id | 是 |
| `idx_direction` | direction_id | 是 |

---

## paper_drafts

**表注释**: ?????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `paper_id` | varchar(50) | YES | MUL | NULL |  | ??????? |
| `user_id` | varchar(50) | NO | MUL | NULL |  | ???ID |
| `title` | varchar(500) | YES |  | NULL |  | ?? |
| `authors` | json | YES |  | NULL |  | ?????JSON??? |
| `abstract` | text | YES |  | NULL |  | ?? |
| `notes` | text | YES |  | NULL |  | ???? |
| `tags` | json | YES |  | NULL |  | ?????JSON??? |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |
| `updated_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED on update CURRENT_TIMESTAMP | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `idx_paper` | paper_id | 是 |
| `idx_user` | user_id | 是 |

---

## paper_ratings

**表注释**: ?????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `paper_id` | varchar(50) | NO | MUL | NULL |  | ??ID |
| `user_id` | varchar(50) | NO | MUL | NULL |  | ????ID |
| `value_score` | int | NO |  | NULL |  | ???? 1-5 |
| `relevance_score` | int | NO |  | NULL |  | ????? 1-5 |
| `reproducibility_score` | int | NO |  | NULL |  | ?????? 1-5 |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |
| `updated_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED on update CURRENT_TIMESTAMP | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `uk_paper_user` | paper_id, user_id | 否 |
| `idx_paper` | paper_id | 是 |
| `idx_user` | user_id | 是 |

---

## papers

**表注释**: ?????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `title` | varchar(500) | NO | MUL | NULL |  | ???? |
| `authors` | json | NO |  | NULL |  | ?????JSON??? |
| `abstract` | text | YES |  | NULL |  | ?? |
| `arxiv_id` | varchar(50) | YES |  | NULL |  | arXiv ID |
| `doi` | varchar(200) | YES |  | NULL |  | DOI |
| `venue` | varchar(200) | YES |  | NULL |  | ??/???? |
| `published_date` | date | YES | MUL | NULL |  | ???? |
| `source` | enum('arXiv','OpenReview') | YES |  | NULL |  | ??? |
| `categories` | json | YES |  | NULL |  | ?????JSON??? |
| `status` | enum('To Read','Skimmed','Deep Read','Cited','Archived') | YES | MUL | To Read |  | ???? |
| `is_favorite` | tinyint(1) | YES |  | 0 |  | ???? |
| `project_id` | varchar(50) | YES | MUL | NULL |  | ?????ID |
| `project_name` | varchar(200) | YES |  | NULL |  | ?????????????????? |
| `completeness` | int | YES |  | 0 |  | ????? 0-100 |
| `view_count` | int | YES |  | 0 |  | ???? |
| `comment_count` | int | YES |  | 0 |  | ???? |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |
| `updated_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED on update CURRENT_TIMESTAMP | ???? |
| `created_by` | varchar(50) | NO | MUL | NULL |  | ???ID |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `idx_title` | title | 是 |
| `idx_status` | status | 是 |
| `idx_project` | project_id | 是 |
| `idx_created_by` | created_by | 是 |
| `idx_published_date` | published_date | 是 |
| `idx_fulltext` | title, abstract | 是 |

---

## project_directions

**表注释**: ?????????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `project_id` | varchar(50) | NO | MUL | NULL |  | ??ID |
| `direction_id` | varchar(50) | NO | MUL | NULL |  | ????ID |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `uk_project_direction` | project_id, direction_id | 否 |
| `idx_project` | project_id | 是 |
| `idx_direction` | direction_id | 是 |

---

## project_members

**表注释**: ???????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `project_id` | varchar(50) | NO | MUL | NULL |  | ??ID |
| `user_id` | varchar(50) | NO | MUL | NULL |  | ????ID |
| `role` | varchar(50) | YES |  | NULL |  | ??????? |
| `joined_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `uk_project_user` | project_id, user_id | 否 |
| `idx_project` | project_id | 是 |
| `idx_user` | user_id | 是 |

---

## project_weekly_reports

**表注释**: ?????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `project_id` | varchar(50) | NO | MUL | NULL |  | ??ID |
| `project_name` | varchar(200) | YES |  | NULL |  | ??????????????? |
| `week` | varchar(20) | NO | MUL | NULL |  | ???YYYY-WW??? |
| `progress` | text | NO |  | NULL |  | ???? |
| `results` | text | NO |  | NULL |  | ???? |
| `risks` | text | YES |  | NULL |  | ?? |
| `next_week_plan` | text | NO |  | NULL |  | ???? |
| `created_by` | varchar(50) | NO | MUL | NULL |  | ???ID |
| `created_by_name` | varchar(100) | YES |  | NULL |  | ???????????????? |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |
| `updated_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED on update CURRENT_TIMESTAMP | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `uk_project_week` | project_id, week | 否 |
| `idx_project` | project_id | 是 |
| `idx_week` | week | 是 |
| `idx_created_by` | created_by | 是 |

---

## projects

**表注释**: ???

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `name` | varchar(200) | NO | MUL | NULL |  | ???? |
| `description` | text | YES |  | NULL |  | ???? |
| `status` | enum('active','archived') | YES | MUL | active |  | ???? |
| `created_by` | varchar(50) | NO | MUL | NULL |  | ???ID |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |
| `updated_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED on update CURRENT_TIMESTAMP | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `idx_name` | name | 是 |
| `idx_status` | status | 是 |
| `idx_created_by` | created_by | 是 |

---

## radar_paper_directions

**表注释**: ???????????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `paper_id` | varchar(50) | NO | MUL | NULL |  | ??ID |
| `direction_id` | varchar(50) | NO | MUL | NULL |  | ????ID |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `uk_paper_direction` | paper_id, direction_id | 否 |
| `idx_paper` | paper_id | 是 |
| `idx_direction` | direction_id | 是 |

---

## radar_papers

**表注释**: ?????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `title` | varchar(500) | NO | MUL | NULL |  | ???? |
| `authors` | json | NO |  | NULL |  | ?????JSON??? |
| `abstract` | text | YES |  | NULL |  | ?? |
| `arxiv_id` | varchar(50) | YES | MUL | NULL |  | arXiv ID |
| `doi` | varchar(200) | YES |  | NULL |  | DOI |
| `venue` | varchar(200) | YES |  | NULL |  | ??/???? |
| `published_date` | date | YES | MUL | NULL |  | ???? |
| `source` | enum('arXiv','OpenReview') | NO | MUL | NULL |  | ??? |
| `categories` | json | YES |  | NULL |  | ?????JSON??? |
| `directions` | json | YES |  | NULL |  | ???????ID???JSON??? |
| `is_favorite` | tinyint(1) | YES |  | 0 |  | ???? |
| `is_ignored` | tinyint(1) | YES |  | 0 |  | ???? |
| `similarity_score` | decimal(5,2) | YES |  | NULL |  | ??????? |
| `duplicate_of` | varchar(50) | YES | MUL | NULL |  | ???????????ID |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |
| `updated_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED on update CURRENT_TIMESTAMP | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `idx_title` | title | 是 |
| `idx_arxiv_id` | arxiv_id | 是 |
| `idx_source` | source | 是 |
| `idx_published_date` | published_date | 是 |
| `idx_duplicate` | duplicate_of | 是 |
| `idx_fulltext` | title, abstract | 是 |

---

## research_directions

**表注释**: ?????

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `name` | varchar(100) | NO | UNI | NULL |  | ???? |
| `keywords` | json | NO |  | NULL |  | ??????JSON??? |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |
| `updated_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED on update CURRENT_TIMESTAMP | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `name` | name | 否 |
| `idx_name` | name | 是 |

---

## users

**表注释**: ???

### 字段列表

| 字段名 | 类型 | 是否为空 | 键 | 默认值 | 额外 | 注释 |
|--------|------|----------|----|--------|------|------|
| `id` | varchar(50) | NO | PRI | NULL |  | ??ID |
| `name` | varchar(100) | NO |  | NULL |  | ???? |
| `email` | varchar(200) | NO | UNI | NULL |  | ?? |
| `password_hash` | varchar(255) | YES |  | NULL |  | ?????????? |
| `role` | enum('PI','Senior','Junior','Visitor') | NO | MUL | Visitor |  | ???PI/?????/?????/?? |
| `organization_id` | varchar(50) | YES | MUL | NULL |  | ????ID |
| `organization_name` | varchar(200) | YES |  | NULL |  | ????????????????? |
| `avatar` | varchar(500) | YES |  | NULL |  | ??URL |
| `created_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED | ???? |
| `updated_at` | timestamp | YES |  | CURRENT_TIMESTAMP | DEFAULT_GENERATED on update CURRENT_TIMESTAMP | ???? |

### 索引信息

| 索引名 | 字段 | 唯一性 |
|--------|------|--------|
| `PRIMARY` | id | 否 |
| `email` | email | 否 |
| `idx_email` | email | 是 |
| `idx_organization` | organization_id | 是 |
| `idx_role` | role | 是 |

---
