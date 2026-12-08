package com.ticket.code.tickets.sucursal.model;

import com.ticket.code.tickets.sucursal.entity.BranchEntity;

public class BranchConverter {

    private BranchConverter() {
    }

    public static BranchModel convertToModel(BranchEntity entity) {
        if (entity == null) {
            return null;
        }

        BranchModel model = new BranchModel();
        model.setBranchID(entity.getBranchID());
        //model.setCode(entity.getCode());
        model.setName(entity.getName());
        model.setAddress(entity.getAddress());
        model.setPhone(entity.getPhone());
        model.setActive(entity.getActive());
        model.setCreatedBy(entity.getCreatedBy());
        model.setCreatedDate(entity.getCreatedDate());
        model.setUpdatedBy(entity.getUpdatedBy());
        model.setUpdatedDate(entity.getUpdatedDate());
        model.setDeletedBy(entity.getDeletedBy());
        model.setDeletedDate(entity.getDeletedDate());

        return model;
    }

    public static BranchEntity convertToEntity(BranchModel model) {
        if (model == null) {
            return null;
        }

        BranchEntity entity = new BranchEntity();
        entity.setBranchID(model.getBranchID());
        //entity.setCode(model.getCode());
        entity.setName(model.getName());
        entity.setAddress(model.getAddress());
        entity.setPhone(model.getPhone());
        entity.setActive(model.getActive());
        entity.setCreatedBy(model.getCreatedBy());
        entity.setCreatedDate(model.getCreatedDate());
        entity.setUpdatedBy(model.getUpdatedBy());
        entity.setUpdatedDate(model.getUpdatedDate());
        entity.setDeletedBy(model.getDeletedBy());
        entity.setDeletedDate(model.getDeletedDate());

        return entity;
    }
}
