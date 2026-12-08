package com.ticket.code.tickets.sucursal;

import com.ticket.code.tickets.sucursal.entity.BranchEntity;
import com.ticket.code.tickets.sucursal.model.BranchModel;
import com.ticket.code.tickets.sucursal.repository.BranchRepository;
import com.ticket.code.tickets.sucursal.service.implement.BranchServiceJpa;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SucursalServiceJpaTest {

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private BranchServiceJpa sucursalService;

    @Test
    void save_createsActiveSucursal() {
        BranchModel input = new BranchModel();
        input.setName("  Sucursal Centro  ");
        input.setAddress("Av. Principal 123");

        when(branchRepository.save(any(BranchEntity.class))).thenAnswer(inv -> {
            BranchEntity entity = inv.getArgument(0);
            entity.setBranchID(1L);
            return entity;
        });

        BranchModel result = sucursalService.save(input);

        assertEquals(1L, result.getBranchID());
        assertEquals("Sucursal Centro", result.getName());
        assertTrue(result.getActive());
    }

    @Test
    void update_modifiesExistingSucursal() {
        BranchEntity existing = new BranchEntity();
        existing.setBranchID(1L);
        existing.setName("Sucursal Centro");
        existing.setActive(true);

        BranchModel updateReq = new BranchModel();
        updateReq.setBranchID(1L);
        updateReq.setName("Sucursal Centro Renovada");
        updateReq.setAddress("Calle Nueva 45");
        updateReq.setPhone("555-1234");

        when(branchRepository.findByBranchID(1L)).thenReturn(existing);
        when(branchRepository.save(any(BranchEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        BranchModel result = sucursalService.update(updateReq);

        assertEquals("Sucursal Centro Renovada", result.getName());
        assertEquals("Calle Nueva 45", result.getAddress());
        assertEquals("555-1234", result.getPhone());
    }

    @Test
    void deleteSucursal_softDeletesBySettingActiveFalse() {
        BranchEntity existing = new BranchEntity();
        existing.setBranchID(2L);
        existing.setName("Sucursal Norte");
        existing.setActive(true);

        when(branchRepository.findByBranchID(2L)).thenReturn(existing);
        when(branchRepository.save(any(BranchEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        BranchModel result = sucursalService.deleteBranch(2L);

        assertFalse(result.getActive());
        assertNotNull(result.getDeletedDate());
    }

    @Test
    void allActiveSucursales_returnsMappedList() {
        BranchEntity s1 = new BranchEntity();
        s1.setBranchID(1L);
        s1.setName("Centro");
        s1.setActive(true);

        when(branchRepository.findByActiveTrue()).thenReturn(List.of(s1));

        List<BranchModel> result = sucursalService.allActiveBranch();
        assertEquals(1, result.size());
        assertEquals("Centro", result.get(0).getName());
    }

    @Test
    void findByID_returnsEmptyWhenNotFound() {
        when(branchRepository.findByBranchID(99L)).thenReturn(null);
        Optional<BranchModel> result = sucursalService.findByID(99L);
        assertTrue(result.isEmpty());
    }
}
