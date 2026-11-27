package com.example.crm;

import com.example.crm.model.Customer;
import com.example.crm.model.CustomerStatus;
import com.example.crm.model.InteractionType;
import com.example.crm.model.User;
import com.example.crm.repository.CustomerRepository;
import com.example.crm.repository.InteractionRepository;
import com.example.crm.repository.UserRepository;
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
}
