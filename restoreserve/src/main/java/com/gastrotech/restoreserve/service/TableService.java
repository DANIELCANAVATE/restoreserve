package com.gastrotech.restoreserve.service;

import com.gastrotech.restoreserve.dto.*;
import com.gastrotech.restoreserve.entity.RestaurantTable;
import com.gastrotech.restoreserve.exception.ResourceNotFoundException;
import com.gastrotech.restoreserve.repository.TableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TableService {

    private final TableRepository tableRepository;

    public List<TableResponseDTO> findAllTables() {
        return tableRepository.findAll().stream()
                .map(t -> new TableResponseDTO(t.getId(), t.getName(), t.getCapacity()))
                .toList();
    }

    public TableResponseDTO createTable(TableRequestDTO dto) {
        RestaurantTable table = new RestaurantTable();
        table.setName(dto.name());
        table.setCapacity(dto.capacity());
        RestaurantTable saved = tableRepository.save(table);
        return new TableResponseDTO(saved.getId(), saved.getName(), saved.getCapacity());
    }
}