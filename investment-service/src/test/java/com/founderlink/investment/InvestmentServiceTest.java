package com.founderlink.investment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.founderlink.investment.dto.InvestmentRequest;
import com.founderlink.investment.dto.InvestmentResponse;
import com.founderlink.investment.entity.Investment;
import com.founderlink.investment.event.EventPublisher;
import com.founderlink.investment.exception.InvalidInputException;
import com.founderlink.investment.exception.ResourceNotFoundException;
import com.founderlink.investment.repository.InvestmentRepository;
import com.founderlink.investment.service.InvestmentService;

@ExtendWith(MockitoExtension.class)
public class InvestmentServiceTest {

    @Mock
    private InvestmentRepository investmentRepository;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private InvestmentService investmentService;

    private InvestmentRequest request;
    private Investment investment;

    @BeforeEach
    public void setUp() {

        // Setup request
        request = new InvestmentRequest();
        request.setStartupId(1L);
        request.setInvestorId(2L);
        request.setAmount(50000.0);

        // Setup investment entity
        investment = new Investment();
        investment.setId(1L);
        investment.setStartupId(1L);
        investment.setInvestorId(2L);
        investment.setAmount(50000.0);
        investment.setStatus("PENDING");
    }

    // ─── CREATE INVESTMENT TESTS ───

    @Test
    public void testCreateInvestment_Success() {
        when(investmentRepository.save(any(Investment.class)))
            .thenReturn(investment);

        InvestmentResponse response =
            investmentService.createInvestment(request);

        assertNotNull(response);
        assertEquals(1L, response.getStartupId());
        assertEquals(2L, response.getInvestorId());
        assertEquals(50000.0, response.getAmount());
        assertEquals("PENDING", response.getStatus());
        verify(investmentRepository, times(1))
            .save(any(Investment.class));
    }

    @Test
    public void testCreateInvestment_NullStartupId() {
        request.setStartupId(null);

        assertThrows(InvalidInputException.class, () -> {
            investmentService.createInvestment(request);
        });
    }

    @Test
    public void testCreateInvestment_NullInvestorId() {
        request.setInvestorId(null);

        assertThrows(InvalidInputException.class, () -> {
            investmentService.createInvestment(request);
        });
    }

    @Test
    public void testCreateInvestment_InvalidAmount() {
        request.setAmount(-100.0);

        assertThrows(InvalidInputException.class, () -> {
            investmentService.createInvestment(request);
        });
    }

    @Test
    public void testCreateInvestment_ZeroAmount() {
        request.setAmount(0.0);

        assertThrows(InvalidInputException.class, () -> {
            investmentService.createInvestment(request);
        });
    }

    // ─── GET INVESTMENT TESTS ───

    @Test
    public void testGetByStartupId_Success() {
        when(investmentRepository.findByStartupId(anyLong()))
            .thenReturn(Arrays.asList(investment));

        List<InvestmentResponse> responses =
            investmentService.getByStartupId(1L);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).getStartupId());
    }

    @Test
    public void testGetByStartupId_EmptyList() {
        when(investmentRepository.findByStartupId(anyLong()))
            .thenReturn(Arrays.asList());

        List<InvestmentResponse> responses =
            investmentService.getByStartupId(999L);

        assertNotNull(responses);
        assertEquals(0, responses.size());
    }

    @Test
    public void testGetByInvestorId_Success() {
        when(investmentRepository.findByInvestorId(anyLong()))
            .thenReturn(Arrays.asList(investment));

        List<InvestmentResponse> responses =
            investmentService.getByInvestorId(2L);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(2L, responses.get(0).getInvestorId());
    }

    // ─── APPROVE INVESTMENT TESTS ───

    @Test
    public void testApproveInvestment_Success() {
        Investment approvedInvestment = new Investment();
        approvedInvestment.setId(1L);
        approvedInvestment.setStartupId(1L);
        approvedInvestment.setInvestorId(2L);
        approvedInvestment.setAmount(50000.0);
        approvedInvestment.setStatus("APPROVED");

        when(investmentRepository.findById(anyLong()))
            .thenReturn(Optional.of(investment));
        when(investmentRepository.save(any(Investment.class)))
            .thenReturn(approvedInvestment);

        InvestmentResponse response =
            investmentService.approveInvestment(1L);

        assertNotNull(response);
        assertEquals("APPROVED", response.getStatus());
        verify(investmentRepository, times(1))
            .save(any(Investment.class));
    }

    @Test
    public void testApproveInvestment_NotFound() {
        when(investmentRepository.findById(anyLong()))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            investmentService.approveInvestment(999L);
        });
    }

    // ─── REJECT INVESTMENT TESTS ───

    @Test
    public void testRejectInvestment_Success() {
        Investment rejectedInvestment = new Investment();
        rejectedInvestment.setId(1L);
        rejectedInvestment.setStartupId(1L);
        rejectedInvestment.setInvestorId(2L);
        rejectedInvestment.setAmount(50000.0);
        rejectedInvestment.setStatus("REJECTED");

        when(investmentRepository.findById(anyLong()))
            .thenReturn(Optional.of(investment));
        when(investmentRepository.save(any(Investment.class)))
            .thenReturn(rejectedInvestment);

        InvestmentResponse response =
            investmentService.rejectInvestment(1L);

        assertNotNull(response);
        assertEquals("REJECTED", response.getStatus());
        verify(investmentRepository, times(1))
            .save(any(Investment.class));
    }

    @Test
    public void testRejectInvestment_NotFound() {
        when(investmentRepository.findById(anyLong()))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            investmentService.rejectInvestment(999L);
        });
    }

    // ─── GET ALL INVESTMENTS TEST ───

    @Test
    public void testGetAllInvestments_Success() {
        when(investmentRepository.findAll())
            .thenReturn(Arrays.asList(investment));

        List<InvestmentResponse> responses =
            investmentService.getAllInvestments();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("PENDING", responses.get(0).getStatus());
    }
}