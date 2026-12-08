package com.ticket.code.tickets.usuarios.service;

import com.ticket.code.tickets.usuarios.entity.UserEntity;
import com.ticket.code.tickets.usuarios.model.UserModel;

import java.util.List;
import java.util.Optional;

public interface IUserService {

    List<UserModel> allUsers();

    UserModel save (UserModel user);

    UserModel update (UserModel user);

    UserModel deleteUser(Long userID);

    Optional<UserModel> findByID(Long userID);

    Optional<UserModel> findByEmailIgnoreCase(String email);

    List<UserModel> findBySucursalID(Long sucursalID);

    UserModel changeSucursal(Long userID, Long sucursalID, String updatedBy);

}
