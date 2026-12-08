package com.ticket.code.tickets.sucursal;

import com.ticket.code.tickets.Priority.entity.PriorityEntity;
import com.ticket.code.tickets.Priority.repository.PriorityRepository;
import com.ticket.code.tickets.area.entity.AreaEntity;
import com.ticket.code.tickets.area.repository.AreaRepository;
import com.ticket.code.tickets.kind.entity.KindEntity;
import com.ticket.code.tickets.kind.repository.KindRepository;
import com.ticket.code.tickets.project.entity.ProjectEntity;
import com.ticket.code.tickets.project.repository.ProjectRepository;
import com.ticket.code.tickets.status.entity.StatusEntity;
import com.ticket.code.tickets.status.repository.StatusRepository;
import com.ticket.code.tickets.sucursal.entity.BranchEntity;
import com.ticket.code.tickets.sucursal.repository.BranchRepository;
import com.ticket.code.tickets.ticket.entity.TicketEntity;
import com.ticket.code.tickets.ticket.model.TicketCreateModel;
import com.ticket.code.tickets.ticket.model.TicketModel;
import com.ticket.code.tickets.ticket.repository.TicketRepository;
import com.ticket.code.tickets.ticket.service.implement.TicketServiceJpa;
import com.ticket.code.tickets.usuarios.entity.UserEntity;
import com.ticket.code.tickets.usuarios.model.UserRole;
import com.ticket.code.tickets.usuarios.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketSucursalServiceTest {

    @Mock private TicketRepository ticketRepository;
    @Mock private KindRepository kindRepository;
    @Mock private UserRepository userRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private AreaRepository areaRepository;
    @Mock private PriorityRepository priorityRepository;
    @Mock private StatusRepository statusRepository;
    @Mock private BranchRepository branchRepository;

    @InjectMocks
    private TicketServiceJpa ticketService;

    private TicketCreateModel baseTicketModel() {
        TicketCreateModel m = new TicketCreateModel();
        m.setTitle("Falla en impresora");
        m.setDescription("No imprime");
        m.setKind(1L);
        m.setUser(10L);
        m.setProject(1L);
        m.setAreaID(1L);
        m.setPriorityID(1L);
        m.setStatusID(1L);
        return m;
    }

    private void stubCommonLookups(UserEntity creator) {
        KindEntity kind = new KindEntity();
        kind.setKindID(1L);
        ProjectEntity project = new ProjectEntity();
        project.setProjectID(1L);
        AreaEntity area = new AreaEntity();
        area.setAreaID(1L);
        PriorityEntity priority = new PriorityEntity();
        priority.setPriorityID(1L);
        StatusEntity status = new StatusEntity();
        status.setStatusID(1L);

        when(kindRepository.findById(1L)).thenReturn(Optional.of(kind));
        when(userRepository.findById(10L)).thenReturn(Optional.of(creator));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(areaRepository.findById(1L)).thenReturn(Optional.of(area));
        when(priorityRepository.findById(1L)).thenReturn(Optional.of(priority));
        when(statusRepository.findById(1L)).thenReturn(Optional.of(status));
        when(ticketRepository.save(any(TicketEntity.class))).thenAnswer(inv -> {
            TicketEntity t = inv.getArgument(0);
            t.setTicketID(100L);
            return t;
        });
    }

    @Test
    void save_inheritsCreatorSucursalWhenSucursalIdIsNull() {
        BranchEntity userSucursal = new BranchEntity();
        userSucursal.setBranchID(7L);
        userSucursal.setName("Sucursal Poniente");

        UserEntity creator = new UserEntity();
        creator.setUserID(10L);
        creator.setRole(UserRole.REQUESTER);
        creator.setBranch(userSucursal);

        stubCommonLookups(creator);

        TicketCreateModel req = baseTicketModel();
        req.setBranchID(null);

        TicketModel saved = ticketService.save(req);

        assertNotNull(saved.getBranchID());
        assertEquals(7L, saved.getBranchID().getBranchID());
        assertEquals("Sucursal Poniente", saved.getBranchID().getName());
    }

    @Test
    void save_usesExplicitSucursalIdWhenProvided() {
        BranchEntity userSucursal = new BranchEntity();
        userSucursal.setBranchID(7L);
        userSucursal.setName("Sucursal Poniente");

        BranchEntity explicitSucursal = new BranchEntity();
        explicitSucursal.setBranchID(9L);
        explicitSucursal.setName("Sucursal Oriente");

        UserEntity creator = new UserEntity();
        creator.setUserID(10L);
        creator.setRole(UserRole.AGENT);
        creator.setBranch(userSucursal);

        stubCommonLookups(creator);
        when(branchRepository.findById(9L)).thenReturn(Optional.of(explicitSucursal));

        TicketCreateModel req = baseTicketModel();
        req.setBranchID(9L);

        TicketModel saved = ticketService.save(req);

        assertNotNull(saved.getBranchID());
        assertEquals(9L, saved.getBranchID().getBranchID());
        assertEquals("Sucursal Oriente", saved.getBranchID().getName());
    }
}
