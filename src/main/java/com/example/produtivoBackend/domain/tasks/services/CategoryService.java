package com.example.produtivoBackend.domain.tasks.services;

import com.example.produtivoBackend.domain.exceptions.domainExceptions.InvalidCategoryOrNotExistException;
import com.example.produtivoBackend.domain.tasks.DTOs.CategoryRequestDTO;
import com.example.produtivoBackend.domain.tasks.DTOs.CategoryResponseDTO;
import com.example.produtivoBackend.domain.tasks.entity.Category;
import com.example.produtivoBackend.domain.users.entities.Users;
import com.example.produtivoBackend.infra.repository.CategoryRepository;
import com.example.produtivoBackend.infra.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class CategoryService {

    @Autowired
    private CategoryRepository catRepo;
    @Autowired
    private UserRepository userRepo;

    public List<CategoryResponseDTO> listCategories(Authentication auth){
        Users user = userRepo.findByEmail(auth.getName());
        List<Category> categories = catRepo.findByUsersOrUsersIsNull(user);

        return categories.stream().map(CategoryResponseDTO::new).toList();
    }

    public CategoryResponseDTO createCategories(CategoryRequestDTO requestCategory, Authentication auth){
        String email = auth.getName();
        Users user = userRepo.findByEmail(email);
        Category category = catRepo.save(new Category(requestCategory.name(), requestCategory.colorIcon(), user));
        return new CategoryResponseDTO(category);

    }

    public CategoryResponseDTO updateCategory(CategoryRequestDTO request, Authentication auth){
        Users user = userRepo.findByEmail(auth.getName());
        long countDefaultCategories = catRepo.findAll().stream().filter(c -> c.getUsers() == null).count();

        if(request.id() <= countDefaultCategories){
            log.warn("Essa é uma categoria padrão do sistema. Não pode ser alterada.");
            throw new InvalidCategoryOrNotExistException("Não foi possível atualizar essa categoria.");
        }

        String emailByCategory = catRepo.findById(request.id()).orElseThrow(InvalidCategoryOrNotExistException::new)
                .getUsers().getEmail();
        if(!user.getEmail().equals(emailByCategory)){
            throw new InvalidCategoryOrNotExistException("Não foi possível atualizar essa categoria.");
        }

        Category newCat = catRepo.save(new Category(request.id(), request.name(), request.colorIcon(), user));
        return new CategoryResponseDTO(newCat);
    }

    public void deleteCategory(Long id, Authentication auth){
        long countDefaultCategories = catRepo.findAll().stream().filter(c -> c.getUsers() == null).count();

        if(id <= countDefaultCategories){
            throw new InvalidCategoryOrNotExistException("Não foi possível deletar essa categoria.");
        }

        String email = catRepo.findById(id).orElseThrow(InvalidCategoryOrNotExistException::new).getUsers().getEmail();
        if(!auth.getName().equals(email)){
            log.warn("O usuario logado não coincide com o dono da categoria. A categoria não foi excluída.");
            throw new InvalidCategoryOrNotExistException("Não foi possível deletar essa categoria.");
        }

        catRepo.deleteById(id);
    }


}
