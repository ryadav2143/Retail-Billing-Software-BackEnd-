package in.ryadav.billingsoftware.service;

import in.ryadav.billingsoftware.entity.CategoryEntity;
import in.ryadav.billingsoftware.io.CategoryRequest;
import in.ryadav.billingsoftware.io.CategoryResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface CategoryService {

    CategoryResponse add(CategoryRequest request,MultipartFile file);

    List<CategoryResponse> getAll();

    void delete(String categoryId);

}
