package com.ticket.code.tickets.sucursal.repository;

import com.ticket.code.tickets.sucursal.entity.BranchEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BranchRepository extends JpaRepository<BranchEntity, Long> {

    BranchEntity findByBranchID(Long sucursalID);

    BranchEntity findByNameIgnoreCase(String name);

    //BranchEntity findByCodeIgnoreCase(String code);

    List<BranchEntity> findByActiveTrue();

}
