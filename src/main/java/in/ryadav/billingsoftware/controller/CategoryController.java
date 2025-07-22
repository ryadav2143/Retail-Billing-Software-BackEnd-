package in.ryadav.billingsoftware.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.ryadav.billingsoftware.entity.CategoryEntity;
import in.ryadav.billingsoftware.io.CategoryRequest;
import in.ryadav.billingsoftware.io.CategoryResponse;
import in.ryadav.billingsoftware.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@CrossOrigin("*")
public class CategoryController {
    private final CategoryService categoryService;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse addCategory(@RequestPart("category") String categoryString ,@RequestPart("file") MultipartFile file) {
        ObjectMapper map=new ObjectMapper();
        CategoryRequest request=null;
        try{
            request=map.readValue(categoryString,CategoryRequest.class);
            return categoryService.add(request,file);

        }catch(JsonProcessingException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"an Exception occured while mapping"+e.getMessage());
        }
    }

    @GetMapping
    public List<CategoryResponse> fetchCategories() {
        return categoryService.getAll();
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{categoryId}")
    public void remove(@PathVariable String categoryId) {
        try {
            categoryService.delete(categoryId);
        }catch (Exception e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }

    }
}
