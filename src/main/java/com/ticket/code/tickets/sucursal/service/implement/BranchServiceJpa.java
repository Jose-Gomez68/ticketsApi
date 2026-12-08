package com.ticket.code.tickets.sucursal.service.implement;

import com.ticket.code.tickets.sucursal.entity.BranchEntity;
import com.ticket.code.tickets.sucursal.model.BranchConverter;
import com.ticket.code.tickets.sucursal.model.BranchModel;
import com.ticket.code.tickets.sucursal.repository.BranchRepository;
import com.ticket.code.tickets.sucursal.service.IBranchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static com.ticket.code.tickets.sucursal.model.BranchConverter.convertToEntity;
import static com.ticket.code.tickets.sucursal.model.BranchConverter.convertToModel;

@Service
@Primary
public class BranchServiceJpa implements IBranchService {

    @Autowired
    private BranchRepository rep;

    @Override
    public List<BranchModel> allBranch() {
        return rep.findAll()
                .stream()
                .map(BranchConverter::convertToModel)
                .toList();
    }

    @Override
    public List<BranchModel> allActiveBranch() {
        return rep.findByActiveTrue()
                .stream()
                .map(BranchConverter::convertToModel)
                .toList();
    }

    @Override
    public Page<BranchModel> allBranchPage(Integer page, Integer size) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "branchID")
        );

        return rep.findAll(pageable)
                .map(BranchConverter::convertToModel);
    }

    @Transactional
    @Override
    public BranchModel save(BranchModel branch) {
        if (branch.getName() == null || branch.getName().isBlank()) {
            throw new IllegalArgumentException("El nombre de la sucursal es obligatorio");
        }

        BranchEntity entity = convertToEntity(branch);
        entity.setBranchID(null);
        entity.setName(branch.getName().trim());
        //entity.setCode(normalizeBlankToNull(branch.getCode()));
        entity.setActive(true);

        BranchEntity saved = rep.save(entity);
        return convertToModel(saved);
    }

    @Transactional
    @Override
    public BranchModel update(BranchModel branch) {
        if (branch.getBranchID() == null) {
            throw new IllegalArgumentException("El ID de la sucursal es obligatorio");
        }
        if (branch.getName() == null || branch.getName().isBlank()) {
            throw new IllegalArgumentException("El nombre de la sucursal es obligatorio");
        }

        BranchEntity entity = rep.findByBranchID(branch.getBranchID());
        if (entity == null) {
            throw new IllegalArgumentException("Sucursal no encontrada");
        }

        //entity.setCode(normalizeBlankToNull(branch.getCode()));
        entity.setName(branch.getName().trim());
        entity.setAddress(branch.getAddress());
        entity.setPhone(branch.getPhone());
        if (branch.getActive() != null) {
            entity.setActive(branch.getActive());
        }
        entity.setUpdatedBy(branch.getUpdatedBy());

        BranchEntity saved = rep.save(entity);
        return convertToModel(saved);
    }

    @Transactional
    @Override
    public BranchModel deleteBranch(Long branchID) {
        BranchEntity sucursal = rep.findByBranchID(branchID);
        if (sucursal == null) {
            throw new IllegalArgumentException("Sucursal no encontrada");
        }

        sucursal.setActive(false);
        sucursal.setDeletedDate(new Date());

        BranchEntity result = rep.save(sucursal);
        return convertToModel(result);
    }

    @Override
    public Optional<BranchModel> findByID(Long branchID) {
        BranchEntity entity = rep.findByBranchID(branchID);
        if (entity == null) {
            return Optional.empty();
        }
        return Optional.of(convertToModel(entity));
    }

    @Override
    public Optional<BranchModel> findByNameIgnoreCase(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        BranchEntity entity = rep.findByNameIgnoreCase(name.trim());
        if (entity == null) {
            return Optional.empty();
        }
        return Optional.of(convertToModel(entity));
    }

    /*@Override
    public Optional<BranchModel> findByCodeIgnoreCase(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        BranchEntity entity = rep.findByCodeIgnoreCase(code.trim());
        if (entity == null) {
            return Optional.empty();
        }
        return Optional.of(convertToModel(entity));
    }*/

    private String normalizeBlankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
