package com.ticket.code.tickets.sucursal.service;

import com.ticket.code.tickets.sucursal.model.BranchModel;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface IBranchService {

    List<BranchModel> allBranch();

    List<BranchModel> allActiveBranch();

    Page<BranchModel> allBranchPage(Integer page, Integer size);

    BranchModel save(BranchModel branch);

    BranchModel update(BranchModel branch);

    BranchModel deleteBranch(Long branchID);

    Optional<BranchModel> findByID(Long branchID);

    Optional<BranchModel> findByNameIgnoreCase(String name);

    //Optional<BranchModel> findByCodeIgnoreCase(String code);

}
