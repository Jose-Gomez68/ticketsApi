package com.ticket.code.tickets.sucursal;

import com.ticket.code.tickets.area.entity.AreaEntity;
import com.ticket.code.tickets.area.repository.AreaRepository;
import com.ticket.code.tickets.sucursal.entity.BranchEntity;
import com.ticket.code.tickets.sucursal.repository.BranchRepository;
import com.ticket.code.tickets.usuarios.entity.UserEntity;
import com.ticket.code.tickets.usuarios.model.UserModel;
import com.ticket.code.tickets.usuarios.model.UserRole;
import com.ticket.code.tickets.usuarios.repository.UserRepository;
import com.ticket.code.tickets.usuarios.service.implement.UserServiceJpa;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserSucursalServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AreaRepository areaRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceJpa userService;

    @Test
    void update_allowsChangingUserSucursal() {
        BranchEntity oldSucursal = new BranchEntity();
        oldSucursal.setBranchID(1L);
        oldSucursal.setName("Sucursal Centro");

        BranchEntity newSucursal = new BranchEntity();
        newSucursal.setBranchID(2L);
        newSucursal.setName("Sucursal Norte");

        AreaEntity area = new AreaEntity();
        area.setAreaID(10L);
        area.setName("Soporte");

        UserEntity existingUser = new UserEntity();
        existingUser.setUserID(5L);
        existingUser.setUserName("jperez");
        existingUser.setName("Juan");
        existingUser.setEmail("juan@empresa.com");
        existingUser.setRole(UserRole.AGENT);
        existingUser.setArea(area);
        existingUser.setBranch(oldSucursal);

        UserModel updateModel = new UserModel();
        updateModel.setUserID(5L);
        updateModel.setUserName("jperez");
        updateModel.setName("Juan");
        updateModel.setEmail("juan@empresa.com");
        updateModel.setRole(UserRole.AGENT);
        updateModel.setAreaID(10L);
        updateModel.setSucursalID(2L);

        when(userRepository.findByUserID(5L)).thenReturn(existingUser);
        when(areaRepository.findById(10L)).thenReturn(Optional.of(area));
        when(branchRepository.findById(2L)).thenReturn(Optional.of(newSucursal));
        when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        UserModel updated = userService.update(updateModel);

        assertEquals(2L, updated.getSucursalID());
        assertEquals("Sucursal Norte", updated.getSucursalName());
    }

    @Test
    void changeSucursal_updatesSucursalDirectly() {
        BranchEntity newSucursal = new BranchEntity();
        newSucursal.setBranchID(3L);
        newSucursal.setName("Sucursal Sur");

        UserEntity existingUser = new UserEntity();
        existingUser.setUserID(8L);
        existingUser.setName("Ana");
        existingUser.setRole(UserRole.REQUESTER);

        when(userRepository.findByUserID(8L)).thenReturn(existingUser);
        when(branchRepository.findById(3L)).thenReturn(Optional.of(newSucursal));
        when(userRepository.save(any(UserEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        UserModel updated = userService.changeSucursal(8L, 3L, "admin");

        assertEquals(3L, updated.getSucursalID());
        assertEquals("Sucursal Sur", updated.getSucursalName());
        assertEquals("admin", updated.getUpdatedBy());
    }

    @Test
    void findBySucursalID_returnsUsersOfSucursal() {
        BranchEntity sucursal = new BranchEntity();
        sucursal.setBranchID(1L);
        sucursal.setName("Centro");

        UserEntity u = new UserEntity();
        u.setUserID(1L);
        u.setName("Luis");
        u.setRole(UserRole.REQUESTER);
        u.setBranch(sucursal);

        when(userRepository.findByBranch_BranchID(1L)).thenReturn(List.of(u));

        List<UserModel> result = userService.findBySucursalID(1L);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getSucursalID());
    }
}
