package com.microfinance.lending.service;

import com.microfinance.lending.dto.report.*;
import com.microfinance.lending.enums.Role;
import com.microfinance.lending.entity.Branch;
import com.microfinance.lending.entity.CustomReport;
import com.microfinance.lending.entity.User;
import com.microfinance.lending.repository.CustomReportRepository;
import com.microfinance.lending.repository.OperatingExpenseRepository;
import com.microfinance.lending.service.impl.ReportingServiceImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.Map;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportingServiceTest {

    @Mock private OperatingExpenseRepository operatingExpenseRepository;
    @Mock private CustomReportRepository customReportRepository;
    @Mock private PdfExportService pdfExportService;
    @Mock private ExcelExportService excelExportService;
    @Mock private CsvExportService csvExportService;
    @Mock private AuditService auditService;

    @InjectMocks
    private ReportingServiceImpl reportingService;

    private User user;
    private EntityManager proxyEntityManager;
    private Query proxyQuery;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(UUID.randomUUID());
        user.setRole(Role.ADMIN);
        
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
        SecurityContextHolder.setContext(context);
        
        proxyQuery = (Query) Proxy.newProxyInstance(
            Query.class.getClassLoader(),
            new Class[]{Query.class},
            new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                    if (method.getName().equals("setParameter")) return proxy;
                    if (method.getName().equals("getSingleResult")) return new BigDecimal("1000");
                    if (method.getName().equals("getResultList")) return List.of();
                    return null;
                }
            }
        );
        
        proxyEntityManager = (EntityManager) Proxy.newProxyInstance(
            EntityManager.class.getClassLoader(),
            new Class[]{EntityManager.class},
            new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                    if (method.getName().equals("createQuery")) return proxyQuery;
                    return null;
                }
            }
        );
        
        ReflectionTestUtils.setField(reportingService, "entityManager", proxyEntityManager);
    }

    @Test
    void testGetDailyPortfolio() {
        DailyPortfolioDto dto = reportingService.getDailyPortfolio(new ReportFilterRequest());
        
        assertNotNull(dto);
        assertEquals(new BigDecimal("1000"), dto.getTotalAum());
        assertEquals(new BigDecimal("1000"), dto.getDisbursements());
        assertEquals(new BigDecimal("1000"), dto.getCollections());
        assertEquals(new BigDecimal("1000"), dto.getParAmount());
    }

    @Test
    void testCustomReportSecurity_RejectsInvalidFields() {
        CustomReportDefinitionRequest req = new CustomReportDefinitionRequest();
        req.setSelectedFields(List.of("invalidField"));

        assertThrows(IllegalArgumentException.class, () -> reportingService.saveCustomReport(req));
    }

    @Test
    void testCustomReportSecurity_AcceptsValidFields() {
        CustomReportDefinitionRequest req = new CustomReportDefinitionRequest();
        req.setName("Test Report");
        req.setSelectedFields(List.of("loanNumber"));
        
        CustomReport saved = new CustomReport();
        saved.setReportId(UUID.randomUUID());
        saved.setName(req.getName());
        saved.setCreatedBy(user);
        
        when(customReportRepository.save(any())).thenReturn(saved);

        CustomReportDefinitionResponse res = reportingService.saveCustomReport(req);

        assertNotNull(res);
        assertEquals(req.getName(), res.getName());
        verify(auditService, times(1)).logAction(any(), any(), eq("CUSTOM_REPORT_CREATED"), any(), any(), any());
    }
}
