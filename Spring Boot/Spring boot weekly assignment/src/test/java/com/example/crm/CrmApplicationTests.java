package com.example.crm;

import com.example.crm.model.Customer;
import com.example.crm.model.CustomerStatus;
import com.example.crm.model.InteractionType;
import com.example.crm.model.User;
import com.example.crm.repository.AuditLogRepository;
import com.example.crm.repository.CustomerRepository;
import com.example.crm.repository.InteractionRepository;
import com.example.crm.repository.UserRepository;
import com.example.crm.security.LoginAttemptService;
import com.example.crm.service.CrmService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CrmApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private InteractionRepository interactionRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private CrmService crmService;

    @Test
    void seededDataExists() {
        assertThat(userRepository.existsByUsername("admin")).isTrue();
        assertThat(userRepository.existsByUsername("agent")).isTrue();
        assertThat(customerRepository.count()).isGreaterThanOrEqualTo(4);
    }

    @Test
    void unauthenticatedUserIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/admin/customers"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "agent", roles = "AGENT")
    void agentCanAccessCustomersButForbiddenFromAdmin() throws Exception {
        mockMvc.perform(get("/customers"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/customers"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "agent", roles = "AGENT")
    void agentCanCreateCustomerViaMvc() throws Exception {
        mockMvc.perform(post("/customers")
                        .with(csrf())
                        .param("name", "Diana Prince")
                        .param("email", "diana@themyscira.org")
                        .param("phone", "+1-555-0155")
                        .param("company", "Themyscira Holdings")
                        .param("status", "LEAD"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customers"));

        assertThat(customerRepository.existsByEmail("diana@themyscira.org")).isTrue();
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanAccessAdminCustomersAndDeleteCustomer() throws Exception {
        mockMvc.perform(get("/admin/customers"))
                .andExpect(status().isOk());

        User agent = userRepository.findByUsername("agent").orElseThrow();
        Customer temp = crmService.createCustomer(
                new Customer("Temp Client", "temp@client.io", "555-0190", "Temp Co", CustomerStatus.LEAD, agent),
                agent
        );
        crmService.logInteraction(temp.getId(), agent, InteractionType.CALL, "Initial intro call");

        mockMvc.perform(post("/admin/customers/" + temp.getId() + "/delete")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/customers"));

        assertThat(customerRepository.findById(temp.getId())).isEmpty();
    }

    @Test
    void securityHeadersAreApplied() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Content-Security-Policy"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Permissions-Policy", "camera=(), microphone=(), geolocation=()"));
    }

    @Test
    void registrationEnforcesPasswordComplexityPolicy() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Weak User")
                        .param("username", "weakuser")
                        .param("password", "simple1"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "password"));

        assertThat(userRepository.existsByUsername("weakuser")).isFalse();

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Strong User")
                        .param("username", "stronguser")
                        .param("password", "Strong@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        assertThat(userRepository.existsByUsername("stronguser")).isTrue();
    }

    @Test
    void accountLocksAfterMaxFailedLoginAttempts() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Lock Test User")
                        .param("username", "lockuser")
                        .param("password", "LockTest@123"))
                .andExpect(status().is3xxRedirection());

        for (int i = 0; i < LoginAttemptService.MAX_FAILED_ATTEMPTS; i++) {
            mockMvc.perform(post("/login")
                            .with(csrf())
                            .param("username", "lockuser")
                            .param("password", "WrongPass@1"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login?error"));
        }

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "lockuser")
                        .param("password", "LockTest@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?locked"));

        assertThat(auditLogRepository.findTop100ByOrderByCreatedAtDesc())
                .anyMatch(log -> "ACCOUNT_LOCKED".equals(log.getAction()) && "lockuser".equals(log.getUsername()));
    }

    @Test
    @WithMockUser(username = "agent", roles = "AGENT")
    void agentCanSearchAndEditCustomer() throws Exception {
        mockMvc.perform(get("/customers")
                        .param("q", "Stark")
                        .param("status", "PROSPECT"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Tony Stark")));

        User agent = userRepository.findByUsername("agent").orElseThrow();
        Customer created = crmService.createCustomer(
                new Customer("Clark Kent", "clark@dailyplanet.com", "555-0188", "Daily Planet", CustomerStatus.LEAD, agent),
                agent
        );

        mockMvc.perform(post("/customers/" + created.getId() + "/edit")
                        .with(csrf())
                        .param("name", "Clark J. Kent")
                        .param("email", "clark@dailyplanet.com")
                        .param("phone", "555-0199")
                        .param("company", "Daily Planet Media")
                        .param("status", "ACTIVE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customers/" + created.getId()));

        Customer updated = crmService.getCustomerById(created.getId());
        assertThat(updated.getName()).isEqualTo("Clark J. Kent");
        assertThat(updated.getStatus()).isEqualTo(CustomerStatus.ACTIVE);
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanManageUsersAndViewAuditLogs() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Disabled Test")
                        .param("username", "disableme")
                        .param("password", "Disable@123"))
                .andExpect(status().is3xxRedirection());

        User target = userRepository.findByUsername("disableme").orElseThrow();

        mockMvc.perform(post("/admin/users/" + target.getId() + "/toggle-enabled")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        assertThat(userRepository.findByUsername("disableme").orElseThrow().isEnabled()).isFalse();

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "disableme")
                        .param("password", "Disable@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?disabled"));

        mockMvc.perform(get("/admin/audit-logs"))
                .andExpect(status().isOk());
    }
}
