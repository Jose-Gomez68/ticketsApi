package com.ticket.code.tickets.sucursal.controller;

import com.ticket.code.tickets.sucursal.model.BranchModel;
import com.ticket.code.tickets.sucursal.service.IBranchService;
import com.ticket.code.tickets.utils.modelsutils.ApiResponse;
import com.ticket.code.tickets.utils.modelsutils.PaginationModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/sucursal")
public class BranchController {

    @Autowired
    private IBranchService serv;

    @GetMapping("/getAllBranch")
    public ResponseEntity<ApiResponse<List<BranchModel>>> getAllBranch() {
        List<BranchModel> list = serv.allBranch();
        String message = list.isEmpty() ? "No se encontraron sucursales" : "Sucursales encontradas.";
        return ResponseEntity.ok(new ApiResponse<>(true, message, list));
    }

    @GetMapping("/getAllBranchActive")
    public ResponseEntity<ApiResponse<List<BranchModel>>> getAllActiveBranch() {
        List<BranchModel> list = serv.allActiveBranch();
        String message = list.isEmpty() ? "No se encontraron sucursales activas" : "Sucursales encontradas.";
        return ResponseEntity.ok(new ApiResponse<>(true, message, list));
    }

    @GetMapping("/getAllBranchPage")
    public ResponseEntity<ApiResponse<PaginationModel<List<BranchModel>>>> getAllBranchPage(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        if (page < 0 || size < 1 || size > 100) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>(false, "Los parámetros de paginación no son válidos", null)
            );
        }

        Page<BranchModel> pageResult = serv.allBranchPage(page, size);
        PaginationModel<List<BranchModel>> pagination = new PaginationModel<>(
                pageResult.getTotalElements(),
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getContent()
        );

        String message = pageResult.isEmpty() ? "No se encontraron sucursales" : "Sucursales encontradas.";
        return ResponseEntity.ok(new ApiResponse<>(true, message, pagination));
    }

    @GetMapping("/{branchID}")
    public ResponseEntity<ApiResponse<BranchModel>> getBranchByID(@PathVariable("branchID") Long branchID) {
        Optional<BranchModel> branch = serv.findByID(branchID);

        if (branch.isPresent()) {
            return ResponseEntity.ok(new ApiResponse<>(true, "Sucursal encontrada", branch.get()));
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse<>(false, "Sucursal no encontrada", null));
    }

    @PostMapping("/createBranch")
    public ResponseEntity<ApiResponse<BranchModel>> createBranch(@RequestBody BranchModel branch) {
        try {
            Optional<BranchModel> existingName = serv.findByNameIgnoreCase(branch.getName());
            if (existingName.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(
                        new ApiResponse<>(false, "Ya existe una sucursal con el nombre: " + branch.getName(), null)
                );
            }

            /*Optional<BranchModel> existingCode = serv.findByCodeIgnoreCase(branch.getCode());
            if (existingCode.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(
                        new ApiResponse<>(false, "Ya existe una sucursal con el código: " + branch.getCode(), null)
                );
            }*/

            BranchModel createdBranch = serv.save(branch);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "Sucursal creada correctamente.", createdBranch));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Ocurrió un error al crear la sucursal: " + e.getMessage(), null));
        }
    }

    @PutMapping("/UpdateBranch")
    public ResponseEntity<ApiResponse<BranchModel>> updateBranch(@RequestBody BranchModel branch) {
        try {
            Optional<BranchModel> existingBranch = serv.findByID(branch.getBranchID());
            if (existingBranch.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        new ApiResponse<>(false, "La sucursal con ID " + branch.getBranchID() + " no existe.", null)
                );
            }

            Optional<BranchModel> sameName = serv.findByNameIgnoreCase(branch.getName());
            if (sameName.isPresent() && !sameName.get().getBranchID().equals(branch.getBranchID())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(
                        new ApiResponse<>(false, "Ya existe una sucursal con el nombre: " + branch.getName(), null)
                );
            }

            /*Optional<BranchModel> sameCode = serv.findByCodeIgnoreCase(branch.getCode());
            if (sameCode.isPresent() && !sameCode.get().getBranchID().equals(branch.getBranchID())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(
                        new ApiResponse<>(false, "Ya existe una sucursal con el código: " + branch.getCode(), null)
                );
            }*/

            BranchModel updatedBranch = serv.update(branch);
            return ResponseEntity.ok(new ApiResponse<>(true, "Sucursal actualizada correctamente.", updatedBranch));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Ocurrió un error al actualizar la sucursal: " + e.getMessage(), null));
        }
    }

    @DeleteMapping("/DeleteBranch/{branchID}")
    public ResponseEntity<ApiResponse<BranchModel>> deleteSucursal(@PathVariable("branchID") Long branchID) {
        try {
            Optional<BranchModel> existingBranch = serv.findByID(branchID);
            if (existingBranch.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        new ApiResponse<>(false, "La sucursal con ID " + branchID + " no existe.", null)
                );
            }

            BranchModel deleted = serv.deleteBranch(branchID);
            return ResponseEntity.ok(new ApiResponse<>(true, "Sucursal eliminada correctamente.", deleted));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Ocurrió un error al eliminar la sucursal: " + e.getMessage(), null));
        }
    }
}
