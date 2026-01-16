package org.example.ainust.controller;

import org.example.ainust.entity.Organization;
import org.example.ainust.service.OrganizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = OrganizationController.class, excludeAutoConfiguration = SecurityAutoConfiguration.class)
@AutoConfigureMockMvc(addFilters = false)  // 禁用Spring Security过滤器
public class OrganizationControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private OrganizationService organizationService;
    
    private Organization organization1;
    private Organization organization2;
    
    @BeforeEach
    void setUp() {
        // 准备测试数据
        organization1 = new Organization();
        organization1.setId("org1");
        organization1.setName("测试组织1");
        organization1.setDescription("这是测试组织1的描述");
        organization1.setCreatedAt(LocalDateTime.now());
        organization1.setUpdatedAt(LocalDateTime.now());
        
        organization2 = new Organization();
        organization2.setId("org2");
        organization2.setName("测试组织2");
        organization2.setDescription("这是测试组织2的描述");
        organization2.setCreatedAt(LocalDateTime.now());
        organization2.setUpdatedAt(LocalDateTime.now());
    }
    
    @Test
    void testGetOrganizations() throws Exception {
        // 1. 准备：Mock Service 的返回值
        List<Organization> mockList = Arrays.asList(organization1, organization2);
        when(organizationService.getOrganizations()).thenReturn(mockList);
        
        // 2. 执行：发送 GET 请求
        mockMvc.perform(get("/organizations")
                .contentType(MediaType.APPLICATION_JSON))
        
        // 打印请求和响应信息（可以看到返回的数据）
        .andDo(print())
        
        // 3. 验证：检查响应
        .andExpect(status().isOk())  // 状态码是200
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))  // 返回JSON
        .andExpect(jsonPath("$").isArray())  // 返回的是数组
        .andExpect(jsonPath("$.length()").value(2))  // 数组长度为2
        .andExpect(jsonPath("$[0].id").value("org1"))  // 第一个元素的id是org1
        .andExpect(jsonPath("$[0].name").value("测试组织1"))  // 第一个元素的name
        .andExpect(jsonPath("$[1].id").value("org2"))  // 第二个元素的id是org2
        .andExpect(jsonPath("$[1].name").value("测试组织2"));  // 第二个元素的name
    }
    
    @Test
    void testGetOrganizationById() throws Exception {
        // 1. Mock：当调用 getOrganizationById("org1") 时，返回 organization1
        when(organizationService.getOrganizationById("org1")).thenReturn(organization1);
        
        // 2. 执行：发送 GET /organizations/org1
        mockMvc.perform(get("/organizations/org1")
                .contentType(MediaType.APPLICATION_JSON))
        
        // 打印请求和响应信息（可以看到返回的数据）
        .andDo(print())
        
        // 3. 验证
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id").value("org1"))
        .andExpect(jsonPath("$.name").value("测试组织1"))
        .andExpect(jsonPath("$.description").value("这是测试组织1的描述"));
    }
    
    @Test
    void testGetOrganizationsEmpty() throws Exception {
        // 模拟 Service 返回空列表
        when(organizationService.getOrganizations()).thenReturn(Arrays.asList());
        
        // 执行请求并验证结果
        mockMvc.perform(get("/organizations")
                .contentType(MediaType.APPLICATION_JSON))
        .andDo(print())  // 打印响应数据
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(0));
    }
    
    @Test
    void testGetOrganizationByIdNotFound() throws Exception {
        // 模拟 Service 返回 null（组织不存在）
        when(organizationService.getOrganizationById("nonexistent")).thenReturn(null);
        
        // 执行请求并验证结果
        mockMvc.perform(get("/organizations/nonexistent")
                .contentType(MediaType.APPLICATION_JSON))
        .andDo(print())  // 打印响应数据
        .andExpect(status().isOk());
        // 注意：如果返回null，Spring会返回空响应体，状态码仍然是200
        // 如果需要返回404，需要在Controller中添加异常处理
    }
}