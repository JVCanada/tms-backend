package com.tms.transfer.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tms.transfer.dto.CreateTransferRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldScheduleTransferAndListStatement() throws Exception {
        CreateTransferRequest request = new CreateTransferRequest();
        request.setSourceAccount("1234567890");
        request.setDestinationAccount("0987654321");
        request.setAmount(new BigDecimal("1000.00"));
        request.setTransferDate(LocalDate.now().plusDays(5));

        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sourceAccount").value("1234567890"))
                .andExpect(jsonPath("$.destinationAccount").value("0987654321"))
                .andExpect(jsonPath("$.amount").value(1000.00))
                .andExpect(jsonPath("$.fee").value(12.00))
                .andExpect(jsonPath("$.schedulingDate").exists());

        mockMvc.perform(get("/api/transfers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void shouldPreviewFeeWithIsoDateParam() throws Exception {
        LocalDate transferDate = LocalDate.now().plusDays(7);

        mockMvc.perform(get("/api/transfers/fee-preview")
                        .param("amount", "1000.00")
                        .param("transferDate", transferDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transferDate").value(transferDate.toString()))
                .andExpect(jsonPath("$.totalFee").value(12.00));
    }

    @Test
    void shouldRejectTransferWithoutApplicableFee() throws Exception {
        CreateTransferRequest request = new CreateTransferRequest();
        request.setSourceAccount("1234567890");
        request.setDestinationAccount("0987654321");
        request.setAmount(new BigDecimal("1000.00"));
        request.setTransferDate(LocalDate.now().plusDays(60));

        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Não há taxa aplicável para transferências com prazo superior a 50 dias"));
    }
}
