package io.github.maxim.service.serviceimpl;

import io.github.maxim.database.UsersDatabase;
import io.github.maxim.dto.CreateUsersDto;
import io.github.maxim.dto.UpdateUsersDto;
import io.github.maxim.dto.UsersDto;
import io.github.maxim.dto.mapping.UserMapping;
import io.github.maxim.entity.Users;
import io.github.maxim.service.UsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Component
public class UsersServiceImpl implements UsersService {
    private final UsersDatabase dao;
    private final UserMapping userMapping;

    @Autowired
    public UsersServiceImpl(UsersDatabase dao, UserMapping userMapping) {
        this.dao = dao;
        this.userMapping = userMapping;
    }

    @Override
    public UsersDto create(CreateUsersDto dto) {
        Users entity = userMapping.toEntity(dto);
        Users saved = dao.save(entity);
        return userMapping.toDto(saved);
    }

    @Override
    public Optional<UsersDto> getUser(Long id) {
        return dao.findById(id).map(userMapping::toDto);
    }

    @Override
    public List<UsersDto> getAllUsers() {
        return dao.findAll().stream()
                .map(userMapping::toDto)
                .toList();
    }

    @Override
    public UsersDto update(Long id, UpdateUsersDto dto) {
        Users existing = dao.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found: id=" + id));
        userMapping.updateEntityFromDto(dto, existing);
        Users updated = dao.save(existing);
        return userMapping.toDto(updated);
    }

    @Override
    public void deleteUser(Long id) {
        dao.deleteById(id);
    }
}